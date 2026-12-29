package com.tcs.ecommerce.provider.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrderStatusRequest(

        @NotBlank(message = "Order status is required")
        @Size(max = 30, message = "Order status cannot exceed 30 characters")
        String status

) {}