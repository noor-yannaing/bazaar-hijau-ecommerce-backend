package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.dto.request.ProductRequest;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/products") @RequiredArgsConstructor
public class ProductController {
  private final ProductService products; private final CurrentUserService current;
  @GetMapping public Map<String,Object> all(@RequestParam(required=false) String category, @RequestParam(required=false) String search){ return products.all(category, search); }
  @GetMapping("/mine") @PreAuthorize("hasRole('SELLER')") public Map<String,Object> mine(){ return products.mine(current.get()); }
  @GetMapping("/mine/{id}") @PreAuthorize("hasRole('SELLER')") public ProductResponse sellerOne(@PathVariable Long id){ return products.sellerOne(current.get(), id); }
  @GetMapping("/{id}") public ProductResponse one(@PathVariable Long id){ return products.one(id); }
  @PostMapping @PreAuthorize("hasRole('SELLER')") public Map<String,Object> create(@Valid @RequestBody ProductRequest req){ return products.create(current.get(), req); }
  @PutMapping("/{id}") @PreAuthorize("hasRole('SELLER')") public ApiResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest req){ return products.update(current.get(), id, req); }
  @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('SELLER','ADMIN')") public ApiResponse delete(@PathVariable Long id){ return products.delete(current.get(), id); }
  @PutMapping("/{id}/status") @PreAuthorize("hasRole('ADMIN')") public ApiResponse status(@PathVariable Long id, @RequestBody Map<String,String> body){ return products.status(id, body.get("status")); }
}
