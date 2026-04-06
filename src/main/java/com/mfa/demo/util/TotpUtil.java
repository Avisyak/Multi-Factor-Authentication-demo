package com.mfa.demo.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.mfa.demo.config.TotpProperties;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Base64;

/**
 * Wraps Google Authenticator operations and QR code generation.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TotpUtil {

    private final TotpProperties     totpProperties;
    private GoogleAuthenticator googleAuth;

    @PostConstruct
    private void init() {
        GoogleAuthenticatorConfig config =
                new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder()
                        .setWindowSize(totpProperties.getWindowSize())
                        .build();
        this.googleAuth = new GoogleAuthenticator(config);
    }
    /**
     * Create a new TOTP credential (secret + scratch codes).
     * @return the generated key — caller must persist {@code key.getKey()}.
     */
    public GoogleAuthenticatorKey generateNewSecret() {
        return googleAuth.createCredentials();
    }

    /**
     * Build the {@code otpauth://} URI consumed by Google Authenticator / Authy.
     */
    public String buildOtpauthUri(String username, String secret) {
        return GoogleAuthenticatorQRGenerator.getOtpAuthURL(
                totpProperties.getIssuer(), username,
                // Re-wrap the key so the library can format the URI
                new com.warrenstrange.googleauth.GoogleAuthenticatorKey
                        .Builder(secret).build());
    }

    /**
     * Encode the {@code otpauth://} URI as a base64 PNG data-URI
     * suitable for an HTML {@code <img src="...">}.
     */
    public String buildQrCodeDataUri(String otpauthUri) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(
                    otpauthUri,
                    BarcodeFormat.QR_CODE,
                    totpProperties.getQrWidth(),
                    totpProperties.getQrHeight()
            );
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            String b64 = Base64.getEncoder().encodeToString(out.toByteArray());
            return "data:image/png;base64," + b64;
        } catch (Exception e) {
            log.error("Failed to generate QR code: {}", e.getMessage(), e);
            throw new RuntimeException("QR code generation failed", e);
        }
    }

    /**
     * Verify a 6-digit TOTP code against the stored secret.
     * The configured window allows a small clock-skew tolerance.
     */
    public boolean verifyCode(String secret, int code) {
        return googleAuth.authorize(secret, code);
    }

    /** Convenience overload accepting a String code. */
    public boolean verifyCode(String secret, String code) {
        try {
            return verifyCode(secret, Integer.parseInt(code));
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
