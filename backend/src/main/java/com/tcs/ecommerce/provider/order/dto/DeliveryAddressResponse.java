package com.tcs.ecommerce.provider.order.dto;

import java.util.UUID;

public record DeliveryAddressResponse(
        UUID id,
        String fullName,
        String phone,
        String address,
        String city,
        String state,
        String pinCode
) {
}