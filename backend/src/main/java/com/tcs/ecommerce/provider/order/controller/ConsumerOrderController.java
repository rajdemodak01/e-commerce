package com.tcs.ecommerce.provider.order.controller;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.common.security.MockIdentityClient;
import com.tcs.ecommerce.provider.order.dto.OrderPlacementResponse;
import com.tcs.ecommerce.provider.order.dto.PlaceOrderRequest;
import com.tcs.ecommerce.provider.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/consumer/orders")
public class ConsumerOrderController {

    private final OrderService orderService;
    private final MockIdentityClient identityClient;

    public ConsumerOrderController(
            OrderService orderService,
            MockIdentityClient identityClient
    ) {
        this.orderService = orderService;
        this.identityClient = identityClient;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderPlacementResponse placeOrder(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        AuthenticatedUser authUser = identityClient.getCurrentUser(authorization);
        return orderService.placeConsumerOrder(authUser, request);
    }
}
