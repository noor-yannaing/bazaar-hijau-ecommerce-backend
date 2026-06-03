package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.dto.request.*;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
  private final AuthService auth;
  @PostMapping("/register") public ApiResponse register(@Valid @RequestBody RegisterRequest req){ return auth.register(req); }
  @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest req){ return auth.login(req); }
  @PostMapping("/logout") public ApiResponse logout(){ return new ApiResponse(true, "Logged out"); }
  @PostMapping("/forgot-password") public ApiResponse forgot(@RequestBody Map<String,String> body){ return new ApiResponse(true, "Reset link sent to your email"); }
}
