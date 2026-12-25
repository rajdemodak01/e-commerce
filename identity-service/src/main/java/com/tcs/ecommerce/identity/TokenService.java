package com.tcs.ecommerce.identity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final NimbusJwtDecoder resetDecoder;
    private final RefreshTokenRepository tokens;
    private final long accessMinutes;
    private final long refreshDays;
    private final SecureRandom random = new SecureRandom();

    public TokenService(JwtEncoder encoder, SecretKey key, RefreshTokenRepository tokens,
                        @Value("${app.jwt.access-minutes}") long accessMinutes,
                        @Value("${app.refresh-days}") long refreshDays) {
        this.encoder = encoder;
        this.resetDecoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        this.tokens = tokens;
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public Dtos.Tokens issue(User user) {
        String access = sign(user, "access", Duration.ofMinutes(accessMinutes), Map.of("roles", List.copyOf(user.getRoles())));
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken row = new RefreshToken();
        row.setUserId(user.getId());
        row.setTokenHash(hash(refresh));
        row.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshDays)));
        tokens.save(row);
        return new Dtos.Tokens(access, refresh, "Bearer", accessMinutes * 60);
    }

    /** The password fingerprint makes a reset token useless once the password changes. */
    public String resetToken(User user) {
        return sign(user, "reset", Duration.ofMinutes(10), Map.of("pwd", hash(user.getPasswordHash())));
    }

    public Jwt readResetToken(String token) {
        return resetDecoder.decode(token);
    }

    private String sign(User user, String type, Duration ttl, Map<String, Object> extra) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("identity-service").subject(user.getId().toString())
            .issuedAt(now).expiresAt(now.plus(ttl))
            .claim("type", type)
            .claims(c -> c.putAll(extra))
            .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    }

    static String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
