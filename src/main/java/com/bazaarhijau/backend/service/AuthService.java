package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.config.JwtService;
import com.bazaarhijau.backend.dto.request.*;
import com.bazaarhijau.backend.dto.response.*;
import com.bazaarhijau.backend.entity.User;
import com.bazaarhijau.backend.enums.Role;
import com.bazaarhijau.backend.exception.BadRequestException;
import com.bazaarhijau.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class AuthService {
  private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager authManager; private final JwtService jwt;
  public ApiResponse register(RegisterRequest req){
    if (users.existsByEmail(req.email())) throw new BadRequestException("Email already exists");
    User user = User.builder().name(req.name()).email(req.email()).password(encoder.encode(req.password())).role(Role.CUSTOMER).username(req.email().split("@")[0]).build();
    users.save(user); return new ApiResponse(true, "Account created successfully");
  }
  public AuthResponse login(LoginRequest req){
    authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
    User u = users.findByEmail(req.email()).orElseThrow();
    return new AuthResponse(u.getId(), u.getRole().name().toLowerCase(), u.getName(), u.getEmail(), jwt.generateToken(u));
  }
}
