package com.tcs.ecommerce.consumer;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class AddressController {
    public record ConsumerProfile(IdentityClient.Profile user, List<Address> addresses) {}

    private final AddressService service;
    private final IdentityClient identity;

    public AddressController(AddressService service, IdentityClient identity) {
        this.service = service;
        this.identity = identity;
    }

    /** Combines Identity data (over REST) with Consumer data. */
    @GetMapping("/consumer/profile")
    public ConsumerProfile profile(@AuthenticationPrincipal Jwt jwt) {
        return new ConsumerProfile(identity.me(jwt.getTokenValue()), service.list(userId(jwt)));
    }

    @GetMapping("/addresses")
    public List<Address> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(userId(jwt));
    }

    @GetMapping("/addresses/{id}")
    public Address get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.get(userId(jwt), id);
    }

    @PostMapping("/addresses") @ResponseStatus(HttpStatus.CREATED)
    public Address create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddressService.Request body) {
        identity.me(jwt.getTokenValue()); // confirm the user still exists
        return service.create(userId(jwt), body);
    }

    @PutMapping("/addresses/{id}")
    public Address update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                          @Valid @RequestBody AddressService.Request body) {
        return service.update(userId(jwt), id, body);
    }

    @DeleteMapping("/addresses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.delete(userId(jwt), id);
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
