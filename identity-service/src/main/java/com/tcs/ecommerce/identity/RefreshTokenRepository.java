package com.tcs.ecommerce.identity;

import org.springframework.data.jpa.repository.*;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** Returns 0 if already revoked, so one token cannot be rotated twice. */
    @Modifying
    @Query("update RefreshToken t set t.revoked = true where t.id = :id and t.revoked = false")
    int revoke(Long id);

    @Modifying
    @Query("update RefreshToken t set t.revoked = true where t.userId = :userId")
    void revokeAll(UUID userId);
}
