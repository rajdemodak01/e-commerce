package com.tcs.ecommerce.provider.order.controller;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.common.security.MockIdentityClient;
import com.tcs.ecommerce.provider.order.dto.OrderDetailsResponse;
import com.tcs.ecommerce.provider.order.dto.OrderListResponse;
import com.tcs.ecommerce.provider.order.dto.OrderStatusRequest;
import com.tcs.ecommerce.provider.order.service.OrderService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/provider/orders")
public class OrderController {

    private final OrderService orderService;
    private final MockIdentityClient mockIdentityClient;

    public OrderController(
            OrderService orderService,
            MockIdentityClient mockIdentityClient
    ) {
        this.orderService = orderService;
        this.mockIdentityClient = mockIdentityClient;
    }

    @GetMapping("/list")
    public Page<OrderListResponse> getOrders(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate
    ) {
        AuthenticatedUser authUser =
                mockIdentityClient.getCurrentUser(authorization);

        return orderService.getOrders(
                authUser,
                page,
                size,
                status,
                startDate,
                endDate
        );
    }

    @GetMapping("/get")
    public OrderDetailsResponse getOrderDetails(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "id") UUID orderId
    ) {
        AuthenticatedUser authUser =
                mockIdentityClient.getCurrentUser(authorization);

        return orderService.getOrderDetails(authUser, orderId);
    }

    @PostMapping("/set")
    public OrderDetailsResponse setOrderStatus(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "id") UUID orderId,
            @Valid @RequestBody OrderStatusRequest request
    ) {
        AuthenticatedUser authUser =
                mockIdentityClient.getCurrentUser(authorization);

        return orderService.setOrderStatus(
                authUser,
                orderId,
                request.status()
        );
    }
}