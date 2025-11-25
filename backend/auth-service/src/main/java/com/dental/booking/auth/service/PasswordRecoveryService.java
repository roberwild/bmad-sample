package com.dental.booking.auth.service;

import com.dental.booking.auth.entity.PasswordResetToken;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.repository.PasswordResetTokenRepository;
import com.dental.booking.auth.repository.RefreshTokenRepository;
import com.dental.booking.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Password Recovery Service
 * Story 2.3: Password Recovery Flow
 * 
 * - Generates UUID reset tokens (1h expiry)
 * - Sends recovery emails
 * - Validates tokens
 * - Resets passwords
 * - Rate limits requests (max 3 per hour)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordRecoveryService {

    private final PasswordResetTokenRepository resetTokenRepository;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final int TOKEN_EXPIRY_HOURS = 1;
    private static final int MAX_TOKENS_PER_HOUR = 3;

    /**
     * Request password reset - Generate token and send email
     * Story 2.3: FR7
     */
    @Transactional
    public void requestPasswordReset(String email) {
        log.info("Password reset requested for email: {}", email);

        // Find user by email
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            // Security: Don't reveal if email exists
            log.warn("Password reset requested for non-existent email: {}", email);
            return; // Success response regardless
        }

        User user = userOpt.get();

        // Check rate limit (max 3 tokens per hour)
        long recentTokenCount = resetTokenRepository.countRecentUnusedByUserId(user.getId());
        if (recentTokenCount >= MAX_TOKENS_PER_HOUR) {
            log.warn("Rate limit exceeded for password reset: {} (user: {})", email, user.getId());
            throw new RuntimeException("Demasiadas solicitudes de recuperación. Intenta más tarde.");
        }

        // Generate UUID token
        String token = UUID.randomUUID().toString();

        // Create reset token entity
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .userId(user.getId())
                .token(token)
                .expiresAt(LocalDateTime.now().plusHours(TOKEN_EXPIRY_HOURS))
                .build();

        resetTokenRepository.save(resetToken);
        log.info("✅ Password reset token created for user: {} (expires in {}h)", user.getId(), TOKEN_EXPIRY_HOURS);

        // Send recovery email asynchronously
        emailService.sendPasswordResetEmail(user.getEmail(), user.getFullName(), token);
    }

    /**
     * Validate reset token
     * Story 2.3: FR7
     */
    @Transactional(readOnly = true)
    public boolean validateResetToken(String token) {
        log.info("Validating reset token: {}", token.substring(0, 8) + "...");

        Optional<PasswordResetToken> tokenOpt = resetTokenRepository.findByToken(token);

        if (tokenOpt.isEmpty()) {
            log.warn("Invalid reset token (not found): {}", token.substring(0, 8) + "...");
            return false;
        }

        PasswordResetToken resetToken = tokenOpt.get();

        if (!resetToken.isValid()) {
            log.warn("Invalid reset token (expired or used): {}", token.substring(0, 8) + "...");
            return false;
        }

        log.info("✅ Reset token is valid");
        return true;
    }

    /**
     * Reset password with token
     * Story 2.3: FR8
     */
    @Transactional
    public void resetPassword(String token, String newPassword) {
        log.info("Resetting password with token: {}", token.substring(0, 8) + "...");

        // Find token
        PasswordResetToken resetToken = resetTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido o expirado"));

        // Validate token
        if (!resetToken.isValid()) {
            log.warn("Invalid reset token for password reset: {}", token.substring(0, 8) + "...");
            throw new RuntimeException("Token inválido o expirado");
        }

        // Find user
        User user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        
        // Reset failed login attempts (if any)
        user.setFailedLoginAttempts(0);
        user.setLockoutUntil(null);
        
        userRepository.save(user);
        log.info("✅ Password updated for user: {}", user.getEmail());

        // Mark token as used
        resetToken.markAsUsed();
        resetTokenRepository.save(resetToken);

        // Invalidate all active sessions (logout everywhere)
        refreshTokenRepository.deleteByUserId(user.getId());
        log.info("✅ All active sessions invalidated for user: {}", user.getEmail());

        // Cleanup old tokens for this user
        resetTokenRepository.deleteByUserId(user.getId());
        log.info("✅ Old reset tokens cleaned up for user: {}", user.getEmail());
    }

    /**
     * Get user email from token (for display purposes)
     */
    @Transactional(readOnly = true)
    public String getUserEmailFromToken(String token) {
        return resetTokenRepository.findByToken(token)
                .map(PasswordResetToken::getUserId)
                .flatMap(userRepository::findById)
                .map(User::getEmail)
                .orElse(null);
    }
}

