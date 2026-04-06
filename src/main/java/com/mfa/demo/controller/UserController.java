package com.mfa.demo.controller;

import com.mfa.demo.dto.response.ApiSuccessResponse;
import com.mfa.demo.dto.response.UserProfileResponse;
import com.mfa.demo.entity.AuditLog;
import com.mfa.demo.service.AuditService;
import com.mfa.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * User-facing profile and audit endpoints.
 * All require authentication.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService  userService;
    private final AuditService auditService;

    // ─── GET /api/v1/users/me ────────────────────────────────────────────────

    /**
     * Return the currently authenticated user's profile.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiSuccessResponse<UserProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserProfileResponse profile = userService.getProfile(userDetails.getUsername());
        return ResponseEntity.ok(ApiSuccessResponse.<UserProfileResponse>builder()
                .message("Profile retrieved")
                .data(profile)
                .build());
    }

    // ─── GET /api/v1/users/me/audit ──────────────────────────────────────────

    /**
     * Return the security audit log for the currently authenticated user.
     */
    @GetMapping("/me/audit")
    public ResponseEntity<ApiSuccessResponse<List<AuditLog>>> getMyAuditLog(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<AuditLog> logs = auditService.getLogsForUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiSuccessResponse.<List<AuditLog>>builder()
                .message("Audit log retrieved")
                .data(logs)
                .build());
    }

    // ─── GET /api/v1/users/{username} (ADMIN only) ───────────────────────────

    /**
     * Admin: retrieve any user's profile by username.
     */
    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiSuccessResponse<UserProfileResponse>> getProfile(
            @PathVariable String username) {

        UserProfileResponse profile = userService.getProfile(username);
        return ResponseEntity.ok(ApiSuccessResponse.<UserProfileResponse>builder()
                .message("Profile retrieved")
                .data(profile)
                .build());
    }
}
