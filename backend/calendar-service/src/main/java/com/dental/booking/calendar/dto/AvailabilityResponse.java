package com.dental.booking.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Availability Response DTO
 * Story 3.1: Real-Time Availability Calendar API
 * 
 * Wraps slots and dentists for the API response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {
    
    private List<AvailabilitySlotDTO> slots;
    private List<DentistDTO> dentists;
}

