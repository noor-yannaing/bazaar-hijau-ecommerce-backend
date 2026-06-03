package com.bazaarhijau.backend.service;

import com.bazaarhijau.backend.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {
  @Value("${app.upload.dir:uploads}") private String uploadDir;
  @Value("${app.public-base-url:http://localhost:8000}") private String publicBaseUrl;
  private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

  public String store(MultipartFile file, String type) {
    if (file == null || file.isEmpty()) throw new BadRequestException("File is required");
    if (!ALLOWED.contains(file.getContentType())) throw new BadRequestException("Only JPG, PNG, WEBP, and GIF images are allowed");
    if (file.getSize() > 5 * 1024 * 1024) throw new BadRequestException("Image must be 5MB or smaller");
    String safeType = type == null || type.isBlank() ? "general" : type.replaceAll("[^a-zA-Z0-9_-]", "").toLowerCase();
    String ext = extension(file.getOriginalFilename());
    String filename = UUID.randomUUID() + ext;
    try {
      Path dir = Paths.get(uploadDir, safeType).toAbsolutePath().normalize();
      Files.createDirectories(dir);
      Path destination = dir.resolve(filename).normalize();
      Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
      return publicBaseUrl.replaceAll("/$", "") + "/uploads/" + safeType + "/" + filename;
    } catch (IOException e) {
      throw new BadRequestException("Could not upload image");
    }
  }

  private String extension(String original) {
    if (original == null || !original.contains(".")) return ".jpg";
    String ext = original.substring(original.lastIndexOf('.')).toLowerCase();
    return switch (ext) { case ".jpg", ".jpeg", ".png", ".webp", ".gif" -> ext; default -> ".jpg"; };
  }
}
