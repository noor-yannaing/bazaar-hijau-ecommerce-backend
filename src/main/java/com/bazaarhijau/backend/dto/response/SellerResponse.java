package com.bazaarhijau.backend.dto.response;
import java.math.BigDecimal;
public record SellerResponse(Long id, String shopName, String ownerName, String email, String category, String country, String state, String phone, String status, boolean verified, BigDecimal revenue, long orders, long products, String story, String logo, String banner, String bankQrCode) {}
