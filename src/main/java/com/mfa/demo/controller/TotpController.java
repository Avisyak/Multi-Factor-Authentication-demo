package com.mfa.demo.controller;

import com.mfa.demo.dto.request.TotpVerifyRequest;
import com.mfa.demo.dto.response.ApiSuccessResponse;
import com.mfa.demo.dto.response.TotpSetupResponse;
import com.mfa.demo.service.TotpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * All endpoints require a valid Bearer access token.
 *
 * Typical 2FA setup flow:
 *   1. POST /api/v1/2fa/setup   → get QR code / secret
 *   2. User scans QR in Google Authenticator
 *   3. POST /api/v1/2fa/enable  → submit first code to confirm
 *
 * 2FA disable flow:
 *   4. POST /api/v1/2fa/disable
 *
 * Stand-alone verification:
 *   5. POST /api/v1/2fa/verify  → check a code without logging in
 */
@RestController
@RequestMapping("/api/v1/2fa")
@RequiredArgsConstructor
public class TotpController {

    private final TotpService totpService;

    // ─── POST /api/v1/2fa/setup ──────────────────────────────────────────────

    /**
     * Generate a new TOTP secret and QR code for the authenticated user.
     * 2FA is NOT yet enabled — the user must confirm with /enable.
     */
    @PostMapping("/setup")
    public ResponseEntity<ApiSuccessResponse<TotpSetupResponse>> setup(
            @AuthenticationPrincipal UserDetails userDetails) {

        TotpSetupResponse data = totpService.initiateSetup(userDetails.getUsername());
        return ResponseEntity.ok(ApiSuccessResponse. <TotpSetupResponse>builder()
                .message("TOTP setup initiated. Scan the QR code then call /enable with your first code.")
                .data(data)
                .build());
    }

    // ─── POST /api/v1/2fa/enable ─────────────────────────────────────────────

    /**
     * Confirm 2FA setup by submitting the first 6-digit code.
     * On success, 2FA is permanently enabled for the account.
     */
    @PostMapping("/enable")
    public ResponseEntity<ApiSuccessResponse<Void>> enable(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TotpVerifyRequest request) {

        totpService.enableTotp(userDetails.getUsername(), request.getCode());
        return ResponseEntity.ok(ApiSuccessResponse.<Void>builder()
                .message("Two-factor authentication has been enabled on your account.")
                .build());
    }

    // ─── POST /api/v1/2fa/disable ────────────────────────────────────────────

    /**
     * Disable 2FA for the authenticated user.
     * The TOTP secret is also cleared.
     */
    @PostMapping("/disable")
    public ResponseEntity<ApiSuccessResponse<Void>> disable(
            @AuthenticationPrincipal UserDetails userDetails) {

        totpService.disableTotp(userDetails.getUsername());
        return ResponseEntity.ok(ApiSuccessResponse.<Void>builder()
                .message("Two-factor authentication has been disabled.")
                .build());
    }

    // ─── POST /api/v1/2fa/verify ─────────────────────────────────────────────

    /**
     * Verify a TOTP code for the currently authenticated user.
     * Useful for re-confirmation before sensitive operations.
     */
    @PostMapping("/verify")
    public ResponseEntity<ApiSuccessResponse<Void>> verify(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TotpVerifyRequest request) {

        boolean ok = totpService.verify(userDetails.getUsername(), request.getCode());
        String msg = ok ? "Code verified successfully" : "Invalid or expired code";
        return ResponseEntity.ok(ApiSuccessResponse.<Void>builder()
                .success(ok)
                .message(msg)
                .build());
    }
}
