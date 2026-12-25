package com.tcs.ecommerce.consumer;

import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AddressService {
    public record Request(@NotBlank @Size(max = 150) String fullName,
                          @NotBlank @Size(max = 20) String phone,
                          @NotBlank @Size(max = 500) String address,
                          @NotBlank @Size(max = 100) String city,
                          @NotBlank @Size(max = 100) String state,
                          @NotBlank @Size(max = 10) String pinCode,
                          boolean isDefault) {}

    private final AddressRepository addresses;

    public AddressService(AddressRepository addresses) {
        this.addresses = addresses;
    }

    public List<Address> list(UUID userId) {
        return addresses.findByUserIdOrderById(userId);
    }

    public Address get(UUID userId, UUID id) {
        return addresses.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found"));
    }

    public Address create(UUID userId, Request request) {
        if (request.isDefault()) addresses.clearDefault(userId);
        Address address = new Address();
        address.setUserId(userId);
        apply(address, request);
        return addresses.save(address);
    }

    public Address update(UUID userId, UUID id, Request request) {
        get(userId, id);
        if (request.isDefault()) addresses.clearDefault(userId);
        Address address = get(userId, id);
        apply(address, request);
        return address;
    }

    public void delete(UUID userId, UUID id) {
        addresses.delete(get(userId, id));
    }

    private static void apply(Address a, Request r) {
        a.setFullName(r.fullName());
        a.setPhone(r.phone());
        a.setAddress(r.address());
        a.setCity(r.city());
        a.setState(r.state());
        a.setPinCode(r.pinCode());
        a.setIsDefault(r.isDefault());
    }
}
