package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.entity.User;
import com.bazaarhijau.backend.exception.BadRequestException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
  public User get(){
    Authentication a = SecurityContextHolder.getContext().getAuthentication();
    if (a == null || !(a.getPrincipal() instanceof User u)) throw new BadRequestException("Authentication required");
    return u;
  }
}
