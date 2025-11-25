package com.dental.booking.auth.service;

import com.dental.booking.auth.dto.LoginRequest;
import com.dental.booking.auth.dto.RegisterRequest;
import com.dental.booking.auth.dto.AuthResponse;
import com.dental.booking.auth.entity.RefreshToken;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.repository.RefreshTokenRepository;
import com.dental.booking.auth.repository.UserRepository;
import com.dental.booking.auth.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for AuthService
 * Target: 80%+ code coverage (NFR-M2)
 * Story 1.3: OAuth 2.0 Authentication Service
 * Story 2.1: Patient Registration
 * Story 2.2: Patient Login
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest validRegisterRequest;
    private LoginRequest validLoginRequest;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Setup valid register request
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setFullName("Juan Pérez");
        validRegisterRequest.setEmail("juan.perez@example.com");
        validRegisterRequest.setPhone("+34612345678");
        validRegisterRequest.setPassword("Password123");
        validRegisterRequest.setGdprConsent(true);

        // Setup valid login request
        validLoginRequest = new LoginRequest();
        validLoginRequest.setEmail("juan.perez@example.com");
        validLoginRequest.setPassword("Password123");
        validLoginRequest.setRememberMe(true);

        // Setup test user
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("juan.perez@example.com")
                .passwordHash("$2a$12$hashedPassword")
                .fullName("Juan Pérez")
                .phone("+34612345678")
                .role(User.UserRole.PATIENT)
                .status(User.UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // ==================== REGISTRATION TESTS ====================

    @Test
    @DisplayName("Register - Success: Should create new patient user")
    void testRegister_Success() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$12$hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateAccessToken(any(User.class))).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("refresh_token");
        when(jwtUtil.getJwtExpiration()).thenReturn(86400000L);

        // When
        AuthResponse response = authService.register(validRegisterRequest, "127.0.0.1");

        // Then
        assertNotNull(response);
        assertEquals("access_token", response.getAccessToken());
        assertEquals("refresh_token", response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertNotNull(response.getUser());
        assertEquals("juan.perez@example.com", response.getUser().getEmail());
        assertEquals("Juan Pérez", response.getUser().getFullName());

        // Verify interactions
        verify(userRepository).existsByEmail("juan.perez@example.com");
        verify(passwordEncoder).encode("Password123");
        verify(userRepository).save(any(User.class));
        verify(refreshTokenRepository).save(any(RefreshToken.class));

        // Verify user was created with correct properties
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        assertEquals(User.UserRole.PATIENT, capturedUser.getRole());
        assertEquals(User.UserStatus.UNVERIFIED, capturedUser.getStatus());
        assertNotNull(capturedUser.getGdprConsentAt());
        assertEquals("127.0.0.1", capturedUser.getGdprConsentIp());
    }

    @Test
    @DisplayName("Register - Failure: Email already exists")
    void testRegister_EmailAlreadyExists() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.register(validRegisterRequest, "127.0.0.1"));
        
        assertEquals("El email ya está registrado", exception.getMessage());
        verify(userRepository).existsByEmail("juan.perez@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    // ==================== LOGIN TESTS ====================

    @Test
    @DisplayName("Login - Success: Should authenticate user with valid credentials")
    void testLogin_Success() {
        // Given
        testUser.setStatus(User.UserStatus.ACTIVE);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateAccessToken(any(User.class))).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("refresh_token");
        when(jwtUtil.getJwtExpiration()).thenReturn(86400000L);

        // When
        AuthResponse response = authService.login(validLoginRequest);

        // Then
        assertNotNull(response);
        assertEquals("access_token", response.getAccessToken());
        assertEquals("refresh_token", response.getRefreshToken());
        
        // Verify last login was updated
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertNotNull(savedUser.getLastLogin());
        assertEquals(0, savedUser.getFailedLoginAttempts());
    }

    @Test
    @DisplayName("Login - Failure: User not found")
    void testLogin_UserNotFound() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.login(validLoginRequest));
        
        assertEquals("Email o contraseña incorrectos", exception.getMessage());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Login - Failure: Invalid password")
    void testLogin_InvalidPassword() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.login(validLoginRequest));
        
        assertEquals("Email o contraseña incorrectos", exception.getMessage());
        
        // Verify failed login attempt was recorded
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Login - Failure: Account locked after 5 failed attempts")
    void testLogin_AccountLockedAfter5Attempts() {
        // Given
        testUser.setFailedLoginAttempts(5);
        testUser.setLockoutUntil(LocalDateTime.now().plusMinutes(15));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.login(validLoginRequest));
        
        assertTrue(exception.getMessage().contains("Cuenta bloqueada"));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Login - Failure: Account not active (unverified)")
    void testLogin_AccountNotActive() {
        // Given
        testUser.setStatus(User.UserStatus.UNVERIFIED);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.login(validLoginRequest));
        
        assertTrue(exception.getMessage().contains("Cuenta inactiva"));
    }

    @Test
    @DisplayName("Login - Remember Me: Should save refresh token when rememberMe is true")
    void testLogin_RememberMe_SavesRefreshToken() {
        // Given
        testUser.setStatus(User.UserStatus.ACTIVE);
        validLoginRequest.setRememberMe(true);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateAccessToken(any(User.class))).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("refresh_token");
        when(jwtUtil.getJwtExpiration()).thenReturn(86400000L);

        // When
        authService.login(validLoginRequest);

        // Then
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Login - No Remember Me: Should not save refresh token when rememberMe is false")
    void testLogin_NoRememberMe_DoesNotSaveRefreshToken() {
        // Given
        testUser.setStatus(User.UserStatus.ACTIVE);
        validLoginRequest.setRememberMe(false);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateAccessToken(any(User.class))).thenReturn("access_token");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("refresh_token");
        when(jwtUtil.getJwtExpiration()).thenReturn(86400000L);

        // When
        authService.login(validLoginRequest);

        // Then
        verify(refreshTokenRepository, never()).save(any(RefreshToken.class));
    }

    // ==================== REFRESH TOKEN TESTS ====================

    @Test
    @DisplayName("RefreshToken - Success: Should generate new access token")
    void testRefreshAccessToken_Success() {
        // Given
        RefreshToken refreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .userId(testUser.getId())
                .token("valid_refresh_token")
                .expiresAt(LocalDateTime.now().plusDays(30))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken(anyString())).thenReturn(Optional.of(refreshToken));
        when(userRepository.findById(any(UUID.class))).thenReturn(Optional.of(testUser));
        when(jwtUtil.generateAccessToken(any(User.class))).thenReturn("new_access_token");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("new_refresh_token");
        when(jwtUtil.getJwtExpiration()).thenReturn(86400000L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenReturn(refreshToken);

        // When
        AuthResponse response = authService.refreshAccessToken("valid_refresh_token");

        // Then
        assertNotNull(response);
        assertEquals("new_access_token", response.getAccessToken());
        assertEquals("new_refresh_token", response.getRefreshToken());

        // Verify old token was revoked
        verify(refreshTokenRepository).save(argThat(token -> token.getRevoked()));
        
        // Verify new token was saved
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("RefreshToken - Failure: Token not found")
    void testRefreshAccessToken_TokenNotFound() {
        // Given
        when(refreshTokenRepository.findByToken(anyString())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.refreshAccessToken("invalid_token"));
        
        assertEquals("Refresh token inválido", exception.getMessage());
    }

    @Test
    @DisplayName("RefreshToken - Failure: Token expired")
    void testRefreshAccessToken_TokenExpired() {
        // Given
        RefreshToken expiredToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .userId(testUser.getId())
                .token("expired_token")
                .expiresAt(LocalDateTime.now().minusDays(1))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken(anyString())).thenReturn(Optional.of(expiredToken));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.refreshAccessToken("expired_token"));
        
        assertEquals("Refresh token expirado o revocado", exception.getMessage());
    }

    @Test
    @DisplayName("RefreshToken - Failure: Token revoked")
    void testRefreshAccessToken_TokenRevoked() {
        // Given
        RefreshToken revokedToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .userId(testUser.getId())
                .token("revoked_token")
                .expiresAt(LocalDateTime.now().plusDays(30))
                .revoked(true)
                .build();

        when(refreshTokenRepository.findByToken(anyString())).thenReturn(Optional.of(revokedToken));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.refreshAccessToken("revoked_token"));
        
        assertEquals("Refresh token expirado o revocado", exception.getMessage());
    }

    // ==================== TOKEN VALIDATION TESTS ====================

    @Test
    @DisplayName("ValidateToken - Success: Should return user for valid token")
    void testValidateToken_Success() {
        // Given
        UUID userId = testUser.getId();
        when(jwtUtil.extractUserId(anyString())).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // When
        User result = authService.validateToken("valid_token");

        // Then
        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getEmail(), result.getEmail());
        verify(jwtUtil).extractUserId("valid_token");
    }

    @Test
    @DisplayName("ValidateToken - Failure: User not found")
    void testValidateToken_UserNotFound() {
        // Given
        UUID userId = UUID.randomUUID();
        when(jwtUtil.extractUserId(anyString())).thenReturn(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> authService.validateToken("valid_token"));
        
        assertEquals("Usuario no encontrado", exception.getMessage());
    }

    // ==================== LOGOUT TESTS ====================

    @Test
    @DisplayName("Logout - Success: Should delete refresh tokens")
    void testLogout_Success() {
        // Given
        UUID userId = UUID.randomUUID();
        doNothing().when(refreshTokenRepository).deleteByUserId(userId);

        // When
        authService.logout(userId);

        // Then
        verify(refreshTokenRepository).deleteByUserId(userId);
    }
}




