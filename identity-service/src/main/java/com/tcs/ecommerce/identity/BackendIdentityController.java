package com.tcs.ecommerce.identity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class BackendIdentityController {
    private final AuthService auth;

    public BackendIdentityController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping("/api/identity/me")
    public Dtos.AuthenticatedUser currentUser(@AuthenticationPrincipal Jwt jwt) {
        return auth.authenticatedUser(UUID.fromString(jwt.getSubject()));
    }
}
