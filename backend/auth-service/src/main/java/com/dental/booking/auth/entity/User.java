package com.dental.booking.auth.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * User entity - Maps to dental_booking_users.users table
 * Supports: PATIENT, STAFF, ADMIN roles
 * Story 2.1 (Registration), Story 2.2 (Login), Story 6.1 (Admin auth)
 */
@Entity
@Table(name = "users", schema = "dental_booking_users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.UNVERIFIED;

    @Column(name = "gdpr_consent_at")
    private LocalDateTime gdprConsentAt;

    @Column(name = "gdpr_consent_ip", length = 45)
    private String gdprConsentIp;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @Transient
    private int failedLoginAttempts = 0;

    @Transient
    private LocalDateTime lockoutUntil;

    public enum UserRole {
        PATIENT, STAFF, ADMIN
    }

    public enum UserStatus {
        ACTIVE, UNVERIFIED, DELETED
    }

    public boolean isAccountLocked() {
        return lockoutUntil != null && lockoutUntil.isAfter(LocalDateTime.now());
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE && !isAccountLocked();
    }
}




