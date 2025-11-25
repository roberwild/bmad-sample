package com.dental.booking.auth.controller;

import com.dental.booking.auth.dto.*;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.service.AuthService;
import com.dental.booking.auth.service.VerificationService;
import com.dental.booking.auth.service.PasswordRecoveryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication Controller - REST API endpoints
 * Base path: /api/v1/auth
 * 
 * Endpoints:
 * - POST /login - User login
 * - POST /register - Patient registration
 * - POST /refresh - Refresh access token
 * - GET /validate - Validate JWT token
 * - POST /logout - Logout user
 * - POST /forgot-password - Password recovery
 * 
 * Story 1.3: OAuth 2.0 Authentication Service
 * Story 2.1: Patient Registration with Email Verification
 * Story 2.2: Patient Login with Session Management
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final PasswordRecoveryService passwordRecoveryService;

    /**
     * POST /api/v1/auth/register
     * Register new patient user
     * Story 2.1: Patient Registration with Email Verification
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        try {
            String ipAddress = getClientIp(httpRequest);
            AuthResponse response = authService.register(request, ipAddress);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Registration error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al registrar usuario"
            ));
        }
    }

    /**
     * POST /api/v1/auth/login
     * User login with email and password
     * Story 2.2: Patient Login with Session Management
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Login error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", e.getMessage(),
                "message", "Credenciales inválidas"
            ));
        }
    }

    /**
     * POST /api/v1/auth/refresh
     * Refresh access token using refresh token
     * Story 1.3: OAuth 2.0 Authentication Service
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken == null || refreshToken.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Refresh token es requerido"
                ));
            }

            AuthResponse response = authService.refreshAccessToken(refreshToken);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Token refresh error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "error", e.getMessage(),
                "message", "Refresh token inválido o expirado"
            ));
        }
    }

    /**
     * GET /api/v1/auth/validate
     * Validate JWT token and return user info
     * Story 1.3: OAuth 2.0 Authentication Service
     * Used by: API Gateway to validate requests
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = extractToken(authHeader);
            User user = authService.validateToken(token);
            
            return ResponseEntity.ok(Map.of(
                "valid", true,
                "user", Map.of(
                    "id", user.getId(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "status", user.getStatus()
                )
            ));
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                "valid", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * POST /api/v1/auth/logout
     * Logout user (revoke refresh token)
     * Story 2.2: Patient Login with Session Management (FR10)
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = extractToken(authHeader);
            User user = authService.validateToken(token);
            authService.logout(user.getId());
            
            return ResponseEntity.ok(Map.of(
                "message", "Sesión cerrada exitosamente"
            ));
        } catch (Exception e) {
            log.error("Logout error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    /**
     * POST /api/v1/auth/verify
     * Verify email with 6-digit code
     * Story 2.1: Patient Registration with Email Verification
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyEmail(
            @Valid @RequestBody VerifyCodeRequest request,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            String token = extractToken(authHeader);
            User user = authService.validateToken(token);
            
            authService.verifyEmailCode(user.getId(), request.getCode());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Email verificado exitosamente",
                "status", "ACTIVE"
            ));
        } catch (Exception e) {
            log.error("Email verification error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al verificar email"
            ));
        }
    }

    /**
     * POST /api/v1/auth/verify-email
     * Public endpoint to verify email with email + code (no token required)
     * Story 2.1: Patient Registration with Email Verification
     */
    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmailPublic(@Valid @RequestBody VerifyCodeRequest request) {
        try {
            authService.verifyEmail(request);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Email verificado exitosamente"
            ));
        } catch (Exception e) {
            log.error("Email verification error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    /**
     * POST /api/v1/auth/resend-code
     * Resend verification code (60s cooldown)
     * Story 2.1: Patient Registration with Email Verification
     */
    @PostMapping("/resend-code")
    public ResponseEntity<?> resendVerificationCode(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = extractToken(authHeader);
            User user = authService.validateToken(token);
            
            authService.resendVerificationCode(user.getId());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Código reenviado exitosamente"
            ));
        } catch (Exception e) {
            log.error("Resend code error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al reenviar código"
            ));
        }
    }

    /**
     * POST /api/v1/auth/resend-verification-code
     * Public endpoint to resend verification code with email only
     * Story 2.1: Patient Registration with Email Verification
     */
    @PostMapping("/resend-verification-code")
    public ResponseEntity<?> resendVerificationCodePublic(@Valid @RequestBody ResendCodeRequest request) {
        try {
            authService.resendVerificationCode(request);
            return ResponseEntity.ok(Map.of(
                "message", "Código de verificación reenviado"
            ));
        } catch (Exception e) {
            log.error("Resend verification code error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));
        }
    }

    /**
     * POST /api/v1/auth/forgot-password
     * Request password reset
     * Story 2.3: Password Recovery Flow
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        try {
            passwordRecoveryService.requestPasswordReset(request.getEmail());
            
            // Always return success message (security: don't reveal if email exists)
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Si el email existe, recibirás un enlace de recuperación en 5 minutos"
            ));
        } catch (Exception e) {
            log.error("Forgot password error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al procesar solicitud"
            ));
        }
    }

    /**
     * GET /api/v1/auth/reset-password/validate
     * Validate reset token
     * Story 2.3: Password Recovery Flow
     */
    @GetMapping("/reset-password/validate")
    public ResponseEntity<?> validateResetToken(@RequestParam String token) {
        try {
            boolean valid = passwordRecoveryService.validateResetToken(token);
            
            if (valid) {
                String email = passwordRecoveryService.getUserEmailFromToken(token);
                return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "email", email != null ? email : ""
                ));
            } else {
                return ResponseEntity.ok(Map.of(
                    "valid", false,
                    "message", "Token inválido o expirado"
                ));
            }
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "valid", false,
                "error", e.getMessage()
            ));
        }
    }

    /**
     * POST /api/v1/auth/reset-password
     * Reset password with token
     * Story 2.3: Password Recovery Flow
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            // Validate passwords match
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Las contraseñas no coinciden",
                    "message", "Las contraseñas deben ser iguales"
                ));
            }

            passwordRecoveryService.resetPassword(request.getToken(), request.getNewPassword());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Contraseña actualizada correctamente. Puedes iniciar sesión con tu nueva contraseña"
            ));
        } catch (Exception e) {
            log.error("Password reset error: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al restablecer contraseña"
            ));
        }
    }

    // Helper methods

    private String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Authorization header inválido");
        }
        return authHeader.substring(7);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}




