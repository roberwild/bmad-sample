package com.dental.booking.auth.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Update Profile Request DTO
 * Story 2.4: Patient Dashboard
 */
@Data
public class UpdateProfileRequest {

    @Size(max = 100, message = "Nombre no puede exceder 100 caracteres")
    private String fullName;

    @Pattern(regexp = "^\\+34[0-9]{9}$", message = "Teléfono debe tener formato +34XXXXXXXXX")
    private String phone;
}

