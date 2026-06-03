package com.bazaarhijau.backend.dto.request;
import jakarta.validation.constraints.NotBlank;
public record SellerApplicationRequest(@NotBlank String shopName, @NotBlank String country, @NotBlank String state, @NotBlank String phone, @NotBlank String category) {}
