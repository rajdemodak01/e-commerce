package com.tcs.ecommerce.provider.product.mapper;

import com.tcs.ecommerce.provider.product.dto.ProductRequest;
import com.tcs.ecommerce.provider.product.dto.ProductResponse;
import com.tcs.ecommerce.provider.product.entity.Product;
import com.tcs.ecommerce.provider.product.entity.Category;

public class ProductMapper {

    public static Product toEntity(ProductRequest request, Category category) {
        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setStock(request.stock());
        product.setPrice(request.price());

        return product;
    }

    public static ProductResponse toResponse(
            Product product,
            Category category
    ) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStock(),
                product.getPrice(),
                category.getId(),
                category.getName(),
                product.getLastUpdatedAt()
        );
    }
}