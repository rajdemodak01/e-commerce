package com.tcs.ecommerce.provider.order.repository;

import com.tcs.ecommerce.provider.order.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
}