package com.tcs.ecommerce.provider.order.mapper;

import com.tcs.ecommerce.provider.order.dto.OrderItemResponse;
import com.tcs.ecommerce.provider.order.dto.OrderListResponse;
import com.tcs.ecommerce.provider.order.entity.Order;
import com.tcs.ecommerce.provider.order.entity.OrderItem;

public class OrderMapper {

    public static OrderListResponse toListResponse(Order order) {
        return new OrderListResponse(
                order.getId(),
                order.getOrderStatus(),
                order.getPaymentStatus(),
                order.getLastUpdatedAt()
        );
    }

    public static OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getProductId(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getTotalPrice()
        );
    }
}