package com.bazaarhijau.backend.dto.request;
public record ShopUpdateRequest(String shopName, String phone, String email, String country, String state, String logo, String banner, String bankQrCode, String story) {}
