package com.dental.booking.auth.controller;

import com.dental.booking.auth.dto.LoginRequest;
import com.dental.booking.auth.dto.RegisterRequest;
import com.dental.booking.auth.entity.User;
import com.dental.booking.auth.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration Tests for AuthController
 * Tests full request-response cycle with database
 * Story 1.3: OAuth 2.0 Authentication Service
 * Story 2.1: Patient Registration
 * Story 2.2: Patient Login
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private RegisterRequest validRegisterRequest;
    private LoginRequest validLoginRequest;

    @BeforeEach
    void setUp() {
        // Clean database
        userRepository.deleteAll();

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
    }

    // ==================== REGISTRATION INTEGRATION TESTS ====================

    @Test
    @DisplayName("POST /api/v1/auth/register - Success: Should register new patient")
    void testRegister_Success() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(86400000L))
                .andExpect(jsonPath("$.user.email").value("juan.perez@example.com"))
                .andExpect(jsonPath("$.user.fullName").value("Juan Pérez"))
                .andExpect(jsonPath("$.user.role").value("PATIENT"))
                .andExpect(jsonPath("$.user.status").value("UNVERIFIED"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Failure: Duplicate email")
    void testRegister_DuplicateEmail() throws Exception {
        // Given: Register first user
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isCreated());

        // When & Then: Try to register again with same email
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El email ya está registrado"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Failure: Invalid email format")
    void testRegister_InvalidEmail() throws Exception {
        // Given
        validRegisterRequest.setEmail("invalid-email");

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Failure: Weak password")
    void testRegister_WeakPassword() throws Exception {
        // Given
        validRegisterRequest.setPassword("weak");

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Failure: GDPR consent not provided")
    void testRegister_NoGdprConsent() throws Exception {
        // Given
        validRegisterRequest.setGdprConsent(false);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest());
    }

    // ==================== LOGIN INTEGRATION TESTS ====================

    @Test
    @DisplayName("POST /api/v1/auth/login - Success: Should authenticate user")
    void testLogin_Success() throws Exception {
        // Given: Create user
        createTestUser();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.user.email").value("juan.perez@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - Failure: User not found")
    void testLogin_UserNotFound() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Email o contraseña incorrectos"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - Failure: Invalid password")
    void testLogin_InvalidPassword() throws Exception {
        // Given: Create user
        createTestUser();
        validLoginRequest.setPassword("WrongPassword123");

        // When & Then
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Email o contraseña incorrectos"));
    }

    // ==================== VALIDATE TOKEN INTEGRATION TESTS ====================

    @Test
    @DisplayName("GET /api/v1/auth/validate - Success: Should validate token")
    void testValidateToken_Success() throws Exception {
        // Given: Register and get token
        MvcResult registerResult = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = registerResult.getResponse().getContentAsString();
        String accessToken = objectMapper.readTree(responseBody).get("accessToken").asText();

        // When & Then
        mockMvc.perform(get("/api/v1/auth/validate")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.user.email").value("juan.perez@example.com"))
                .andExpect(jsonPath("$.user.role").value("PATIENT"));
    }

    @Test
    @DisplayName("GET /api/v1/auth/validate - Failure: Missing Authorization header")
    void testValidateToken_MissingHeader() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/auth/validate"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/v1/auth/validate - Failure: Invalid token format")
    void testValidateToken_InvalidFormat() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/auth/validate")
                .header("Authorization", "Bearer invalid_token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.valid").value(false));
    }

    // ==================== LOGOUT INTEGRATION TESTS ====================

    @Test
    @DisplayName("POST /api/v1/auth/logout - Success: Should logout user")
    void testLogout_Success() throws Exception {
        // Given: Register and get token
        MvcResult registerResult = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = registerResult.getResponse().getContentAsString();
        String accessToken = objectMapper.readTree(responseBody).get("accessToken").asText();

        // When & Then
        mockMvc.perform(post("/api/v1/auth/logout")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Sesión cerrada exitosamente"));
    }

    // ==================== HELPER METHODS ====================

    private void createTestUser() {
        User user = User.builder()
                .email(validLoginRequest.getEmail())
                .passwordHash(passwordEncoder.encode(validLoginRequest.getPassword()))
                .fullName("Juan Pérez")
                .phone("+34612345678")
                .role(User.UserRole.PATIENT)
                .status(User.UserStatus.ACTIVE)
                .gdprConsentAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
        
        userRepository.save(user);
    }
}




