package com.dental.booking.auth.service;

import com.dental.booking.auth.entity.EmailVerificationCode;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.repository.EmailVerificationCodeRepository;
import com.dental.booking.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

/**
 * Verification Service - Manages email verification codes
 * Story 2.1: Patient Registration with Email Verification
 * 
 * - Generates 6-digit codes
 * - Validates codes (max 3 attempts)
 * - Expires codes after 15 minutes
 * - Rate limits code generation (max 5 per hour)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationService {

    private final EmailVerificationCodeRepository verificationCodeRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final Random random = new Random();

    private static final int CODE_LENGTH = 6;
    private static final int CODE_EXPIRY_MINUTES = 15;
    private static final int MAX_CODES_PER_HOUR = 5;
    private static final long RESEND_COOLDOWN_SECONDS = 60;

    /**
     * Generate and send verification code
     * Story 2.1: FR3
     */
    @Transactional
    public void generateAndSendVerificationCode(UUID userId) {
        log.info("Generating verification code for user: {}", userId);

        // Check rate limit (max 5 codes per hour)
        long recentCodeCount = verificationCodeRepository.countRecentUnverifiedByUserId(userId);
        if (recentCodeCount >= MAX_CODES_PER_HOUR) {
            throw new RuntimeException("Demasiados códigos solicitados. Intenta más tarde.");
        }

        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Generate 6-digit code
        String code = generateCode();
        
        // Create verification code entity
        EmailVerificationCode verificationCode = EmailVerificationCode.builder()
                .userId(userId)
                .code(code)
                .expiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES))
                .build();

        verificationCodeRepository.save(verificationCode);
        log.info("✅ Verification code saved for user: {} (expires in {}min)", userId, CODE_EXPIRY_MINUTES);

        // Send email asynchronously
        emailService.sendVerificationCode(user.getEmail(), user.getFullName(), code);
    }

    /**
     * Verify code and activate user account
     * Story 2.1: FR3
     */
    @Transactional
    public void verifyCode(UUID userId, String code) {
        log.info("Verifying code for user: {}", userId);

        // Find latest unverified code for user
        EmailVerificationCode verificationCode = verificationCodeRepository
                .findFirstByUserIdAndVerifiedAtIsNullOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> new RuntimeException("Código de verificación no encontrado"));

        // Check if code is expired
        if (verificationCode.isExpired()) {
            log.warn("Verification code expired for user: {}", userId);
            throw new RuntimeException("Código expirado. Solicita uno nuevo.");
        }

        // Check if already verified
        if (verificationCode.isVerified()) {
            log.warn("Code already verified for user: {}", userId);
            throw new RuntimeException("Este código ya fue utilizado");
        }

        // Check max attempts
        if (verificationCode.isMaxAttemptsReached()) {
            log.warn("Max verification attempts reached for user: {}", userId);
            throw new RuntimeException("Máximo de intentos alcanzado. Solicita un nuevo código.");
        }

        // Increment attempts
        verificationCode.incrementAttempts();

        // Validate code
        if (!code.equals(verificationCode.getCode())) {
            verificationCodeRepository.save(verificationCode);
            log.warn("Invalid verification code attempt for user: {}", userId);
            throw new RuntimeException("Código incorrecto. Intentos restantes: " + 
                (3 - verificationCode.getAttempts()));
        }

        // Mark as verified
        verificationCode.markAsVerified();
        verificationCodeRepository.save(verificationCode);

        // Update user status to ACTIVE
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        user.setStatus(User.UserStatus.ACTIVE);
        userRepository.save(user);

        log.info("✅ User verified successfully: {} → Status: ACTIVE", userId);
    }

    /**
     * Check if user can resend code (60s cooldown)
     */
    public boolean canResendCode(UUID userId) {
        return verificationCodeRepository.findFirstByUserIdAndVerifiedAtIsNullOrderByCreatedAtDesc(userId)
                .map(code -> {
                    LocalDateTime cooldownEnd = code.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS);
                    return LocalDateTime.now().isAfter(cooldownEnd);
                })
                .orElse(true); // Can send if no code exists
    }

    /**
     * Get seconds remaining until can resend
     */
    public long getResendCooldownSeconds(UUID userId) {
        return verificationCodeRepository.findFirstByUserIdAndVerifiedAtIsNullOrderByCreatedAtDesc(userId)
                .map(code -> {
                    LocalDateTime cooldownEnd = code.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS);
                    LocalDateTime now = LocalDateTime.now();
                    
                    if (now.isBefore(cooldownEnd)) {
                        return java.time.Duration.between(now, cooldownEnd).getSeconds();
                    }
                    return 0L;
                })
                .orElse(0L);
    }

    /**
     * Generate random 6-digit code
     */
    private String generateCode() {
        int code = 100000 + random.nextInt(900000); // 100000 to 999999
        return String.valueOf(code);
    }

    /**
     * Clean up verified codes (optional, for maintenance)
     */
    @Transactional
    public void cleanupVerifiedCodes(UUID userId) {
        verificationCodeRepository.deleteByUserId(userId);
        log.info("Cleaned up verification codes for user: {}", userId);
    }
}

