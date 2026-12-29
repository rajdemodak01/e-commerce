package com.tcs.ecommerce.consumer;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
public class Product extends BaseEntity {
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "business_id", nullable = false, length = 36)
    private UUID businessId;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    @Column(nullable = false, length = 100)
    private String stock;
}
