package com.tcs.ecommerce.provider.product.repository;

import com.tcs.ecommerce.provider.product.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
}