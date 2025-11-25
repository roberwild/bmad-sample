package com.dental.booking.calendar.service;

import com.dental.booking.calendar.dto.AvailabilityResponse;
import com.dental.booking.calendar.dto.AvailabilitySlotDTO;
import com.dental.booking.calendar.dto.DentistDTO;
import com.dental.booking.calendar.entity.AvailabilitySlot;
import com.dental.booking.calendar.entity.Dentist;
import com.dental.booking.calendar.repository.AvailabilitySlotRepository;
import com.dental.booking.calendar.repository.DentistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Availability Service
 * Story 3.1: Real-Time Availability Calendar API
 * 
 * Business logic for calendar availability
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AvailabilityService {

    private final AvailabilitySlotRepository slotRepository;
    private final DentistRepository dentistRepository;

    /**
     * Get available slots for date range
     * Redis cache with 30s TTL (configured in Redis Config)
     */
    @Cacheable(value = "availability", key = "#startDate + '_' + #endDate + '_' + #dentistId")
    public AvailabilityResponse getAvailability(
            LocalDate startDate,
            LocalDate endDate,
            UUID dentistId
    ) {
        log.info("Fetching availability from {} to {}, dentistId: {}",
                startDate, endDate, dentistId);

        // Get dentists
        List<Dentist> dentists = dentistId != null
                ? List.of(dentistRepository.findById(dentistId)
                    .orElseThrow(() -> new RuntimeException("Dentist not found")))
                : dentistRepository.findByActiveTrue();

        Map<UUID, String> dentistNamesMap = dentists.stream()
                .collect(Collectors.toMap(Dentist::getId, Dentist::getName));

        // Get slots
        List<AvailabilitySlot> slots = dentistId != null
                ? slotRepository.findAvailableSlotsByDentistBetweenDates(dentistId, startDate, endDate)
                : slotRepository.findAvailableSlotsBetweenDates(startDate, endDate);

        // Map to DTOs
        List<AvailabilitySlotDTO> slotDTOs = slots.stream()
                .map(slot -> AvailabilitySlotDTO.fromEntity(
                        slot,
                        dentistNamesMap.getOrDefault(slot.getDentistId(), "Unknown")
                ))
                .collect(Collectors.toList());

        List<DentistDTO> dentistDTOs = dentists.stream()
                .map(DentistDTO::fromEntity)
                .collect(Collectors.toList());

        log.info("Found {} available slots and {} dentists", slotDTOs.size(), dentistDTOs.size());

        return AvailabilityResponse.builder()
                .slots(slotDTOs)
                .dentists(dentistDTOs)
                .build();
    }

    /**
     * Get all active dentists
     */
    public List<DentistDTO> getAllDentists() {
        log.info("Fetching all active dentists");
        return dentistRepository.findByActiveTrue().stream()
                .map(DentistDTO::fromEntity)
                .collect(Collectors.toList());
    }
}

