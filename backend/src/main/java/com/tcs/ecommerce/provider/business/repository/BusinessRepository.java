package com.tcs.ecommerce.provider.business.repository;

import com.tcs.ecommerce.provider.business.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BusinessRepository extends JpaRepository<Business, UUID> {
    Optional<Business> findByUser_Id(UUID userId);

    boolean existsByUser_Id(UUID userId);

}
