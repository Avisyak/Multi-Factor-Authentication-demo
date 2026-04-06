package com.mfa.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * Returned by /register and /login.
 * {@code totpRequired} is true when credentials are valid but a TOTP
 * code was not supplied—the client must re-submit with the code.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;

    private Long   userId;
    private String username;
    private String email;
    private String role;

    private boolean totpEnabled;

    /**
     * When true, the client received no tokens—it must re-POST /login
     * including the {@code totpCode} field.
     */
    private boolean totpRequired;

    private String message;

    // Convenience factory for the "TOTP required" case
    public static AuthResponse totpChallenge(String username) {
        return AuthResponse.builder()
                .totpRequired(true)
                .totpEnabled(true)
                .username(username)
                .message("2FA code required. Please re-submit your login with the TOTP code.")
                .build();
    }
}
