package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.dto.request.*;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/sellers") @RequiredArgsConstructor
public class SellerController {
  private final SellerService sellers; private final CurrentUserService current;
  @PostMapping("/apply") public ApiResponse apply(@Valid @RequestBody SellerApplicationRequest req){ return sellers.apply(current.get(), req); }
  @GetMapping("/dashboard") @PreAuthorize("hasRole('SELLER')") public SellerDashboardResponse dashboard(){ return sellers.dashboard(current.get()); }
  @GetMapping("/shop") @PreAuthorize("hasRole('SELLER')") public SellerResponse shop(){ return sellers.shop(current.get()); }
  @PutMapping("/shop") @PreAuthorize("hasRole('SELLER')") public ApiResponse update(@RequestBody ShopUpdateRequest req){ return sellers.updateShop(current.get(), req); }
  @GetMapping("/{id}/profile") public Map<String,Object> publicProfile(@PathVariable Long id){ return sellers.publicProfile(id); }
}
