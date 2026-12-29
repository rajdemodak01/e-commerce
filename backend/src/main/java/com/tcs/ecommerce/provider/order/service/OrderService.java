package com.tcs.ecommerce.provider.order.service;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.provider.business.entity.Business;
import com.tcs.ecommerce.provider.business.repository.BusinessRepository;
import com.tcs.ecommerce.provider.order.dto.DeliveryAddressResponse;
import com.tcs.ecommerce.provider.order.dto.OrderDetailsResponse;
import com.tcs.ecommerce.provider.order.dto.OrderItemResponse;
import com.tcs.ecommerce.provider.order.dto.OrderListResponse;
import com.tcs.ecommerce.provider.order.dto.OrderPlacementResponse;
import com.tcs.ecommerce.provider.order.dto.PlaceOrderRequest;
import com.tcs.ecommerce.provider.order.entity.Address;
import com.tcs.ecommerce.provider.order.entity.Order;
import com.tcs.ecommerce.provider.order.entity.OrderItem;
import com.tcs.ecommerce.provider.order.mapper.OrderMapper;
import com.tcs.ecommerce.provider.order.repository.AddressRepository;
import com.tcs.ecommerce.provider.order.repository.OrderItemRepository;
import com.tcs.ecommerce.provider.order.repository.OrderRepository;
import com.tcs.ecommerce.provider.product.entity.Product;
import com.tcs.ecommerce.provider.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final BusinessRepository businessRepository;
    private final OrderItemRepository orderItemRepository;

    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            BusinessRepository businessRepository,
            OrderItemRepository orderItemRepository,
            AddressRepository addressRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.businessRepository = businessRepository;
        this.orderItemRepository = orderItemRepository;
        this.addressRepository = addressRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderPlacementResponse placeConsumerOrder(
            AuthenticatedUser authUser,
            PlaceOrderRequest request
    ) {
        Address address = addressRepository
                .findByIdAndUserId(request.addressId(), authUser.getId())
                .orElseThrow(() -> new java.util.NoSuchElementException(
                        "Delivery address not found"
                ));

        Set<UUID> productIds = new HashSet<>();
        Map<UUID, Integer> quantities = new LinkedHashMap<>();
        for (PlaceOrderRequest.Item item : request.items()) {
            if (!productIds.add(item.productId())) {
                throw new IllegalArgumentException(
                        "Each product may appear only once in an order"
                );
            }
            quantities.put(item.productId(), item.quantity());
        }

        List<Product> products = productRepository.findAllForOrder(productIds);
        if (products.size() != productIds.size()) {
            throw new java.util.NoSuchElementException(
                    "One or more products are no longer available"
            );
        }

        Map<UUID, List<OrderItem>> itemsByBusiness = new LinkedHashMap<>();
        Map<UUID, BigDecimal> totalsByBusiness = new LinkedHashMap<>();
        for (Product product : products) {
            int quantity = quantities.get(product.getId());
            int stock = parseStock(product);
            if (stock < quantity) {
                throw new IllegalStateException(
                        "Not enough stock for " + product.getName()
                );
            }

            product.setStock(Integer.toString(stock - quantity));
            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(quantity));
            OrderItem item = new OrderItem();
            item.setProductId(product.getId());
            item.setBusinessId(product.getBusiness().getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getPrice());
            item.setQuantity(quantity);
            item.setTotalPrice(lineTotal);

            UUID businessId = product.getBusiness().getId();
            itemsByBusiness.computeIfAbsent(businessId, ignored -> new ArrayList<>())
                    .add(item);
            totalsByBusiness.merge(businessId, lineTotal, BigDecimal::add);
        }
        productRepository.saveAll(products);

        List<OrderDetailsResponse> placedOrders = new ArrayList<>();
        for (Map.Entry<UUID, List<OrderItem>> entry : itemsByBusiness.entrySet()) {
            Order order = new Order();
            order.setUserId(authUser.getId());
            order.setAddressId(address.getId());
            order.setTotalAmount(totalsByBusiness.get(entry.getKey()));
            order.setPaymentMethod("CASH_ON_DELIVERY");
            order.setPaymentStatus("PENDING");
            order.setOrderStatus("PLACED");
            Order savedOrder = orderRepository.save(order);

            List<OrderItem> orderItems = entry.getValue();
            orderItems.forEach(item -> item.setOrder(savedOrder));
            orderItemRepository.saveAll(orderItems);

            DeliveryAddressResponse deliveryAddress = new DeliveryAddressResponse(
                    address.getId(),
                    address.getFullName(),
                    address.getPhone(),
                    address.getAddress(),
                    address.getCity(),
                    address.getState(),
                    address.getPinCode()
            );
            placedOrders.add(new OrderDetailsResponse(
                    savedOrder.getId(),
                    savedOrder.getTotalAmount(),
                    savedOrder.getPaymentMethod(),
                    savedOrder.getPaymentStatus(),
                    savedOrder.getOrderStatus(),
                    deliveryAddress,
                    orderItems.stream().map(OrderMapper::toItemResponse).toList(),
                    savedOrder.getLastUpdatedAt()
            ));
        }

        return new OrderPlacementResponse(placedOrders);
    }

    private static int parseStock(Product product) {
        try {
            int stock = Integer.parseInt(product.getStock().trim());
            if (stock < 0) {
                throw new NumberFormatException("Negative stock");
            }
            return stock;
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Stock is not configured as a whole number for " + product.getName()
            );
        }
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