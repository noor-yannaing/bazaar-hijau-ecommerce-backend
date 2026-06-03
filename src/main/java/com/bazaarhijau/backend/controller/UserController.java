package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.dto.response.ApiResponse;
import com.bazaarhijau.backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequiredArgsConstructor
public class UserController {
  private final UserService users; private final CurrentUserService current;
  @GetMapping("/api/users/profile") public Map<String,Object> profile(){ return users.profile(current.get()); }
  @PutMapping("/api/users/profile") public ApiResponse update(@RequestBody Map<String,Object> data){ return users.update(current.get(), data); }
  @GetMapping("/api/admin/users") @PreAuthorize("hasRole('ADMIN')") public List<Map<String,Object>> adminAll(){ return users.adminAll(); }
  @PutMapping("/api/admin/users/{id}/status") @PreAuthorize("hasRole('ADMIN')") public ApiResponse userStatus(@PathVariable Long id, @RequestBody Map<String,String> body){ return users.status(id, body.get("status")); }
}
