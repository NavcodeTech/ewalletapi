package org.auth.service.auth.controller;

import org.auth.service.auth.dto.AuthRequest;
import org.auth.service.auth.dto.AuthResponse;
import org.auth.service.auth.dto.AuthSession;
import org.auth.service.auth.dto.LoginRequest;
import org.auth.service.auth.service.AuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class  AuthenticationController {

    private static final String REFRESH_COOKIE = "navtech_refresh";

    @Autowired
    private AuthService authService;

    @Value("${app.auth.cookie-secure:false}")
    private boolean cookieSecure;

    @Value("${app.frontend-origin}")
    private String frontendOrigin;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody AuthRequest request) {

        AuthSession session = authService.register(request);

        return ResponseEntity.ok()
                .header(
                        "Set-Cookie",
                        createRefreshCookie(session.refreshToken()).toString()
                )
                .body(session.response());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthSession session = authService.login(request);

        return ResponseEntity.ok()
                .header(
                        "Set-Cookie",
                        createRefreshCookie(session.refreshToken()).toString()
                )
                .body(session.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(
                    name = REFRESH_COOKIE,
                    required = false
            ) String refreshToken,
            HttpServletRequest request) {

        validateOrigin(request);

        AuthSession session = authService.refresh(refreshToken);

        return ResponseEntity.ok()
                .header(
                        "Set-Cookie",
                        createRefreshCookie(session.refreshToken()).toString()
                )
                .body(session.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = REFRESH_COOKIE,
                    required = false
            ) String refreshToken,
            HttpServletRequest request) {

        validateOrigin(request);

        authService.logout(refreshToken);

        return ResponseEntity.noContent()
                .header(
                        "Set-Cookie",
                        clearRefreshCookie().toString()
                )
                .build();
    }

    private ResponseCookie createRefreshCookie(String token) {

        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/auth")
                .maxAge(7 * 24 * 60 * 60)
                .build();
    }

    private ResponseCookie clearRefreshCookie() {

        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/auth")
                .maxAge(0)
                .build();
    }

    private void validateOrigin(HttpServletRequest request) {

        String origin = request.getHeader("Origin");

        if (!frontendOrigin.equals(origin)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid request origin"
            );
        }
    }
}
