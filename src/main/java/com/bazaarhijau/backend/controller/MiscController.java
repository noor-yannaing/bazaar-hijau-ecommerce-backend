package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequiredArgsConstructor
public class MiscController {
  private final UserRepository users; private final SellerRepository sellers; private final ProductRepository products; private final OrderRepository orders;
  @GetMapping("/api/investors/businesses") public List<Map<String,Object>> businesses(){ return List.of(
    Map.of("id",1,"name","Nusantara Craft","category","Handicraft","story","Empowering local artisans through fair trade batik production.","impact","15 artisans supported","whatsapp","60123456789","image","https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400&q=80","raised",12000,"goal",30000),
    Map.of("id",2,"name","EcoWear MY","category","Sustainable Fashion","story","Eco-certified clothing using zero-waste techniques.","impact","2 tonnes textile waste saved annually","whatsapp","60198765432","image","https://images.unsplash.com/photo-1523381210434-271e8be1f52b?w=400&q=80","raised",8500,"goal",20000)
  );}
  @GetMapping("/api/admin/overview") @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> overview(){ return Map.of("totalSales",48320,"totalCustomers",users.count(),"totalSellers",sellers.count(),"totalProducts",products.count(),"totalOrders",orders.count(),"pendingSellers",sellers.findByStatus(com.bazaarhijau.backend.enums.SellerStatus.PENDING).size(),"pendingProducts",0); }
}
