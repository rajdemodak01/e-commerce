package com.tcs.ecommerce.provider.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDetailsResponse(
        UUID id,
        BigDecimal totalAmount,
        String paymentMethod,
        String paymentStatus,
        String orderStatus,
        DeliveryAddressResponse deliveryAddress,
        List<OrderItemResponse> items,
        LocalDateTime lastUpdatedAt
) {
}