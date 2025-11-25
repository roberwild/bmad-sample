package com.dental.booking.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * Verify Code Request DTO
 * Story 2.1: Patient Registration with Email Verification
 */
@Data
public class VerifyCodeRequest {

    @NotBlank(message = "Email es requerido")
    @Email(message = "Email debe tener formato válido")
    private String email;

    @NotBlank(message = "Código de verificación es requerido")
    @Pattern(regexp = "^[0-9]{6}$", message = "Código debe ser de 6 dígitos numéricos")
    private String code;
}

