package com.dental.booking.auth.controller;

import com.dental.booking.auth.dto.UpdateProfileRequest;
import com.dental.booking.auth.dto.UserProfileResponse;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.repository.RefreshTokenRepository;
import com.dental.booking.auth.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * User Controller - Profile management
 * Story 2.4: Patient Dashboard
 * 
 * Endpoints:
 * - GET /api/v1/users/me - Get user profile
 * - PUT /api/v1/users/me - Update profile
 * - DELETE /api/v1/users/me - Delete account
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * GET /api/v1/users/me
     * Get current user profile
     * Story 2.4: Patient Dashboard
     */
    @GetMapping("/me")
    public ResponseEntity<?> getProfile(@RequestHeader("X-User-Id") String userId) {
        try {
            User user = userRepository.findById(java.util.UUID.fromString(userId))
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            UserProfileResponse profile = UserProfileResponse.fromUser(user);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            log.error("Error getting profile: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al obtener perfil"
            ));
        }
    }

    /**
     * PUT /api/v1/users/me
     * Update current user profile
     * Story 2.4: Patient Dashboard
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        try {
            User user = userRepository.findById(java.util.UUID.fromString(userId))
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Update fields if provided
            if (request.getFullName() != null && !request.getFullName().isEmpty()) {
                user.setFullName(request.getFullName());
            }
            if (request.getPhone() != null && !request.getPhone().isEmpty()) {
                user.setPhone(request.getPhone());
            }

            user = userRepository.save(user);
            log.info("Profile updated for user: {}", user.getEmail());

            UserProfileResponse profile = UserProfileResponse.fromUser(user);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            log.error("Error updating profile: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al actualizar perfil"
            ));
        }
    }

    /**
     * DELETE /api/v1/users/me
     * Delete current user account
     * Story 2.4: Patient Dashboard
     */
    @DeleteMapping("/me")
    public ResponseEntity<?> deleteAccount(@RequestHeader("X-User-Id") String userId) {
        try {
            User user = userRepository.findById(java.util.UUID.fromString(userId))
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Soft delete: Change status to DELETED
            user.setStatus(User.UserStatus.DELETED);
            userRepository.save(user);

            // Invalidate all sessions
            refreshTokenRepository.deleteByUserId(user.getId());

            log.info("Account deleted for user: {}", user.getEmail());

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cuenta eliminada correctamente"
            ));
        } catch (Exception e) {
            log.error("Error deleting account: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "message", "Error al eliminar cuenta"
            ));
        }
    }
}

