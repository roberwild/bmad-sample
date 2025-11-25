package com.dental.booking.appointment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

/**
 * Create Appointment Request DTO
 * Story 4.1: Appointment Request Form
 */
@Data
public class CreateRequestDTO {
    
    @NotNull(message = "Slot ID es requerido")
    private UUID slotId;
    
    @Size(max = 200, message = "Razón no puede exceder 200 caracteres")
    private String reason;
    
    @NotNull(message = "Confirmación de asistencia es requerida")
    private Boolean confirmAttendance;
}

