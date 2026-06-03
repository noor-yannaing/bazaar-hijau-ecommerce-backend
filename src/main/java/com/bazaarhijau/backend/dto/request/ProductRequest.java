package com.bazaarhijau.backend.dto.request;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductRequest(@NotBlank String name, String description, @NotBlank String category, @NotNull @DecimalMin(value = "0.01", message = "Price must be greater than zero") BigDecimal price, String image, String thumbnail, String photos, Integer discount, Boolean discountable, Boolean freeShipping) {}
