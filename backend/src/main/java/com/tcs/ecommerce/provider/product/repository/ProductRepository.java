package com.tcs.ecommerce.provider.product.repository;

import com.tcs.ecommerce.provider.product.entity.Product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findByIdAndBusiness_Id(UUID productId, UUID businessId);

    boolean existsByNameAndBusiness_Id(String name, UUID businessId);


    @Query("""
            SELECT DISTINCT p
            FROM Product p
            WHERE p.business.id = :businessId
            AND (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
            AND (
                :categoryId IS NULL OR EXISTS (
                    SELECT pc.id
                    FROM ProductCategory pc
                    WHERE pc.product = p
                    AND pc.category.id = :categoryId
                )
            )
            """)
    Page<Product> searchProducts(
            @Param("businessId") UUID businessId,
            @Param("name") String name,
            @Param("categoryId") UUID categoryId,
            Pageable pageable
    );
}