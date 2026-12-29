package com.tcs.ecommerce.provider.product.service;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.provider.business.entity.Business;
import com.tcs.ecommerce.provider.business.repository.BusinessRepository;
import com.tcs.ecommerce.provider.product.dto.ProductRequest;
import com.tcs.ecommerce.provider.product.dto.ProductResponse;
import com.tcs.ecommerce.provider.product.entity.Category;
import com.tcs.ecommerce.provider.product.entity.Product;
import com.tcs.ecommerce.provider.product.entity.ProductCategory;
import com.tcs.ecommerce.provider.product.mapper.ProductMapper;
import com.tcs.ecommerce.provider.product.repository.CategoryRepository;
import com.tcs.ecommerce.provider.product.repository.ProductCategoryRepository;
import com.tcs.ecommerce.provider.product.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final BusinessRepository businessRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductCategoryRepository productCategoryRepository,
            BusinessRepository businessRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional
    public ProductResponse addProduct(
            ProductRequest request,
            AuthenticatedUser authUser
    ) {
        Business business = getBusiness(authUser);

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Product product = ProductMapper.toEntity(request, category);
        product.setBusiness(business);

        product = productRepository.save(product);

        ProductCategory productCategory = new ProductCategory();
        productCategory.setProduct(product);
        productCategory.setCategory(category);
        productCategoryRepository.save(productCategory);

        return ProductMapper.toResponse(product, category);
    }

    private Business getBusiness(AuthenticatedUser authUser) {
        return businessRepository.findByUser_Id(authUser.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Business not found for this user"
                ));
    }

    @Transactional
    public Page<ProductResponse> getProducts(
            AuthenticatedUser authUser,
            int page,
            int size,
            String name,
            UUID categoryId,
            String sortBy,
            String direction
    ) {
        Business business = getBusiness(authUser);

        Set<String> allowedSortFields = Set.of(
                "name", "price", "stock", "lastUpdatedAt"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException("Invalid sort direction");
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination values");
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> products = productRepository.searchProducts(
                business.getId(),
                name == null || name.isBlank() ? null : name,
                categoryId,
                pageable
        );

        return products.map(product -> {
            Category category = productCategoryRepository
                    .findByProduct_Id(product.getId())
                    .stream()
                    .findFirst()
                    .map(ProductCategory::getCategory)
                    .orElseThrow(() -> new IllegalStateException(
                            "Category not found for product"
                    ));

            return ProductMapper.toResponse(product, category);
        });
    }

    @Transactional
    public ProductResponse getProduct(
            UUID productId,
            AuthenticatedUser authUser
    ) {
        Business business = getBusiness(authUser);

        Product product = productRepository
                .findByIdAndBusiness_Id(productId, business.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found"
                ));

        Category category = productCategoryRepository
                .findByProduct_Id(product.getId())
                .stream()
                .findFirst()
                .map(ProductCategory::getCategory)
                .orElseThrow(() -> new IllegalStateException(
                        "Category not found for product"
                ));

        return ProductMapper.toResponse(product, category);
    }


    @Transactional
    public ProductResponse updateProduct(
            UUID productId,
            ProductRequest request,
            AuthenticatedUser authUser
    ) {
        Business business = getBusiness(authUser);

        Product product = productRepository
                .findByIdAndBusiness_Id(productId, business.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found"
                ));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found"
                ));

        product.setName(request.name());
        product.setDescription(request.description());
        product.setStock(request.stock());
        product.setPrice(request.price());

        product = productRepository.save(product);

        // Update the existing product-category relationship
        ProductCategory productCategory = productCategoryRepository
                .findByProduct_Id(product.getId())
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Product category relationship not found"
                ));

        productCategory.setCategory(category);
        productCategoryRepository.save(productCategory);

        return ProductMapper.toResponse(product, category);
    }

    @Transactional
    public void deleteProduct(
            UUID productId,
            AuthenticatedUser authUser
    ) {
        Business business = getBusiness(authUser);

        Product product = productRepository
                .findByIdAndBusiness_Id(productId, business.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found"
                ));

        // Delete category relationships first
        productCategoryRepository.deleteByProduct_Id(product.getId());

        // Then delete the product
        productRepository.delete(product);
    }
}