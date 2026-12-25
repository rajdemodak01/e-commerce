package com.tcs.ecommerce.identity;

import jakarta.validation.constraints.*;
import java.util.Set;
import java.util.UUID;

public final class Dtos {
    private Dtos() {}

    public record Signup(@NotBlank @Size(max = 100) String firstName,
                         @NotBlank @Size(max = 100) String lastName,
                         @NotBlank @Email @Size(max = 255) String email,
                         @NotBlank @Size(min = 8, max = 72) String password) {}
    public record Signin(@NotBlank String email, @NotBlank String password) {}
    public record Refresh(@NotBlank String refreshToken) {}
    public record ProfileUpdate(@NotBlank @Size(max = 100) String firstName,
                                @NotBlank @Size(max = 100) String lastName) {}
    public record Forgot(@NotBlank @Email String email) {}
    public record Reset(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String newPassword) {}
    public record Tokens(String accessToken, String refreshToken, String tokenType, long expiresIn) {}
    public record Profile(UUID id, String firstName, String lastName, String email,
                          String accountStatus, Set<String> roles) {
        static Profile of(User u) {
            return new Profile(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(),
                u.getAccountStatus(), u.getRoles());
        }
    }
    public record AuthenticatedUser(UUID id, String fullName, String email, String role) {}
    public record Message(String message) {}
}
