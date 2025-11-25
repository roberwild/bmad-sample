package com.dental.booking.calendar.repository;

import com.dental.booking.calendar.entity.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Availability Slot Repository
 * Story 3.1: Real-Time Availability Calendar API
 */
@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, UUID> {
    
    @Query("SELECT s FROM AvailabilitySlot s WHERE s.date BETWEEN :startDate AND :endDate " +
           "AND s.status = 'available' ORDER BY s.date, s.startTime")
    List<AvailabilitySlot> findAvailableSlotsBetweenDates(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT s FROM AvailabilitySlot s WHERE s.date BETWEEN :startDate AND :endDate " +
           "AND s.dentistId = :dentistId AND s.status = 'available' " +
           "ORDER BY s.date, s.startTime")
    List<AvailabilitySlot> findAvailableSlotsByDentistBetweenDates(
        @Param("dentistId") UUID dentistId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
}

