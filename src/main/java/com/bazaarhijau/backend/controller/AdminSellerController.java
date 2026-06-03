package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.dto.request.SellerStatusUpdateRequest;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.service.SellerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/admin/sellers") @RequiredArgsConstructor @PreAuthorize("hasRole('ADMIN')")
public class AdminSellerController {
  private final SellerService sellers;
  @GetMapping public List<SellerResponse> all(){ return sellers.all(); }
  @PutMapping("/{id}/status") public ApiResponse status(@PathVariable Long id, @Valid @RequestBody SellerStatusUpdateRequest req){ return sellers.updateStatus(id, req.status()); }
  @PutMapping("/{id}/verify") public ApiResponse verify(@PathVariable Long id){ return sellers.verify(id); }
}
