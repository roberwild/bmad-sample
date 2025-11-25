package com.dental.booking.appointment.service;

import com.dental.booking.appointment.dto.AppointmentRequestDTO;
import com.dental.booking.appointment.dto.CreateRequestDTO;
import com.dental.booking.appointment.entity.AppointmentRequest;
import com.dental.booking.appointment.repository.AppointmentRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Appointment Service
 * Story 4.1: Appointment Request Form
 * 
 * Business logic for appointment requests
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRequestRepository requestRepository;
    private final JdbcTemplate jdbcTemplate;
    private final RabbitTemplate rabbitTemplate;

    /**
     * Create appointment request
     * Story 4.1: POST /request
     */
    @Transactional
    public AppointmentRequestDTO createRequest(CreateRequestDTO dto, UUID patientId) {
        log.info("Creating appointment request for patient: {}, slot: {}", patientId, dto.getSlotId());

        // Check if slot is still available
        String checkSlotSql = "SELECT status, dentist_id FROM dental_booking_appointments.availability_slots WHERE id = ?";
        try {
            var slot = jdbcTemplate.queryForMap(checkSlotSql, dto.getSlotId());
            String status = (String) slot.get("status");
            
            if (!"available".equals(status)) {
                throw new RuntimeException("Este horario ya no está disponible. Por favor elige otro.");
            }

            UUID dentistId = (UUID) slot.get("dentist_id");

            // Mark slot as in_process (optimistic lock)
            String updateSlotSql = "UPDATE dental_booking_appointments.availability_slots SET status = 'in_process' WHERE id = ?";
            jdbcTemplate.update(updateSlotSql, dto.getSlotId());

            // Create request
            AppointmentRequest request = AppointmentRequest.builder()
                    .patientId(patientId)
                    .dentistId(dentistId)
                    .requestedSlotId(dto.getSlotId())
                    .reason(dto.getReason())
                    .status(AppointmentRequest.RequestStatus.pending)
                    .build();

            request = requestRepository.save(request);
            log.info("Appointment request created: {}", request.getId());

            // Publish RabbitMQ event
            publishRequestEvent(request);

            return AppointmentRequestDTO.fromEntity(request);
        } catch (Exception e) {
            log.error("Error creating appointment request: {}", e.getMessage(), e);
            throw new RuntimeException("Error al crear solicitud: " + e.getMessage());
        }
    }

    /**
     * Get my appointments/requests
     * Story 4.3: GET /my-appointments
     */
    public List<AppointmentRequestDTO> getMyRequests(UUID patientId, String statusFilter) {
        log.info("Getting requests for patient: {}, status: {}", patientId, statusFilter);

        List<AppointmentRequest> requests;
        if (statusFilter != null && !statusFilter.isEmpty()) {
            try {
                AppointmentRequest.RequestStatus status = AppointmentRequest.RequestStatus.valueOf(statusFilter.toUpperCase());
                requests = requestRepository.findByPatientIdAndStatus(patientId, status);
            } catch (IllegalArgumentException e) {
                // Invalid status, return all
                requests = requestRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
            }
        } else {
            requests = requestRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
        }

        // Convert to DTOs and enrich with slot info
        return requests.stream()
                .map(this::enrichRequestDTO)
                .collect(Collectors.toList());
    }

    /**
     * Enrich request DTO with slot information
     */
    private AppointmentRequestDTO enrichRequestDTO(AppointmentRequest request) {
        AppointmentRequestDTO dto = AppointmentRequestDTO.fromEntity(request);
        
        try {
            // Get slot and dentist info
            String sql = "SELECT s.date, s.start_time, s.end_time, d.name as dentist_name " +
                        "FROM dental_booking_appointments.availability_slots s " +
                        "JOIN dental_booking_users.dentists d ON s.dentist_id = d.id " +
                        "WHERE s.id = ?";
            
            var slotInfo = jdbcTemplate.queryForMap(sql, request.getRequestedSlotId());
            
            dto.setDate(slotInfo.get("date").toString());
            dto.setStartTime(slotInfo.get("start_time").toString());
            dto.setEndTime(slotInfo.get("end_time").toString());
            dto.setDentistName((String) slotInfo.get("dentist_name"));
        } catch (Exception e) {
            log.warn("Could not enrich request DTO: {}", e.getMessage());
        }
        
        return dto;
    }

    /**
     * Publish appointment.requested event to RabbitMQ
     */
    private void publishRequestEvent(AppointmentRequest request) {
        try {
            rabbitTemplate.convertAndSend(
                "appointment.requests",
                "appointment.requested",
                request
            );
            log.info("Published appointment.requested event for request: {}", request.getId());
        } catch (Exception e) {
            log.error("Error publishing RabbitMQ event: {}", e.getMessage(), e);
            // Don't fail the request if event publishing fails
        }
    }
}

