package org.auth.service.auth.dao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import org.auth.service.auth.common.exception.CustomValidationException;
import org.auth.service.auth.model.RefreshToken;
import org.auth.service.auth.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Service
    class RefreshTokenService {

        private final RefreshTokenRepository repository;

        @Value("${jwt.refresh-expiration-ms:604800000}")
        private long refreshExpirationMs;

        private final SecureRandom secureRandom = new SecureRandom();

        public RefreshTokenService(RefreshTokenRepository repository) {
            this.repository = repository;
        }

        @Transactional
        public String createRefreshToken(User user) {

            byte[] randomBytes = new byte[32];
            secureRandom.nextBytes(randomBytes);

            String rawToken = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);

            RefreshToken refreshToken = new RefreshToken();

            refreshToken.setUser(user);
            refreshToken.setTokenHash(hashToken(rawToken));
            refreshToken.setCreatedAt(Instant.now());
            refreshToken.setExpiresAt(
                    Instant.now().plusMillis(refreshExpirationMs)
            );
            refreshToken.setRevoked(false);

            repository.save(refreshToken);

            return rawToken;
        }

        @Transactional
        public User rotateRefreshToken(String rawToken) {

            if (rawToken == null || rawToken.isBlank()) {
                throw new CustomValidationException(
                        "Refresh token is missing"
                );
            }

            String tokenHash = hashToken(rawToken);

            RefreshToken existing = repository
                    .findActiveTokenForUpdate(tokenHash)
                    .orElseThrow(() ->
                            new CustomValidationException(
                                    "Invalid refresh token"
                            )
                    );

            if (!existing.getExpiresAt().isAfter(Instant.now())) {
                existing.setRevoked(true);
                repository.save(existing);

                throw new CustomValidationException(
                        "Refresh token expired"
                );
            }

            User user = existing.getUser();

            // Revoke the old token before issuing another one.
            existing.setRevoked(true);
            repository.save(existing);

            return user;
        }

        @Transactional
        public void revokeRefreshToken(String rawToken) {

            if (rawToken == null || rawToken.isBlank()) {
                return;
            }

            repository.findActiveTokenForUpdate(hashToken(rawToken))
                    .ifPresent(token -> {
                        token.setRevoked(true);
                        repository.save(token);
                    });
        }

        private String hashToken(String token) {

            try {
                MessageDigest digest =
                        MessageDigest.getInstance("SHA-256");

                byte[] hash = digest.digest(
                        token.getBytes(StandardCharsets.UTF_8)
                );

                return Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(hash);

            } catch (Exception e) {
                throw new IllegalStateException(
                        "Unable to hash refresh token", e
                );
            }
        }
    }
}