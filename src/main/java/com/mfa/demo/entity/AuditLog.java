package com.mfa.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Immutable audit trail for security-relevant events.
 */
@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_user",  columnList = "user_id"),
    @Index(name = "idx_audit_event", columnList = "event_type")
})
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    public enum EventType {
        REGISTER,
        LOGIN_SUCCESS,
        LOGIN_FAILED,
        TOTP_SETUP_INITIATED,
        TOTP_ENABLED,
        TOTP_DISABLED,
        TOTP_VERIFY_SUCCESS,
        TOTP_VERIFY_FAILED,
        TOKEN_REFRESHED,
        LOGOUT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private EventType eventType;

    @Column(length = 255)
    private String detail;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() { createdAt = Instant.now(); }
}
