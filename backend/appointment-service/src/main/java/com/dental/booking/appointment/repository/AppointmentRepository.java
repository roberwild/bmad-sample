package com.dental.booking.appointment.repository;

import com.dental.booking.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Appointment Repository
 * Story 4.3: Request Status Tracking
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    
    List<Appointment> findByPatientIdAndDateGreaterThanEqualOrderByDateAsc(
        UUID patientId, LocalDate fromDate
    );
    
    List<Appointment> findByPatientIdAndDateLessThanOrderByDateDesc(
        UUID patientId, LocalDate toDate
    );
}

