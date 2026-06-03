package com.bazaarhijau.backend.dto.response;
import java.math.BigDecimal;
public record ProductResponse(Long id, String name, BigDecimal price, Double rating, Integer sold, String category, String shop, Long shopId, String image, String description, Integer discount) {}
