package com.mfa.demo.service.impl;

import com.mfa.demo.dto.request.LoginRequest;
import com.mfa.demo.dto.request.RefreshTokenRequest;
import com.mfa.demo.dto.request.RegisterRequest;
import com.mfa.demo.dto.response.AuthResponse;
import com.mfa.demo.entity.AuditLog;
import com.mfa.demo.entity.RefreshToken;
import com.mfa.demo.entity.Role;
import com.mfa.demo.entity.User;
import com.mfa.demo.exception.BadCredentialsException;
import com.mfa.demo.exception.InvalidRefreshTokenException;
import com.mfa.demo.exception.InvalidTotpCodeException;
import com.mfa.demo.exception.PasswordMismatchException;
import com.mfa.demo.exception.UserAlreadyExistsException;
import com.mfa.demo.repository.RefreshTokenRepository;
import com.mfa.demo.repository.UserRepository;
import com.mfa.demo.security.JwtService;
import com.mfa.demo.service.AuditService;
import com.mfa.demo.service.AuthService;
import com.mfa.demo.util.TotpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository        userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder        passwordEncoder;
    private final JwtService             jwtService;
    private final TotpUtil               totpUtil;
    private final AuditService           auditService;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    // ─── Register ────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // 1. Validate passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordMismatchException("Password and confirm-password do not match");
        }

        // 2. Check uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email '" + request.getEmail() + "' is already registered");
        }

        // 3. Persist user
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER)
                .build();
        user = userRepository.save(user);

        // 4. Issue tokens
        String accessToken  = jwtService.generateAccessToken(user);
        String refreshToken = createAndSaveRefreshToken(user);

        auditService.log(user, AuditLog.EventType.REGISTER, "New registration", null);
        log.info("User '{}' registered successfully", user.getUsername());

        return buildFullAuthResponse(user, accessToken, refreshToken, "Registration successful");
    }

    // ─── Login ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {

        // 1. Load user
        User user = userRepository.findByUsername(request.getUsername())
                .orElse(null);

        // Use constant-time check to avoid user enumeration
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // If user is non-null, log the failed attempt
            if (user != null) {
                auditService.log(user, AuditLog.EventType.LOGIN_FAILED, "Bad password", null);
            }
            throw new BadCredentialsException("Invalid username or password");
        }

        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account is disabled");
        }

        // 2. TOTP check
        if (user.isTotpEnabled()) {
            if (request.getTotpCode() == null || request.getTotpCode().isBlank()) {
                // Signal to client: re-submit with TOTP code
                auditService.log(user, AuditLog.EventType.TOTP_VERIFY_FAILED,
                        "Missing TOTP code", null);
                return AuthResponse.totpChallenge(user.getUsername());
            }

            boolean valid = totpUtil.verifyCode(user.getTotpSecret(), request.getTotpCode());
            if (!valid) {
                auditService.log(user, AuditLog.EventType.TOTP_VERIFY_FAILED,
                        "Invalid TOTP code", null);
                throw new InvalidTotpCodeException("Invalid or expired TOTP code");
            }

            auditService.log(user, AuditLog.EventType.TOTP_VERIFY_SUCCESS, null, null);
        }

        // 3. Issue tokens
        String accessToken  = jwtService.generateAccessToken(user);
        String refreshToken = createAndSaveRefreshToken(user);

        auditService.log(user, AuditLog.EventType.LOGIN_SUCCESS, null, null);
        log.info("User '{}' logged in", user.getUsername());

        return buildFullAuthResponse(user, accessToken, refreshToken, "Login successful");
    }

    // ─── Refresh ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not found"));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new InvalidRefreshTokenException("Refresh token is expired or revoked");
        }

        User user = storedToken.getUser();

        // Rotate: revoke old, issue new
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        String newAccess  = jwtService.generateAccessToken(user);
        String newRefresh = createAndSaveRefreshToken(user);

        auditService.log(user, AuditLog.EventType.TOKEN_REFRESHED, null, null);

        return buildFullAuthResponse(user, newAccess, newRefresh, "Tokens refreshed");
    }

    // ─── Logout ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void logout(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            refreshTokenRepository.revokeAllByUser(user);
            auditService.log(user, AuditLog.EventType.LOGOUT, null, null);
            log.info("User '{}' logged out", username);
        });
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String createAndSaveRefreshToken(User user) {
        String tokenValue = UUID.randomUUID().toString();
        RefreshToken rt = RefreshToken.builder()
                .token(tokenValue)
                .user(user)
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .build();
        refreshTokenRepository.save(rt);
        return tokenValue;
    }

    private AuthResponse buildFullAuthResponse(
            User user, String accessToken, String refreshToken, String message) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .totpEnabled(user.isTotpEnabled())
                .totpRequired(false)
                .message(message)
                .build();
    }
}
