package com.tcs.ecommerce.identity;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Service
@Transactional
public class AuthService {
    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwords;
    private final TokenService tokens;
    private final boolean logResetToken;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwords,
                       TokenService tokens, @Value("${app.reset.log-token}") boolean logResetToken) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.passwords = passwords;
        this.tokens = tokens;
        this.logResetToken = logResetToken;
    }

    public Dtos.Profile signup(Dtos.Signup request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwords.encode(request.password()));
        user.setAccountStatus("ACTIVE");
        user.getRoles().add("CONSUMER");
        return Dtos.Profile.of(users.save(user));
    }

    public Dtos.Tokens signin(Dtos.Signin request) {
        User user = users.findByEmail(normalize(request.email()))
            .filter(u -> passwords.matches(request.password(), u.getPasswordHash()))
            .orElseThrow(() -> unauthorized("Invalid email or password"));
        return tokens.issue(user);
    }

    public Dtos.Tokens refresh(String token) {
        RefreshToken row = refreshTokens.findByTokenHash(TokenService.hash(token))
            .filter(t -> !t.isRevoked() && t.getExpiresAt().isAfter(Instant.now()))
            .orElseThrow(() -> unauthorized("Invalid refresh token"));
        if (refreshTokens.revoke(row.getId()) == 0) throw unauthorized("Invalid refresh token");
        return tokens.issue(find(row.getUserId()));
    }

    public void logout(String token) {
        refreshTokens.findByTokenHash(TokenService.hash(token)).ifPresent(t -> refreshTokens.revoke(t.getId()));
    }

    public Dtos.Profile profile(UUID id) {
        return Dtos.Profile.of(find(id));
    }

    public Dtos.AuthenticatedUser authenticatedUser(UUID id) {
        User user = find(id);
        String role = user.getRoles().stream().sorted().findFirst().orElse("CONSUMER");
        return new Dtos.AuthenticatedUser(user.getId(),
            user.getFirstName() + " " + user.getLastName(), user.getEmail(), role);
    }

    public Dtos.Profile update(UUID id, Dtos.ProfileUpdate request) {
        User user = find(id);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        return Dtos.Profile.of(user);
    }

    public void forgotPassword(String email) {
        users.findByEmail(normalize(email)).ifPresent(user -> {
            // No mail server yet. Enable only for local testing.
            if (logResetToken) log.info("Password reset token: {}", tokens.resetToken(user));
        });
    }

    public void resetPassword(Dtos.Reset request) {
        Jwt jwt;
        try {
            jwt = tokens.readResetToken(request.token());
        } catch (JwtException e) {
            throw badReset();
        }
        if (!"reset".equals(jwt.getClaimAsString("type"))) throw badReset();
        User user = find(UUID.fromString(jwt.getSubject()));
        if (!TokenService.hash(user.getPasswordHash()).equals(jwt.getClaimAsString("pwd"))) throw badReset();
        user.setPasswordHash(passwords.encode(request.newPassword()));
        users.saveAndFlush(user);
        refreshTokens.revokeAll(user.getId());
    }

    private User find(UUID id) {
        return users.findById(id).orElseThrow(() -> unauthorized("User not found"));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static ResponseStatusException unauthorized(String reason) {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, reason);
    }

    private static ResponseStatusException badReset() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired reset token");
    }
}
