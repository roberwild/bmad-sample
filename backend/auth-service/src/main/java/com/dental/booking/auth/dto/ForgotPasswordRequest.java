package com.dental.booking.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Forgot Password Request DTO
 * Story 2.3: Password Recovery Flow
 */
@Data
public class ForgotPasswordRequest {

    @NotBlank(message = "Email es requerido")
    @Email(message = "Email debe tener formato válido")
    private String email;
}

