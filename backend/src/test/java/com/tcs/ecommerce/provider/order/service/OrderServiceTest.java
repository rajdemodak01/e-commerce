package com.tcs.ecommerce.provider.order.service;

import com.tcs.ecommerce.common.entity.BaseEntity;
import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.provider.business.entity.Business;
import com.tcs.ecommerce.provider.business.repository.BusinessRepository;
import com.tcs.ecommerce.provider.order.dto.OrderPlacementResponse;
import com.tcs.ecommerce.provider.order.dto.PlaceOrderRequest;
import com.tcs.ecommerce.provider.order.entity.Address;
import com.tcs.ecommerce.provider.order.entity.Order;
import com.tcs.ecommerce.provider.order.entity.OrderItem;
import com.tcs.ecommerce.provider.order.repository.AddressRepository;
import com.tcs.ecommerce.provider.order.repository.OrderItemRepository;
import com.tcs.ecommerce.provider.order.repository.OrderRepository;
import com.tcs.ecommerce.provider.product.entity.Product;
import com.tcs.ecommerce.provider.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Test
    void placesCashOnDeliveryOrderAndDecrementsStock() {
        OrderRepository orders = mock(OrderRepository.class);
        BusinessRepository businesses = mock(BusinessRepository.class);
        OrderItemRepository orderItems = mock(OrderItemRepository.class);
        AddressRepository addresses = mock(AddressRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        OrderService service = new OrderService(orders, businesses, orderItems, addresses, products);

        UUID userId = UUID.randomUUID();
        UUID addressId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID businessId = UUID.randomUUID();
        Address address = new Address();
        address.setFullName("A Customer");
        when(addresses.findByIdAndUserId(addressId, userId)).thenReturn(Optional.of(address));

        Business business = new Business();
        setEntityId(business, businessId);
        Product product = new Product();
        setEntityId(product, productId);
        product.setBusiness(business);
        product.setName("Linen tote");
        product.setPrice(new BigDecimal("125.50"));
        product.setStock("5");
        when(products.findAllForOrder(Set.of(productId))).thenReturn(List.of(product));
        when(orders.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            setEntityId(order, UUID.randomUUID());
            return order;
        });

        AuthenticatedUser user = new AuthenticatedUser(userId, "A Customer", "customer@example.test", "CONSUMER");
        PlaceOrderRequest request = new PlaceOrderRequest(
                addressId,
                List.of(new PlaceOrderRequest.Item(productId, 2))
        );

        OrderPlacementResponse response = service.placeConsumerOrder(user, request);

        assertEquals("3", product.getStock());
        assertEquals(1, response.orders().size());
        assertEquals(new BigDecimal("251.00"), response.orders().getFirst().totalAmount());
        assertEquals("CASH_ON_DELIVERY", response.orders().getFirst().paymentMethod());
        assertEquals("PENDING", response.orders().getFirst().paymentStatus());
        assertEquals("PLACED", response.orders().getFirst().orderStatus());
        assertEquals(2, response.orders().getFirst().items().getFirst().quantity());
        verify(orderItems).saveAll(any());
    }

    @Test
    void rejectsOrderWhenProductStockIsInsufficient() {
        OrderRepository orders = mock(OrderRepository.class);
        BusinessRepository businesses = mock(BusinessRepository.class);
        OrderItemRepository orderItems = mock(OrderItemRepository.class);
        AddressRepository addresses = mock(AddressRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        OrderService service = new OrderService(orders, businesses, orderItems, addresses, products);

        UUID userId = UUID.randomUUID();
        UUID addressId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Address address = new Address();
        when(addresses.findByIdAndUserId(addressId, userId)).thenReturn(Optional.of(address));
        Product product = new Product();
        setEntityId(product, productId);
        product.setName("Linen tote");
        product.setStock("1");
        when(products.findAllForOrder(Set.of(productId))).thenReturn(List.of(product));

        PlaceOrderRequest request = new PlaceOrderRequest(
                addressId,
                List.of(new PlaceOrderRequest.Item(productId, 2))
        );

        assertThrows(IllegalStateException.class, () -> service.placeConsumerOrder(
                new AuthenticatedUser(userId, "A Customer", "customer@example.test", "CONSUMER"),
                request
        ));
        verify(orders, never()).save(any(Order.class));
    }

    private static void setEntityId(BaseEntity entity, UUID id) {
        try {
            Field idField = BaseEntity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
