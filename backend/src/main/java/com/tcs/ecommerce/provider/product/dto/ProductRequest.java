package com.tcs.ecommerce.provider.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequest(
        @NotBlank
        @Size(max = 200)
        String name,

        String description,

        @NotBlank
        @Size(max = 100)
        String stock,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal price,

        @NotNull
        UUID categoryId
) {
}