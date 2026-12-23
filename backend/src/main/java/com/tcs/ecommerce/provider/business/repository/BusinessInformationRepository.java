package com.tcs.ecommerce.provider.business.repository;

import com.tcs.ecommerce.provider.business.entity.BusinessInformation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BusinessInformationRepository extends JpaRepository<BusinessInformation, UUID> {
    Optional<BusinessInformation> findByBusiness_Id(UUID businessId);

    boolean existsByBusiness_Id(UUID businessId);
}
