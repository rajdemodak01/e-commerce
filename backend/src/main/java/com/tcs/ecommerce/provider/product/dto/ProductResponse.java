package com.tcs.ecommerce.provider.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        String stock,
        BigDecimal price,
        UUID categoryId,
        String categoryName,
        LocalDateTime lastUpdatedAt
) {
}