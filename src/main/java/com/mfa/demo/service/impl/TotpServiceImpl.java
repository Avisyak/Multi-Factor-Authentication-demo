package com.mfa.demo.service.impl;

import com.mfa.demo.dto.response.TotpSetupResponse;
import com.mfa.demo.entity.AuditLog;
import com.mfa.demo.entity.User;
import com.mfa.demo.exception.InvalidTotpCodeException;
import com.mfa.demo.exception.TotpNotEnabledException;
import com.mfa.demo.exception.UserNotFoundException;
import com.mfa.demo.repository.UserRepository;
import com.mfa.demo.service.AuditService;
import com.mfa.demo.service.TotpService;
import com.mfa.demo.util.TotpUtil;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TotpServiceImpl implements TotpService {

    private final UserRepository userRepository;
    private final TotpUtil       totpUtil;
    private final AuditService   auditService;

    // ─── Step 1: Generate secret & QR code ──────────────────────────────────

    @Override
    @Transactional
    public TotpSetupResponse initiateSetup(String username) {
        User user = loadUser(username);

        // Generate a fresh secret (overwrites any previous unconfirmed secret)
        GoogleAuthenticatorKey key = totpUtil.generateNewSecret();
        String secret = key.getKey();

        // Persist the secret; 2FA is NOT yet enabled until the user confirms
        userRepository.updateTotpSecret(user.getId(), secret);

        String otpauthUri  = totpUtil.buildOtpauthUri(username, secret);
        String qrDataUri   = totpUtil.buildQrCodeDataUri(otpauthUri);

        auditService.log(user, AuditLog.EventType.TOTP_SETUP_INITIATED,
                "Secret generated, awaiting confirmation", null);

        log.info("TOTP setup initiated for '{}'", username);

        return TotpSetupResponse.builder()
                .qrCodeDataUri(qrDataUri)
                .manualEntrySecret(secret)
                .otpauthUri(otpauthUri)
                .message("Scan the QR code (or enter the secret manually) in Google Authenticator, " +
                         "then call POST /api/v1/2fa/enable with your first 6-digit code.")
                .build();
    }

    // ─── Step 2: Confirm & enable ────────────────────────────────────────────

    @Override
    @Transactional
    public void enableTotp(String username, String code) {
        User user = loadUser(username);

        if (user.getTotpSecret() == null) {
            throw new TotpNotEnabledException(
                    "No TOTP secret found. Please call POST /api/v1/2fa/setup first.");
        }

        boolean valid = totpUtil.verifyCode(user.getTotpSecret(), code);
        if (!valid) {
            auditService.log(user, AuditLog.EventType.TOTP_VERIFY_FAILED,
                    "Failed enable confirmation", null);
            throw new InvalidTotpCodeException("Invalid TOTP code. Please try again.");
        }

        userRepository.updateTotpEnabled(user.getId(), true);
        auditService.log(user, AuditLog.EventType.TOTP_ENABLED, null, null);
        log.info("TOTP enabled for '{}'", username);
    }

    // ─── Disable ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void disableTotp(String username) {
        User user = loadUser(username);

        if (!user.isTotpEnabled()) {
            throw new TotpNotEnabledException("2FA is not currently enabled for this account.");
        }

        userRepository.updateTotpEnabled(user.getId(), false);
        userRepository.updateTotpSecret(user.getId(), null);

        auditService.log(user, AuditLog.EventType.TOTP_DISABLED, null, null);
        log.info("TOTP disabled for '{}'", username);
    }

    // ─── Verify (standalone) ─────────────────────────────────────────────────

    @Override
    public boolean verify(String username, String code) {
        User user = loadUser(username);

        if (!user.isTotpEnabled() || user.getTotpSecret() == null) {
            throw new TotpNotEnabledException("2FA is not enabled for this account.");
        }

        boolean result = totpUtil.verifyCode(user.getTotpSecret(), code);
        auditService.log(user,
                result ? AuditLog.EventType.TOTP_VERIFY_SUCCESS : AuditLog.EventType.TOTP_VERIFY_FAILED,
                null, null);
        return result;
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private User loadUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + username));
    }
}
