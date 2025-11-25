package com.dental.booking.auth.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Email Verification Code entity
 * Story 2.1: Patient Registration with Email Verification
 * 
 * 6-digit codes expire in 15 minutes
 * Max 3 verification attempts per code
 */
@Entity
@Table(name = "email_verification_codes", schema = "dental_booking_users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 6)
    private String code;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(nullable = false)
    @Builder.Default
    private Integer attempts = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Check if code is expired
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Check if code is verified
     */
    public boolean isVerified() {
        return verifiedAt != null;
    }

    /**
     * Check if max attempts reached (3 attempts max)
     */
    public boolean isMaxAttemptsReached() {
        return attempts >= 3;
    }

    /**
     * Check if code is valid (not expired, not verified, not max attempts)
     */
    public boolean isValid() {
        return !isExpired() && !isVerified() && !isMaxAttemptsReached();
    }

    /**
     * Increment attempt counter
     */
    public void incrementAttempts() {
        this.attempts++;
    }

    /**
     * Mark as verified
     */
    public void markAsVerified() {
        this.verifiedAt = LocalDateTime.now();
    }
}

