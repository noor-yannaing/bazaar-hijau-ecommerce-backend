package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.dto.request.ProductRequest;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.entity.*;
import com.bazaarhijau.backend.enums.*;
import com.bazaarhijau.backend.exception.*;
import com.bazaarhijau.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @RequiredArgsConstructor
public class ProductService {
  private final ProductRepository products; private final SellerService sellerService;
  @Transactional(readOnly = true) public Map<String,Object> all(String category, String search){
    List<ProductResponse> list = products.findPublicProductsWithSeller(ProductStatus.PUBLISHED, SellerStatus.APPROVED, true).stream()
      .filter(p -> category == null || category.isBlank() || p.getCategory().equalsIgnoreCase(category))
      .filter(p -> search == null || search.isBlank() || p.getName().toLowerCase().contains(search.toLowerCase()))
      .map(BaseMapper::product).toList();
    return Map.of("products", list, "total", list.size());
  }
  @Transactional(readOnly = true) public Map<String,Object> mine(User user){
    Seller seller = sellerService.getCurrentApprovedSeller(user);
    List<ProductResponse> list = products.findBySeller(seller).stream().map(BaseMapper::product).toList();
    return Map.of("products", list, "total", list.size());
  }
  @Transactional(readOnly = true) public ProductResponse one(Long id){
    Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    if (p.getStatus() != ProductStatus.PUBLISHED || p.getSeller().getStatus() != SellerStatus.APPROVED || !p.getSeller().isVerified()) throw new ResourceNotFoundException("Product not found");
    return BaseMapper.product(p);
  }
  @Transactional(readOnly = true) public ProductResponse sellerOne(User user, Long id){
    Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    Seller seller = sellerService.getCurrentApprovedSeller(user);
    if(!p.getSeller().getId().equals(seller.getId())) throw new BadRequestException("You can only access your own products");
    return BaseMapper.product(p);
  }
  @Transactional public Map<String,Object> create(User user, ProductRequest r){
    Seller seller = sellerService.getCurrentApprovedSeller(user);
    String image = r.image() != null && !r.image().isBlank() ? r.image() : r.thumbnail();
    if (image == null || image.isBlank()) throw new BadRequestException("Product image is required");
    Product p = Product.builder().name(r.name()).description(r.description()).category(r.category()).price(r.price()).image(image).thumbnail(r.thumbnail()).photos(r.photos()).discount(r.discount()==null?0:r.discount()).discountable(r.discountable()==null || r.discountable()).freeShipping(r.freeShipping()!=null && r.freeShipping()).status(ProductStatus.PUBLISHED).seller(seller).rating(0.0).sold(0).build();
    products.save(p); return Map.of("success", true, "product", BaseMapper.product(p));
  }
  @Transactional public ApiResponse update(User user, Long id, ProductRequest r){
    Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    Seller seller = sellerService.getCurrentApprovedSeller(user); if(!p.getSeller().getId().equals(seller.getId())) throw new BadRequestException("You can only update your own products");
    String image = r.image() != null && !r.image().isBlank() ? r.image() : r.thumbnail();
    if (image == null || image.isBlank()) throw new BadRequestException("Product image is required");
    p.setName(r.name()); p.setDescription(r.description()); p.setCategory(r.category()); p.setPrice(r.price()); p.setImage(image); p.setThumbnail(r.thumbnail()); p.setPhotos(r.photos()); if(r.discount()!=null) p.setDiscount(r.discount()); if(r.discountable()!=null) p.setDiscountable(r.discountable()); if(r.freeShipping()!=null) p.setFreeShipping(r.freeShipping()); return new ApiResponse(true, "Product updated");
  }
  @Transactional public ApiResponse delete(User user, Long id){
    Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    if (user.getRole() != Role.ADMIN) { Seller seller = sellerService.getCurrentApprovedSeller(user); if(!p.getSeller().getId().equals(seller.getId())) throw new BadRequestException("You can only delete your own products"); }
    products.delete(p); return new ApiResponse(true, "Product deleted");
  }
  @Transactional public ApiResponse status(Long id, String status){ Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found")); p.setStatus(ProductStatus.valueOf(status.toUpperCase())); return new ApiResponse(true, "Product status updated"); }
}
