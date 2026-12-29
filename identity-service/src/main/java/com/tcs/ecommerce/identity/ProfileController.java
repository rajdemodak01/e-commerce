package com.tcs.ecommerce.identity;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/me")
public class ProfileController {
    private final AuthService auth;

    public ProfileController(AuthService auth) {
        this.auth = auth;
    }

    @GetMapping
    public Dtos.Profile me(@AuthenticationPrincipal Jwt jwt) {
        return auth.profile(UUID.fromString(jwt.getSubject()));
    }

    @PutMapping
    public Dtos.Profile update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dtos.ProfileUpdate body) {
        return auth.update(UUID.fromString(jwt.getSubject()), body);
    }
}
