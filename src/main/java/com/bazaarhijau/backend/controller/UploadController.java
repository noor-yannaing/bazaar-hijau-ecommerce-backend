package com.bazaarhijau.backend.controller;

import com.bazaarhijau.backend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController @RequestMapping("/api/uploads") @RequiredArgsConstructor
public class UploadController {
  private final FileStorageService storage;

  @PostMapping
  @PreAuthorize("isAuthenticated()")
  public Map<String, Object> upload(@RequestParam("file") MultipartFile file, @RequestParam(required=false) String type) {
    return Map.of("success", true, "url", storage.store(file, type));
  }
}
