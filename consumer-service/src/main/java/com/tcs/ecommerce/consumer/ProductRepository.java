package com.tcs.ecommerce.consumer;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @Query("""
        select p from Product p
        where (:q is null or lower(p.name) like lower(concat('%', :q, '%')))
          and (:categoryId is null or exists (
              select pc.id from ProductCategory pc
              where pc.productId = p.id and pc.categoryId = :categoryId
          ))
        """)
    Page<Product> find(String q, UUID categoryId, Pageable pageable);
}
