package com.tcs.ecommerce.provider.product.entity;

import com.tcs.ecommerce.common.entity.BaseEntity;
import com.tcs.ecommerce.provider.business.entity.Business;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 100)
    private String stock;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
}