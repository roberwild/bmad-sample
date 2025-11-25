package com.dental.booking.calendar.dto;

import com.dental.booking.calendar.entity.AvailabilitySlot;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Availability Slot DTO
 * Story 3.1: Real-Time Availability Calendar API
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySlotDTO {
    
    private UUID id;
    private UUID dentistId;
    private String dentistName;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private int duration;

    public static AvailabilitySlotDTO fromEntity(AvailabilitySlot slot, String dentistName) {
        return AvailabilitySlotDTO.builder()
                .id(slot.getId())
                .dentistId(slot.getDentistId())
                .dentistName(dentistName)
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .status(slot.getStatus().name().toLowerCase())
                .duration(slot.getDurationMinutes())
                .build();
    }
}

