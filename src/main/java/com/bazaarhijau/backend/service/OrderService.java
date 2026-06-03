package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.dto.request.OrderStatusUpdateRequest;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.*;
import com.bazaarhijau.backend.exception.*;
import com.bazaarhijau.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service @RequiredArgsConstructor
public class OrderService {
  private final OrderRepository orders;
  private final ProductRepository products;
  private final SellerService sellerService;

  @Transactional(readOnly = true)
  public List<Map<String,Object>> my(User user){
    return orders.findCustomerOrdersWithDetails(user.getId()).stream().map(this::map).toList();
  }

  @Transactional(readOnly = true)
  public Map<String,Object> myDetail(User user, String id){
    CustomerOrder o = loadOrder(id);
    if (o.getCustomer() == null || !Objects.equals(o.getCustomer().getId(), user.getId())) throw new ResourceNotFoundException("Order not found");
    return map(o);
  }

  @Transactional(readOnly = true)
  public List<Map<String,Object>> shop(User user){
    Seller s = sellerService.getCurrentApprovedSeller(user);
    return orders.findSellerOrdersWithDetails(s.getId()).stream().map(this::map).toList();
  }

  @Transactional
  public Map<String,Object> place(User user, Map<String,Object> req){
    Object itemsObj = req.get("items");
    if(!(itemsObj instanceof List<?> items) || items.isEmpty()) throw new BadRequestException("Order items required");

    CustomerOrder first = null;
    int created = 0;
    BigDecimal orderTotal = BigDecimal.ZERO;
    String address = extractAddress(req.get("form"));
    Object paymentValue = req.containsKey("payment") ? req.get("payment") : req.getOrDefault("paymentMethod", "cod");
    String paymentMethod = String.valueOf(paymentValue).toLowerCase(Locale.ROOT).trim();
    String paymentProof = req.get("paymentProof") == null ? null : String.valueOf(req.get("paymentProof"));

    if (!paymentMethod.equals("cod") && !paymentMethod.equals("bank")) throw new BadRequestException("Invalid payment method");
    if (paymentMethod.equals("bank") && (paymentProof == null || paymentProof.isBlank())) throw new BadRequestException("Proof of payment is required for bank transfer");

    for(Object itemObj: items){
      if(!(itemObj instanceof Map<?,?> item)) continue;
      Object productValue = item.containsKey("productId") ? item.get("productId") : item.get("id");
      if (productValue == null) continue;
      Long productId = Long.valueOf(String.valueOf(productValue));
      Object qtyValue = item.containsKey("quantity") ? item.get("quantity") : (item.containsKey("qty") ? item.get("qty") : 1);
      int qty = Integer.parseInt(String.valueOf(qtyValue));
      if (qty < 1) throw new BadRequestException("Quantity must be at least 1");

      Product p = products.findById(productId).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
      Seller seller = p.getSeller();
      if (seller == null) throw new BadRequestException("Product is missing seller information");
      if (p.getStatus() != ProductStatus.PUBLISHED || seller.getStatus() != SellerStatus.APPROVED || !seller.isVerified()) {
        throw new BadRequestException("Product is not available for checkout");
      }

      BigDecimal lineTotal = safeMoney(p.getPrice()).multiply(BigDecimal.valueOf(qty));
      CustomerOrder o = CustomerOrder.builder()
        .customer(user)
        .seller(seller)
        .product(p)
        .qty(qty)
        .total(lineTotal)
        .status(OrderStatus.PENDING)
        .address(address)
        .paymentMethod(paymentMethod)
        .paymentProof(paymentProof)
        .paymentStatus(paymentMethod.equals("cod") ? "COD_PENDING" : "PROOF_SUBMITTED")
        .build();
      orders.save(o);
      p.setSold((p.getSold() == null ? 0 : p.getSold()) + qty);
      orderTotal = orderTotal.add(lineTotal);
      created++;
      if(first==null) first=o;
    }

    if(first == null || created == 0) throw new BadRequestException("No valid order items found");
    Map<String,Object> response = new LinkedHashMap<>();
    response.put("success", true);
    response.put("orderId", "ORD-" + first.getId());
    response.put("orderCount", created);
    response.put("total", orderTotal);
    response.put("message", "Order placed successfully");
    return response;
  }

