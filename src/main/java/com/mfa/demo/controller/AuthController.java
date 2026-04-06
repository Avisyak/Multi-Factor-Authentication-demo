package com.mfa.demo.controller;

import com.mfa.demo.dto.request.LoginRequest;
import com.mfa.demo.dto.request.RefreshTokenRequest;
import com.mfa.demo.dto.request.RegisterRequest;
import com.mfa.demo.dto.response.ApiSuccessResponse;
import com.mfa.demo.dto.response.AuthResponse;
import com.mfa.demo.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Handles user registration, login, token refresh and logout.
 *
 * All paths are under /api/v1/auth and are publicly accessible
 * (declared in SecurityConfig#PUBLIC_PATHS).
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ─── POST /api/v1/auth/register ──────────────────────────────────────────

    /**
     * Register a new user account.
     *
     * Request body: {@link RegisterRequest}
     * Response: access token + refresh token
     */
    @PostMapping("/register")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse data = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiSuccessResponse.<AuthResponse>builder()
                        .message("Registration successful")
                        .data(data)
                        .build());
    }

    // ─── POST /api/v1/auth/login ─────────────────────────────────────────────

    /**
     * Authenticate a user.
     *
     * - If 2FA is not enabled: returns access + refresh tokens immediately.
     * - If 2FA is enabled and {@code totpCode} is absent: returns
     *   {@code totpRequired=true} with no tokens — client must re-POST with code.
     * - If 2FA is enabled and {@code totpCode} is present and valid: returns tokens.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse data = authService.login(request);

        // 2FA challenge — no tokens issued yet
        if (data.isTotpRequired()) {
            return ResponseEntity
                    .status(HttpStatus.ACCEPTED)   // 202 signals "incomplete, need more info"
                    .body(ApiSuccessResponse.<AuthResponse>builder()
                            .success(false)
                            .message("2FA code required")
                            .data(data)
                            .build());
        }

        return ResponseEntity.ok(ApiSuccessResponse.<AuthResponse>builder()
                .message("Login successful")
                .data(data)
                .build());
    }

    // ─── POST /api/v1/auth/refresh ───────────────────────────────────────────

    /**
     * Exchange a valid refresh token for a new access + refresh token pair.
     * Old refresh token is revoked (token rotation).
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiSuccessResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse data = authService.refreshToken(request);
        return ResponseEntity.ok(ApiSuccessResponse.<AuthResponse>builder()
                .message("Tokens refreshed successfully")
                .data(data)
                .build());
    }

    // ─── POST /api/v1/auth/logout ────────────────────────────────────────────

    /**
     * Revoke all refresh tokens for the currently authenticated user.
     * Requires a valid Bearer access token.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiSuccessResponse<Void>> logout(
            @AuthenticationPrincipal UserDetails userDetails) {

        authService.logout(userDetails.getUsername());
        return ResponseEntity.ok(ApiSuccessResponse.<Void>builder()
                .message("Logged out successfully")
                .build());
    }
}
