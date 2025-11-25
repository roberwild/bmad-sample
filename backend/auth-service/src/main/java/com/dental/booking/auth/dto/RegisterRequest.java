package com.dental.booking.auth.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Registration request DTO
 * Story 2.1: Patient Registration with Email Verification
 * Validation: Email unique, password 8+ chars with uppercase + number
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Nombre completo es requerido")
    @Size(max = 100, message = "Nombre no puede exceder 100 caracteres")
    private String fullName;

    @NotBlank(message = "Email es requerido")
    @Email(message = "Email debe tener formato válido")
    private String email;

    @Pattern(regexp = "^(\\+?[0-9]{1,4})?[0-9]{9,15}$", message = "Teléfono debe tener formato válido (9-15 dígitos)")
    private String phone;

    @NotBlank(message = "Contraseña es requerida")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$",
        message = "Contraseña debe tener al menos 8 caracteres, 1 mayúscula y 1 número"
    )
    private String password;

    @AssertTrue(message = "Debes aceptar la Política de Privacidad (GDPR)")
    private boolean gdprConsent;
}




