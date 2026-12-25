package com.tcs.ecommerce.consumer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(
    name = "product_categories",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_product_category",
        columnNames = {"product_id", "category_id"}
    )
)
@Getter
public class ProductCategory extends BaseEntity {
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "product_id", nullable = false, length = 36)
    private UUID productId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "category_id", nullable = false, length = 36)
    private UUID categoryId;
}