  @Transactional
  public ApiResponse updateStatus(User user, String id, OrderStatusUpdateRequest r){
    CustomerOrder o = loadOrder(id);
    Seller s = sellerService.getCurrentApprovedSeller(user);
    if(o.getSeller() == null || !o.getSeller().getId().equals(s.getId())) throw new BadRequestException("You can only update orders from your shop");
    OrderStatus next = OrderStatus.valueOf(r.status().toUpperCase(Locale.ROOT));
    if(next.ordinal() < o.getStatus().ordinal()) throw new BadRequestException("Cannot move order status backward");
    o.setStatus(next);
    return new ApiResponse(true, "Order status updated");
  }

  private CustomerOrder loadOrder(String id){
    Long cleanId = Long.valueOf(id.replace("ORD-", ""));
    return orders.findByIdWithDetails(cleanId).orElseThrow(() -> new ResourceNotFoundException("Order not found"));
  }

  private Map<String,Object> map(CustomerOrder o){
    Product product = o.getProduct();
    Seller seller = o.getSeller();
    User customer = o.getCustomer();

    Map<String,Object> p = new LinkedHashMap<>();
    p.put("id", product == null ? null : product.getId());
    p.put("name", product == null ? "Product unavailable" : product.getName());
    p.put("price", product == null ? BigDecimal.ZERO : safeMoney(product.getPrice()));
    p.put("image", product == null ? "" : nullToEmpty(product.getImage()));
    p.put("shop", seller == null ? "Shop unavailable" : seller.getShopName());
    p.put("shopId", seller == null ? null : seller.getId());

    String status = BaseMapper.lower(o.getStatus());
    Map<String,Object> m = new LinkedHashMap<>();
    m.put("id", "ORD-"+o.getId());
    m.put("customerId", customer == null ? null : customer.getId());
    m.put("customer", customer == null ? "Customer" : customer.getName());
    m.put("product", p);
    m.put("qty", o.getQty() == null ? 0 : o.getQty());
    m.put("total", safeMoney(o.getTotal()));
    m.put("status", status);
    m.put("trackingStatus", status);
    m.put("tracking", tracking(status));
    m.put("paymentMethod", nullToEmpty(o.getPaymentMethod()));
    m.put("paymentProof", nullToEmpty(o.getPaymentProof()));
    m.put("paymentStatus", nullToEmpty(o.getPaymentStatus()));
    m.put("date", o.getCreatedAt() == null ? "" : o.getCreatedAt().toLocalDate().toString());
    m.put("address", nullToEmpty(o.getAddress()));
    return m;
  }

  private List<Map<String,Object>> tracking(String status){
    List<String> steps = List.of("pending", "in_progress", "in_shipping", "delivered");
    int current = Math.max(0, steps.indexOf(status));
    List<Map<String,Object>> result = new ArrayList<>();
    for (int i = 0; i < steps.size(); i++) {
      Map<String,Object> step = new LinkedHashMap<>();
      step.put("status", steps.get(i));
      step.put("label", switch (steps.get(i)) { case "pending" -> "Pending"; case "in_progress" -> "Processing"; case "in_shipping" -> "Shipping"; default -> "Delivered"; });
      step.put("done", i <= current);
      step.put("current", i == current);
      result.add(step);
    }
    return result;
  }

  private BigDecimal safeMoney(BigDecimal v){ return v == null ? BigDecimal.ZERO : v; }
  private String nullToEmpty(String v){ return v == null ? "" : v; }
  private String extractAddress(Object form){
    if(form instanceof Map<?,?> f) return String.join(", ", f.values().stream().filter(Objects::nonNull).map(String::valueOf).filter(s -> !s.isBlank()).toList());
    return "";
  }
}
