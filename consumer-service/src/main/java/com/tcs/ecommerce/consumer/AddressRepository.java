package com.tcs.ecommerce.consumer;

import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    List<Address> findByUserIdOrderById(UUID userId);
    Optional<Address> findByIdAndUserId(UUID id, UUID userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Address a set a.isDefault = false where a.userId = :userId")
    void clearDefault(UUID userId);
}
