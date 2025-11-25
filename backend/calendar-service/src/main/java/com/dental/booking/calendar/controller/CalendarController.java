package com.dental.booking.calendar.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dental.booking.calendar.dto.AvailabilityResponse;
import com.dental.booking.calendar.dto.DentistDTO;
import com.dental.booking.calendar.service.AvailabilityService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Calendar Controller
 * Story 3.1: Real-Time Availability Calendar API
 * 
 * REST endpoints for calendar and availability
 */
@RestController
@RequestMapping("/api/v1/calendar")
@RequiredArgsConstructor
@Slf4j
// @CrossOrigin removed - CORS handled by API Gateway
public class CalendarController {

    private final AvailabilityService availabilityService;

    /**
     * GET /api/v1/calendar/availability
     * Get available slots for date range
     * 
     * Query params:
     * - startDate: YYYY-MM-DD (required)
     * - endDate: YYYY-MM-DD (required)
     * - dentistId: UUID (optional)
     */
    @GetMapping("/availability")
    public ResponseEntity<?> getAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) UUID dentistId) {
        try {
            log.info("GET /availability - startDate: {}, endDate: {}, dentistId: {}",
                    startDate, endDate, dentistId);

            // Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "startDate must be before or equal to endDate"));
            }

            // Limit to 30 days
            if (endDate.isAfter(startDate.plusDays(30))) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Date range cannot exceed 30 days"));
            }

            AvailabilityResponse response = availabilityService.getAvailability(
                    startDate, endDate, dentistId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting availability: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()));
        }
    }

    /**
     * GET /api/v1/calendar/dentists
     * Get all active dentists
     */
    @GetMapping("/dentists")
    public ResponseEntity<?> getDentists() {
        try {
            log.info("GET /dentists");
            List<DentistDTO> dentists = availabilityService.getAllDentists();
            return ResponseEntity.ok(dentists);
        } catch (Exception e) {
            log.error("Error getting dentists: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "calendar-service",
                "timestamp", System.currentTimeMillis()));
    }
}
