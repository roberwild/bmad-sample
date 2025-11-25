package com.dental.booking.calendar.dto;

import com.dental.booking.calendar.entity.Dentist;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Dentist DTO
 * Story 3.1: Real-Time Availability Calendar API
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DentistDTO {
    
    private UUID id;
    private String name;
    private String specialty;
    private String photoUrl;

    public static DentistDTO fromEntity(Dentist dentist) {
        return DentistDTO.builder()
                .id(dentist.getId())
                .name(dentist.getName())
                .specialty(dentist.getSpecialty())
                .photoUrl(dentist.getPhotoUrl())
                .build();
    }
}

