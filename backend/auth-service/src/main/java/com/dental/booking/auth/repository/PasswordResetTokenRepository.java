package com.dental.booking.auth.repository;

import com.dental.booking.auth.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Password Reset Tokens
 * Story 2.3: Password Recovery Flow
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    /**
     * Find token by token string
     */
    Optional<PasswordResetToken> findByToken(String token);

    /**
     * Find latest unused token for a user
     */
    @Query("SELECT t FROM PasswordResetToken t WHERE t.userId = :userId " +
           "AND t.used = false " +
           "ORDER BY t.createdAt DESC")
    Optional<PasswordResetToken> findLatestByUserId(@Param("userId") UUID userId);

    /**
     * Delete all tokens for a user (cleanup after successful reset)
     */
    void deleteByUserId(UUID userId);

    /**
     * Count recent unused tokens for a user (rate limiting - max 3 per hour)
     */
    @Query(value = "SELECT COUNT(*) FROM dental_booking_users.password_reset_tokens " +
           "WHERE user_id = :userId " +
           "AND used = false " +
           "AND created_at > NOW() - INTERVAL '1 hour'",
           nativeQuery = true)
    long countRecentUnusedByUserId(@Param("userId") UUID userId);
}

