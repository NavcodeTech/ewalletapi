package org.auth.service.auth.dto;

public record AuthSession(
        AuthResponse response,
        String refreshToken
) {
}
