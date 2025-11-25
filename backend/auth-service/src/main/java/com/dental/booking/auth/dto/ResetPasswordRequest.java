package com.dental.booking.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * Reset Password Request DTO
 * Story 2.3: Password Recovery Flow
 */
@Data
public class ResetPasswordRequest {

    @NotBlank(message = "Token es requerido")
    private String token;

    @NotBlank(message = "Nueva contraseña es requerida")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$",
        message = "Contraseña debe tener al menos 8 caracteres, 1 mayúscula y 1 número"
    )
    private String newPassword;

    @NotBlank(message = "Confirmación de contraseña es requerida")
    private String confirmPassword;
}

