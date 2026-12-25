package com.tcs.ecommerce.consumer;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

/** Read-only catalogue. Writes will belong to the Business Service. */
@RestController
@RequestMapping("/api")
public class CatalogController {
    public record PageResponse(List<Product> items, int page, int size, long totalItems, int totalPages) {}

    private final ProductRepository products;
    private final CategoryRepository categories;

    public CatalogController(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return categories.findAll(Sort.by("name"));
    }

    @GetMapping("/categories/{id}")
    public Category category(@PathVariable UUID id) {
        return categories.findById(id).orElseThrow(() -> notFound("Category"));
    }

    @GetMapping("/categories/{id}/products")
    public PageResponse byCategory(@PathVariable UUID id,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        category(id);
        return query(null, id, page, size);
    }

    @GetMapping("/products")
    public PageResponse browse(@RequestParam(required = false) UUID categoryId,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {
        return query(null, categoryId, page, size);
    }

    @GetMapping("/products/search")
    public PageResponse search(@RequestParam String q,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size) {
        return query(q.trim(), null, page, size);
    }

    @GetMapping("/products/{id}")
    public Product product(@PathVariable UUID id) {
        return products.findById(id).orElseThrow(() -> notFound("Product"));
    }

    private PageResponse query(String q, UUID categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, 50), Sort.by("id"));
        Page<Product> result = products.find(q, categoryId, pageable);
        return new PageResponse(result.getContent(), result.getNumber(), result.getSize(),
            result.getTotalElements(), result.getTotalPages());
    }

    private static ResponseStatusException notFound(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }
}
