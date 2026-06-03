package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.dto.request.*;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.*;
import com.bazaarhijau.backend.exception.*;
import com.bazaarhijau.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service @RequiredArgsConstructor
public class SellerService {
  private static final Set<String> CATEGORIES = Set.of("Men's Clothes", "Women's Clothes", "Mobile & Accessories", "Laptops & Accessories", "Home & Living", "Health & Beauty");
  private final SellerRepository sellers; private final OrderRepository orders; private final ProductRepository products;

  @Transactional
  public ApiResponse apply(User user, SellerApplicationRequest req){
    if (user.getRole() == Role.SELLER) throw new BadRequestException("You are already a seller");
    if (user.getRole() == Role.ADMIN) throw new BadRequestException("Admin accounts cannot register a shop");
    if (sellers.existsByOwner(user)) throw new BadRequestException("You already have a pending seller application");
    if (sellers.existsByShopNameIgnoreCase(req.shopName())) throw new BadRequestException("Shop name already exists");
    if (!CATEGORIES.contains(req.category())) throw new BadRequestException("Invalid seller category");
    Seller s = Seller.builder().shopName(req.shopName()).ownerName(user.getName()).email(user.getEmail()).phone(req.phone()).country(req.country()).state(req.state()).category(req.category()).status(SellerStatus.PENDING).verified(false).owner(user).story("").build();
    sellers.save(s);
    return new ApiResponse(true, "Application submitted! We will review within 2-3 business days.");
  }

  public Seller getCurrentApprovedSeller(User user){
    Seller s = sellers.findByOwner(user).orElseThrow(() -> new ResourceNotFoundException("Seller shop not found"));
    if (s.getStatus() != SellerStatus.APPROVED || !s.isVerified()) throw new BadRequestException("Seller shop is not approved yet");
    return s;
  }
  @Transactional(readOnly = true)
  public SellerDashboardResponse dashboard(User user){
    Seller s = getCurrentApprovedSeller(user);
    return new SellerDashboardResponse(s.getRevenue(), orders.countBySeller(s), products.countBySeller(s), orders.countBySellerAndStatus(s, OrderStatus.PENDING), orders.countBySellerAndStatus(s, OrderStatus.IN_PROGRESS), orders.countBySellerAndStatus(s, OrderStatus.IN_SHIPPING), orders.countBySellerAndStatus(s, OrderStatus.DELIVERED));
  }
  @Transactional(readOnly = true)
  public SellerResponse shop(User user){ Seller s = getCurrentApprovedSeller(user); return BaseMapper.seller(s, orders.countBySeller(s), products.countBySeller(s)); }
  @Transactional public ApiResponse updateShop(User user, ShopUpdateRequest r){
    Seller s = getCurrentApprovedSeller(user);
    if (r.shopName()!=null && !r.shopName().isBlank() && !r.shopName().equalsIgnoreCase(s.getShopName())){
      if(sellers.existsByShopNameIgnoreCase(r.shopName())) throw new BadRequestException("Shop name already exists");
      s.setShopName(r.shopName());
    }
    if(r.phone()!=null) s.setPhone(r.phone()); if(r.email()!=null) s.setEmail(r.email()); if(r.country()!=null) s.setCountry(r.country()); if(r.state()!=null) s.setState(r.state()); if(r.logo()!=null) s.setLogo(r.logo()); if(r.banner()!=null) s.setBanner(r.banner()); if(r.bankQrCode()!=null) s.setBankQrCode(r.bankQrCode()); if(r.story()!=null) s.setStory(r.story());
    return new ApiResponse(true, "Shop updated successfully");
  }
  @Transactional(readOnly = true)
  public Map<String,Object> publicProfile(Long id){
    Seller s = sellers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
    if (s.getStatus() != SellerStatus.APPROVED) throw new ResourceNotFoundException("Seller not found");
    Map<String,Object> m = new LinkedHashMap<>();
    SellerResponse sr = BaseMapper.seller(s, orders.countBySeller(s), products.countBySeller(s));
    m.put("id", sr.id()); m.put("shopName", sr.shopName()); m.put("ownerName", sr.ownerName()); m.put("email", sr.email()); m.put("category", sr.category()); m.put("country", sr.country()); m.put("state", sr.state()); m.put("phone", sr.phone()); m.put("status", sr.status()); m.put("verified", sr.verified()); m.put("story", sr.story()); m.put("logo", sr.logo()); m.put("banner", sr.banner()); m.put("bankQrCode", sr.bankQrCode());
    m.put("products", products.findBySellerIdAndStatusWithSeller(s.getId(), ProductStatus.PUBLISHED).stream().map(BaseMapper::product).toList()); return m;
  }
  @Transactional(readOnly = true)
  public List<SellerResponse> all(){ return sellers.findAll().stream().map(s -> BaseMapper.seller(s, orders.countBySeller(s), products.countBySeller(s))).toList(); }
  @Transactional public ApiResponse updateStatus(Long id, String status){
    Seller s = sellers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
    SellerStatus st = SellerStatus.valueOf(status.toUpperCase()); s.setStatus(st);
    if(st == SellerStatus.APPROVED){ s.setVerified(true); s.setApprovedAt(LocalDateTime.now()); s.getOwner().setRole(Role.SELLER); }
    if(st == SellerStatus.REJECTED){ s.setVerified(false); s.setRejectedAt(LocalDateTime.now()); if(s.getOwner().getRole()==Role.SELLER) s.getOwner().setRole(Role.CUSTOMER); }
    if(st == SellerStatus.SUSPENDED){ s.setVerified(false); }
    return new ApiResponse(true, "Seller status updated");
  }
  @Transactional public ApiResponse verify(Long id){
    Seller s = sellers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Seller not found"));
    if(s.getStatus()!=SellerStatus.APPROVED) throw new BadRequestException("Only approved sellers can be verified");
    s.setVerified(true); return new ApiResponse(true, "Seller verified");
  }
}
