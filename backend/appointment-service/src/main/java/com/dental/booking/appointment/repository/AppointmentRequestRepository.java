package com.dental.booking.appointment.repository;

import com.dental.booking.appointment.entity.AppointmentRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Appointment Request Repository
 * Story 4.1: Appointment Request Form
 */
@Repository
public interface AppointmentRequestRepository extends JpaRepository<AppointmentRequest, UUID> {
    
    List<AppointmentRequest> findByPatientIdOrderByCreatedAtDesc(UUID patientId);
    
    List<AppointmentRequest> findByPatientIdAndStatus(UUID patientId, AppointmentRequest.RequestStatus status);
}

