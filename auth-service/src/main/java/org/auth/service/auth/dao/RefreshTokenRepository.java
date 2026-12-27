package org.auth.service.auth.dao;

import java.util.Optional;

import org.auth.service.auth.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;

@Repository
public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM RefreshToken r
        WHERE r.tokenHash = :tokenHash
        AND r.revoked = false
    """)
    Optional<RefreshToken> findActiveTokenForUpdate(
            @Param("tokenHash") String tokenHash
    );
}
