package com.bazaarhijau.backend.dto.request;
import jakarta.validation.constraints.NotBlank;
public record SellerStatusUpdateRequest(@NotBlank String status) {}
