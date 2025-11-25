package com.dental.booking.appointment.dto;

import com.dental.booking.appointment.entity.AppointmentRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Appointment Request DTO
 * Story 4.1: Appointment Request Form
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestDTO {
    
    private UUID id;
    private UUID patientId;
    private UUID dentistId;
    private UUID requestedSlotId;
    private String reason;
    private String status;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional info from joined tables (populated in service)
    private String dentistName;
    private String date;
    private String startTime;
    private String endTime;

    public static AppointmentRequestDTO fromEntity(AppointmentRequest request) {
        return AppointmentRequestDTO.builder()
                .id(request.getId())
                .patientId(request.getPatientId())
                .dentistId(request.getDentistId())
                .requestedSlotId(request.getRequestedSlotId())
                .reason(request.getReason())
                .status(request.getStatus().name().toLowerCase())
                .rejectionReason(request.getRejectionReason())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}

