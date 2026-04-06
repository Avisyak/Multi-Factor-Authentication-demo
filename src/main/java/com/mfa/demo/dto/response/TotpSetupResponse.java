package com.mfa.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * Returned when the user calls POST /2fa/setup.
 * The client should display {@code qrCodeDataUri} as an &lt;img&gt; tag
 * so the user can scan it with Google Authenticator.
 * They then confirm by calling POST /2fa/enable with the first code.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TotpSetupResponse {

    /** The otpauth:// URI encoded as a base64 PNG data URI. */
    private String qrCodeDataUri;

    /** Plain-text secret (for manual entry into the authenticator app). */
    private String manualEntrySecret;

    /** The otpauth:// URI itself, in case the client wants to build its own QR. */
    private String otpauthUri;

    private String message;
}
