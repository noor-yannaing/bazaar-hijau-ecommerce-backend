package com.bazaarhijau.backend.dto.response;
import java.math.BigDecimal;
public record SellerDashboardResponse(BigDecimal revenue, long orders, long products, long pendingOrders, long inProgressOrders, long inShippingOrders, long deliveredOrders) {}
