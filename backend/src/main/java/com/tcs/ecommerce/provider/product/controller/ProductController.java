package com.tcs.ecommerce.provider.product.controller;

import com.tcs.ecommerce.common.security.AuthenticatedUser;
import com.tcs.ecommerce.common.security.MockIdentityClient;
import com.tcs.ecommerce.provider.product.dto.ProductRequest;
import com.tcs.ecommerce.provider.product.dto.ProductResponse;
import com.tcs.ecommerce.provider.product.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/provider/products")
public class ProductController {

    private final ProductService productService;
    private final MockIdentityClient identityClient;

    public ProductController(
            ProductService productService,
            MockIdentityClient identityClient
    ) {
        this.productService = productService;
        this.identityClient = identityClient;
    }

    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse addProduct(
            @Valid @RequestBody ProductRequest request,
            @RequestHeader("Authorization") String authorization
    ) {
        AuthenticatedUser authUser =
                identityClient.getCurrentUser(authorization);

        return productService.addProduct(request, authUser);
    }


    @GetMapping("/list")
    public Page<ProductResponse> getProducts(
            @RequestHeader("Authorization") String authorization,

            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,

            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "categoryId", required = false) UUID categoryId,

            @RequestParam(name = "sortBy", defaultValue = "lastUpdatedAt") String sortBy,
            @RequestParam(name = "direction", defaultValue = "desc") String direction
    ) {
        AuthenticatedUser authUser =
                identityClient.getCurrentUser(authorization);

        return productService.getProducts(
                authUser, page, size, name, categoryId, sortBy, direction
        );
    }

    @GetMapping("/get")
    public ProductResponse getProduct(
            @RequestParam(name = "id") UUID productId,
            @RequestHeader("Authorization") String authorization
    ) {
        AuthenticatedUser authUser =
                identityClient.getCurrentUser(authorization);

        return productService.getProduct(productId, authUser);
    }

    @PostMapping("/set")
    public ProductResponse updateProduct(
            @RequestParam(name = "id") UUID productId,
            @Valid @RequestBody ProductRequest request,
            @RequestHeader("Authorization") String authorization
    ) {
        AuthenticatedUser authUser =
                identityClient.getCurrentUser(authorization);

        return productService.updateProduct(
                productId, request, authUser
        );
    }

    @PostMapping("/delete")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> deleteProduct(
            @RequestParam(name = "id") UUID productId,
            @RequestHeader("Authorization") String authorization
    ) {
        AuthenticatedUser authUser =
                identityClient.getCurrentUser(authorization);

        productService.deleteProduct(productId, authUser);

        return Map.of("message", "Product deleted successfully");
    }
}