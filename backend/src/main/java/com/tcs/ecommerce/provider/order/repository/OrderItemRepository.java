package com.tcs.ecommerce.provider.order.repository;

import com.tcs.ecommerce.provider.order.entity.Order;
import com.tcs.ecommerce.provider.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;


public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findByOrder_IdAndBusinessId(UUID orderId, UUID businessId);

    List<OrderItem> findByBusinessId(UUID businessId);

    @Query(
            value = """
                    SELECT DISTINCT o.*
                    FROM orders o
                    INNER JOIN orders_items oi ON oi.order_id = o.id
                    WHERE oi.business_id = :businessId
                    AND (:status IS NULL OR o.order_status = :status)
                    AND (:startDate IS NULL OR o.last_updated_at >= :startDate)
                    AND (:endDate IS NULL OR o.last_updated_at <= :endDate)
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT o.id)
                    FROM orders o
                    INNER JOIN orders_items oi ON oi.order_id = o.id
                    WHERE oi.business_id = :businessId
                    AND (:status IS NULL OR o.order_status = :status)
                    AND (:startDate IS NULL OR o.last_updated_at >= :startDate)
                    AND (:endDate IS NULL OR o.last_updated_at <= :endDate)
                    """,
            nativeQuery = true
    )
    Page<Order> findProviderOrders(
            @Param("businessId") UUID businessId,
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}