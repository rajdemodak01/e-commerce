package com.tcs.ecommerce.provider.order.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderListResponse(
        UUID id,
        String orderStatus,
        String paymentStatus,
        LocalDateTime lastUpdatedAt
) {
}