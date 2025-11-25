package com.dental.booking.calendar.repository;

import com.dental.booking.calendar.entity.Dentist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Dentist Repository
 * Story 3.1: Real-Time Availability Calendar API
 */
@Repository
public interface DentistRepository extends JpaRepository<Dentist, UUID> {
    
    List<Dentist> findByActiveTrue();
}

