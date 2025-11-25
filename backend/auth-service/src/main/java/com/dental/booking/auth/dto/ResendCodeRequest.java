package com.dental.booking.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Resend Verification Code Request DTO
 * Story 2.1: Patient Registration with Email Verification
 */
@Data
public class ResendCodeRequest {
    @NotBlank(message = "Email es requerido")
    @Email(message = "Email debe tener formato válido")
    private String email;
}

