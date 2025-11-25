package com.dental.booking.appointment.controller;

import com.dental.booking.appointment.dto.AppointmentRequestDTO;
import com.dental.booking.appointment.dto.CreateRequestDTO;
import com.dental.booking.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Appointment Controller
 * Story 4.1: Appointment Request Form
 * Story 4.3: Request Status Tracking
 * 
 * REST endpoints for appointment requests
 * CORS handled by API Gateway
 */
@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * POST /api/v1/appointments/request
     * Create appointment request
     * Story 4.1
     */
    @PostMapping("/request")
    public ResponseEntity<?> createRequest(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateRequestDTO dto
    ) {
        try {
            log.info("POST /request - userId: {}, slotId: {}", userId, dto.getSlotId());
            
            if (!dto.getConfirmAttendance()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Debes confirmar que asistirás a la cita"
                ));
            }

            AppointmentRequestDTO request = appointmentService.createRequest(
                    dto, UUID.fromString(userId)
            );

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "¡Solicitud enviada con éxito!",
                    "request", request
            ));
        } catch (Exception e) {
            log.error("Error creating request: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * GET /api/v1/appointments/my-appointments
     * Get my appointment requests
     * Story 4.3
     * 
     * Query params:
     * - status: pending|confirmed|rejected|cancelled (optional)
     */
    @GetMapping("/my-appointments")
    public ResponseEntity<?> getMyAppointments(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(required = false) String status
    ) {
        try {
            log.info("GET /my-appointments - userId: {}, status: {}", userId, status);

            List<AppointmentRequestDTO> requests = appointmentService.getMyRequests(
                    UUID.fromString(userId), status
            );

            return ResponseEntity.ok(Map.of(
                    "requests", requests,
                    "count", requests.size()
            ));
        } catch (Exception e) {
            log.error("Error getting appointments: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "appointment-service",
                "timestamp", System.currentTimeMillis()
        ));
    }
}

