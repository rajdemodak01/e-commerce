package com.tcs.ecommerce.provider.product.repository;

import com.tcs.ecommerce.provider.product.entity.ProductCategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductCategoryRepository
        extends JpaRepository<ProductCategory, UUID> {

    List<ProductCategory> findByProduct_Id(UUID productId);

    void deleteByProduct_Id(UUID productId);
}