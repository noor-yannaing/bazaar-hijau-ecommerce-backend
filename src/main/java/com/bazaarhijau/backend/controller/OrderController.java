package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.dto.request.OrderStatusUpdateRequest;
import com.bazaarhijau.backend.dto.response.ApiResponse;
import com.bazaarhijau.backend.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/orders") @RequiredArgsConstructor
public class OrderController {
  private final OrderService orders; private final CurrentUserService current;
  @GetMapping("/my") public List<Map<String,Object>> my(){ return orders.my(current.get()); }
  @GetMapping("/{id}") public Map<String,Object> detail(@PathVariable String id){ return orders.myDetail(current.get(), id); }
  @PostMapping public Map<String,Object> place(@RequestBody Map<String,Object> req){ return orders.place(current.get(), req); }
  @GetMapping("/shop") @PreAuthorize("hasRole('SELLER')") public List<Map<String,Object>> shop(){ return orders.shop(current.get()); }
  @PutMapping("/{id}/status") @PreAuthorize("hasRole('SELLER')") public ApiResponse status(@PathVariable String id, @Valid @RequestBody OrderStatusUpdateRequest req){ return orders.updateStatus(current.get(), id, req); }
}
