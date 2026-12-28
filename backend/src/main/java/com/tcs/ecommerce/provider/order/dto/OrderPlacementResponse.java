package com.tcs.ecommerce.provider.order.dto;

import java.util.List;

public record OrderPlacementResponse(List<OrderDetailsResponse> orders) {
}
