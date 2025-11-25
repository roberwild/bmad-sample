package com.dental.booking.auth.service;

import com.dental.booking.auth.dto.*;
import com.dental.booking.auth.entity.RefreshToken;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.repository.RefreshTokenRepository;
import com.dental.booking.auth.repository.UserRepository;
import com.dental.booking.auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Authentication Service - Core business logic
 * Provides: Registration, Login, Token Refresh, Validation
 * 
 * Story 2.1: Patient Registration with Email Verification
 * Story 2.2: Patient Login with Session Management
 * Story 1.3: OAuth 2.0 Authentication Service
 * 
 * NFR-S1: Password hashing with BCrypt (cost 12)
 * NFR-S3: Rate limiting (5 failed attempts → 15min lockout)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final VerificationService verificationService;
    private final jakarta.persistence.EntityManager entityManager;

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_MS = 15 * 60 * 1000; // 15 minutes

    /**
     * Register new patient user
     * Story 2.1: Patient Registration with Email Verification
     */
    @Transactional
    public AuthResponse register(RegisterRequest request, String ipAddress) {
        log.info("Registering new user: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Create user entity
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword())) // BCrypt with cost 12
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .role(User.UserRole.PATIENT)
                .status(User.UserStatus.UNVERIFIED) // Requires email verification
                .gdprConsentAt(LocalDateTime.now())
                .gdprConsentIp(ipAddress)
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: {} with ID: {}", user.getEmail(), user.getId());

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        // Save refresh token
        saveRefreshToken(user.getId(), refreshToken);

        // Story 2.1: Generate and send email verification code
        verificationService.generateAndSendVerificationCode(user.getId());
        log.info("✉️ Verification code sent to: {}", user.getEmail());

        return AuthResponse.fromUser(user, accessToken, refreshToken, jwtUtil.getJwtExpiration());
    }

    /**
     * Login user with email and password
     * Story 2.2: Patient Login with Session Management
     * NFR-S1: Rate limiting (5 attempts → 15min lockout)
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email o contraseña incorrectos"));

        // Check if account is locked (FR6)
        if (user.isAccountLocked()) {
            log.warn("Account locked for user: {}", user.getEmail());
            throw new RuntimeException("Cuenta bloqueada por 15 minutos debido a múltiples intentos fallidos");
        }

        // Validate password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            handleFailedLogin(user);
            throw new RuntimeException("Email o contraseña incorrectos");
        }

        // Check if account is active
        if (!user.isActive()) {
            throw new RuntimeException("Cuenta inactiva. Verifica tu email para activarla.");
        }

        // Successful login
        user.setLastLogin(LocalDateTime.now());
        user.setFailedLoginAttempts(0);
        user = userRepository.save(user);

        log.info("User logged in successfully: {}", user.getEmail());

        // Generate tokens
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);

        // Save refresh token (only if "remember me")
        if (request.isRememberMe()) {
            saveRefreshToken(user.getId(), refreshToken);
        }

        return AuthResponse.fromUser(user, accessToken, refreshToken, jwtUtil.getJwtExpiration());
    }

    /**
     * Refresh access token using refresh token
     * Story 1.3: OAuth 2.0 Authentication Service
     */
    @Transactional
    public synchronized AuthResponse refreshAccessToken(String refreshTokenString) {
        log.info("Refreshing access token");

        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenString)
                .orElseThrow(() -> new RuntimeException("Refresh token inválido"));

        if (!refreshToken.isValid()) {
            throw new RuntimeException("Refresh token expirado o revocado");
        }

        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Generate new access token
        String newAccessToken = jwtUtil.generateAccessToken(user);

        // Delete all existing refresh tokens for this user to avoid duplicates
        refreshTokenRepository.deleteByUserId(user.getId());
        
        // Force flush to ensure delete is committed before insert
        entityManager.flush();
        entityManager.clear();

        // Generate new refresh token
        String newRefreshToken = jwtUtil.generateRefreshToken(user);
        saveRefreshToken(user.getId(), newRefreshToken);

        log.info("✅ Token refresh successful for user: {}", user.getEmail());
        return AuthResponse.fromUser(user, newAccessToken, newRefreshToken, jwtUtil.getJwtExpiration());
    }

    /**
     * Validate JWT token
     * Story 1.3: OAuth 2.0 Authentication Service
     */
    public User validateToken(String token) {
        UUID userId = jwtUtil.extractUserId(token);
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    /**
     * Handle failed login attempt (FR6: Rate limiting)
     */
    private void handleFailedLogin(User user) {
        user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);

        if (user.getFailedLoginAttempts() >= MAX_LOGIN_ATTEMPTS) {
            user.setLockoutUntil(LocalDateTime.now().plusMinutes(15));
            log.warn("Account locked for user: {} after {} failed attempts", 
                    user.getEmail(), user.getFailedLoginAttempts());
        }

        userRepository.save(user);
    }

    /**
     * Save refresh token to database
     */
    private void saveRefreshToken(UUID userId, String token) {
        RefreshToken refreshToken = RefreshToken.builder()
                .userId(userId)
                .token(token)
                .expiresAt(LocalDateTime.now().plusSeconds(jwtUtil.getRefreshExpiration() / 1000))
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    /**
     * Logout user (revoke refresh token)
     */
    @Transactional
    public void logout(UUID userId) {
        refreshTokenRepository.deleteByUserId(userId);
        log.info("User logged out: {}", userId);
    }

    /**
     * Verify email with 6-digit code
     * Story 2.1: Patient Registration with Email Verification
     */
    @Transactional
    public void verifyEmailCode(UUID userId, String code) {
        verificationService.verifyCode(userId, code);
    }

    /**
     * Resend verification code (with 60s cooldown)
     * Story 2.1: Patient Registration with Email Verification
     */
    @Transactional
    public void resendVerificationCode(UUID userId) {
        // Check cooldown
        if (!verificationService.canResendCode(userId)) {
            long secondsRemaining = verificationService.getResendCooldownSeconds(userId);
            throw new RuntimeException(
                "Debes esperar " + secondsRemaining + " segundos antes de solicitar un nuevo código"
            );
        }

        // Generate and send new code
        verificationService.generateAndSendVerificationCode(userId);
        log.info("Verification code resent for user: {}", userId);
    }

    /**
     * Verify email with code (public endpoint - no token required)
     * Story 2.1: Patient Registration with Email Verification
     */
    @Transactional
    public void verifyEmail(VerifyCodeRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        verificationService.verifyCode(user.getId(), request.getCode());

        user.setStatus(User.UserStatus.ACTIVE);
        userRepository.save(user);
        log.info("User {} email verified and status set to ACTIVE", user.getEmail());
    }

    /**
     * Resend verification code by email (public endpoint)
     * Story 2.1: Patient Registration with Email Verification
     */
    @Transactional
    public void resendVerificationCode(ResendCodeRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (user.getStatus() == User.UserStatus.ACTIVE) {
            throw new RuntimeException("El email ya ha sido verificado");
        }

        // Generate and send new code
        verificationService.generateAndSendVerificationCode(user.getId());
        log.info("Verification code re-sent for user {}", user.getEmail());
    }
}




