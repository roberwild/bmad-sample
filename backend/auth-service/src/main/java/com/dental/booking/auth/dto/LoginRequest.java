package com.dental.booking.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Login request DTO
 * Story 2.2: Patient Login with Session Management
 */
@Data
public class LoginRequest {

    @NotBlank(message = "Email es requerido")
    @Email(message = "Email debe tener formato válido")
    private String email;

    @NotBlank(message = "Contraseña es requerida")
    private String password;

    private boolean rememberMe = false;
}




