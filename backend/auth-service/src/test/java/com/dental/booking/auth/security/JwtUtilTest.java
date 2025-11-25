package com.dental.booking.auth.security;

import com.dental.booking.auth.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests for JwtUtil
 * Tests JWT generation, validation, and claim extraction
 * Story 1.3: OAuth 2.0 Authentication Service
 */
@DisplayName("JwtUtil Unit Tests")
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        
        // Set test values using reflection
        ReflectionTestUtils.setField(jwtUtil, "secret", 
            "test-secret-key-must-be-at-least-256-bits-long-for-hs256-algorithm-testing");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", 86400000L); // 24 hours
        ReflectionTestUtils.setField(jwtUtil, "refreshExpiration", 2592000000L); // 30 days

        // Setup test user
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@example.com")
                .fullName("Test User")
                .role(User.UserRole.PATIENT)
                .status(User.UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ==================== ACCESS TOKEN TESTS ====================

    @Test
    @DisplayName("GenerateAccessToken - Success: Should create valid JWT")
    void testGenerateAccessToken_Success() {
        // When
        String token = jwtUtil.generateAccessToken(testUser);

        // Then
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(token.split("\\.").length == 3); // JWT has 3 parts: header.payload.signature
    }

    @Test
    @DisplayName("GenerateAccessToken - Contains Required Claims")
    void testGenerateAccessToken_ContainsRequiredClaims() {
        // When
        String token = jwtUtil.generateAccessToken(testUser);
        Claims claims = jwtUtil.validateToken(token);

        // Then
        assertNotNull(claims);
        assertEquals(testUser.getEmail(), claims.getSubject());
        assertEquals(testUser.getId().toString(), claims.get("user_id"));
        assertEquals(testUser.getEmail(), claims.get("email"));
        assertEquals(testUser.getRole().name(), claims.get("role"));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    // ==================== REFRESH TOKEN TESTS ====================

    @Test
    @DisplayName("GenerateRefreshToken - Success: Should create valid token")
    void testGenerateRefreshToken_Success() {
        // When
        String token = jwtUtil.generateRefreshToken(testUser);

        // Then
        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(token.split("\\.").length == 3);
    }

    // ==================== TOKEN VALIDATION TESTS ====================

    @Test
    @DisplayName("ValidateToken - Success: Should validate and return claims")
    void testValidateToken_Success() {
        // Given
        String token = jwtUtil.generateAccessToken(testUser);

        // When
        Claims claims = jwtUtil.validateToken(token);

        // Then
        assertNotNull(claims);
        assertEquals(testUser.getEmail(), claims.getSubject());
    }

    @Test
    @DisplayName("ValidateToken - Failure: Invalid token format")
    void testValidateToken_InvalidFormat() {
        // When & Then
        assertThrows(RuntimeException.class, () -> jwtUtil.validateToken("invalid.token"));
    }

    @Test
    @DisplayName("ValidateToken - Failure: Malformed token")
    void testValidateToken_Malformed() {
        // When & Then
        assertThrows(RuntimeException.class, () -> jwtUtil.validateToken("not-a-jwt-token"));
    }

    // ==================== CLAIM EXTRACTION TESTS ====================

    @Test
    @DisplayName("ExtractUserId - Success: Should extract user ID from token")
    void testExtractUserId_Success() {
        // Given
        String token = jwtUtil.generateAccessToken(testUser);

        // When
        UUID extractedId = jwtUtil.extractUserId(token);

        // Then
        assertEquals(testUser.getId(), extractedId);
    }

    @Test
    @DisplayName("ExtractEmail - Success: Should extract email from token")
    void testExtractEmail_Success() {
        // Given
        String token = jwtUtil.generateAccessToken(testUser);

        // When
        String extractedEmail = jwtUtil.extractEmail(token);

        // Then
        assertEquals(testUser.getEmail(), extractedEmail);
    }

    @Test
    @DisplayName("ExtractRole - Success: Should extract role from token")
    void testExtractRole_Success() {
        // Given
        String token = jwtUtil.generateAccessToken(testUser);

        // When
        String extractedRole = jwtUtil.extractRole(token);

        // Then
        assertEquals(testUser.getRole().name(), extractedRole);
    }

    // ==================== TOKEN EXPIRATION TESTS ====================

    @Test
    @DisplayName("IsTokenExpired - False: Fresh token should not be expired")
    void testIsTokenExpired_NotExpired() {
        // Given
        String token = jwtUtil.generateAccessToken(testUser);

        // When
        boolean isExpired = jwtUtil.isTokenExpired(token);

        // Then
        assertFalse(isExpired);
    }

    @Test
    @DisplayName("IsTokenExpired - True: Expired token should be detected")
    void testIsTokenExpired_Expired() {
        // Given: Create token with negative expiration (expired)
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", -1000L);
        String token = jwtUtil.generateAccessToken(testUser);
        
        // Reset expiration to normal
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", 86400000L);

        // When
        boolean isExpired = jwtUtil.isTokenExpired(token);

        // Then
        assertTrue(isExpired);
    }

    // ==================== CONFIGURATION TESTS ====================

    @Test
    @DisplayName("GetJwtExpiration - Should return configured expiration")
    void testGetJwtExpiration() {
        // When
        long expiration = jwtUtil.getJwtExpiration();

        // Then
        assertEquals(86400000L, expiration); // 24 hours
    }

    @Test
    @DisplayName("GetRefreshExpiration - Should return configured expiration")
    void testGetRefreshExpiration() {
        // When
        long expiration = jwtUtil.getRefreshExpiration();

        // Then
        assertEquals(2592000000L, expiration); // 30 days
    }

    // ==================== DIFFERENT USER ROLES TESTS ====================

    @Test
    @DisplayName("GenerateAccessToken - Staff Role: Should include STAFF role")
    void testGenerateAccessToken_StaffRole() {
        // Given
        testUser.setRole(User.UserRole.STAFF);

        // When
        String token = jwtUtil.generateAccessToken(testUser);
        String role = jwtUtil.extractRole(token);

        // Then
        assertEquals("STAFF", role);
    }

    @Test
    @DisplayName("GenerateAccessToken - Admin Role: Should include ADMIN role")
    void testGenerateAccessToken_AdminRole() {
        // Given
        testUser.setRole(User.UserRole.ADMIN);

        // When
        String token = jwtUtil.generateAccessToken(testUser);
        String role = jwtUtil.extractRole(token);

        // Then
        assertEquals("ADMIN", role);
    }
}




