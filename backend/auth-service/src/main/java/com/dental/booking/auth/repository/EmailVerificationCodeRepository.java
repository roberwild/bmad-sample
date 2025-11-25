package com.dental.booking.auth.repository;

import com.dental.booking.auth.entity.EmailVerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Email Verification Codes
 * Story 2.1: Patient Registration with Email Verification
 */
@Repository
public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, UUID> {

    /**
     * Find the most recent unverified code for a user
     */
    Optional<EmailVerificationCode> findFirstByUserIdAndVerifiedAtIsNullOrderByCreatedAtDesc(UUID userId);

    /**
     * Find code by user ID and code value
     */
    Optional<EmailVerificationCode> findByUserIdAndCode(UUID userId, String code);

    /**
     * Delete all codes for a user (cleanup after verification)
     */
    void deleteByUserId(UUID userId);

    /**
     * Count unverified codes for a user in the last hour (rate limiting)
     */
    @Query(value = "SELECT COUNT(*) FROM dental_booking_users.email_verification_codes " +
           "WHERE user_id = :userId " +
           "AND verified_at IS NULL " +
           "AND created_at > NOW() - INTERVAL '1 hour'",
           nativeQuery = true)
    long countRecentUnverifiedByUserId(@Param("userId") UUID userId);
}

