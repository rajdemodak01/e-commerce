package com.tcs.ecommerce.provider.order.service;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.provider.business.entity.Business;
import com.tcs.ecommerce.provider.business.repository.BusinessRepository;
import com.tcs.ecommerce.provider.order.dto.OrderListResponse;
import com.tcs.ecommerce.provider.order.entity.Order;
import com.tcs.ecommerce.provider.order.mapper.OrderMapper;
import com.tcs.ecommerce.provider.order.repository.OrderRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tcs.ecommerce.provider.order.dto.OrderDetailsResponse;
import com.tcs.ecommerce.provider.order.dto.OrderItemResponse;
import com.tcs.ecommerce.provider.order.dto.DeliveryAddressResponse;
import com.tcs.ecommerce.provider.order.entity.Address;
import com.tcs.ecommerce.provider.order.entity.OrderItem;
import com.tcs.ecommerce.provider.order.repository.AddressRepository;
import com.tcs.ecommerce.provider.order.repository.OrderItemRepository;

import java.util.List;
import java.util.UUID;

import java.time.LocalDateTime;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final BusinessRepository businessRepository;
    private final OrderItemRepository orderItemRepository;

    private final AddressRepository addressRepository;

    public OrderService(
            OrderRepository orderRepository,
            BusinessRepository businessRepository,
            OrderItemRepository orderItemRepository,
            AddressRepository addressRepository
    ) {
        this.orderRepository = orderRepository;
        this.businessRepository = businessRepository;
        this.orderItemRepository = orderItemRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional(readOnly = true)
    public Page<OrderListResponse> getOrders(
            AuthenticatedUser authUser,
            int page,
            int size,
            String status,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        Business business = businessRepository
                .findByUser_Id(authUser.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Business not found for this user"
                ));

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination values"
            );
        }

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Order> orders = orderRepository.findProviderOrders(
                business.getId().toString(),
                status == null || status.isBlank() ? null : status,
                startDate,
                endDate,
                pageable
        );

        return orders.map(OrderMapper::toListResponse);
    }

    @Transactional(readOnly = true)
    public OrderDetailsResponse getOrderDetails(
            AuthenticatedUser authUser,
            UUID orderId
    ) {
        Business business = businessRepository
                .findByUser_Id(authUser.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Business not found for this user"
                ));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Order not found"
                ));

        List<OrderItem> items = orderItemRepository.findByOrder_IdAndBusinessId(orderId, business.getId());

        if (items.isEmpty()) {
            throw new java.util.NoSuchElementException(
                    "Order not found for this business"
            );
        }

        DeliveryAddressResponse deliveryAddress = null;

        if (order.getAddressId() != null) {
            Address address = addressRepository.findById(order.getAddressId())
                    .orElse(null);

            if (address != null) {
                deliveryAddress = new DeliveryAddressResponse(
                        address.getId(),
                        address.getFullName(),
                        address.getPhone(),
                        address.getAddress(),
                        address.getCity(),
                        address.getState(),
                        address.getPinCode()
                );
            }
        }

        List<OrderItemResponse> itemResponses = items.stream()
                .map(OrderMapper::toItemResponse)
                .toList();

        return new OrderDetailsResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getPaymentMethod(),
                order.getPaymentStatus(),
                order.getOrderStatus(),
                deliveryAddress,
                itemResponses,
                order.getLastUpdatedAt()
        );
    }

    @Transactional
    public OrderDetailsResponse setOrderStatus(
            AuthenticatedUser authUser,
            UUID orderId,
            String status
    ) {
        Business business = businessRepository
                .findByUser_Id(authUser.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Business not found for this user"
                ));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Order not found"
                ));

        List<OrderItem> items = orderItemRepository
                .findByOrder_IdAndBusinessId(orderId, business.getId());

        if (items.isEmpty()) {
            throw new java.util.NoSuchElementException(
                    "Order not found for this business"
            );
        }

        order.setOrderStatus(status);

        orderRepository.save(order);

        return getOrderDetails(authUser, orderId);
    }
}