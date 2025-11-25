package com.dental.booking.calendar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Calendar Service Application
 * Story 3.1: Real-Time Availability Calendar API
 * 
 * Microservice for calendar and availability management
 * Port: 8084
 */
@SpringBootApplication
@EntityScan("com.dental.booking.calendar.entity")
@EnableJpaRepositories("com.dental.booking.calendar.repository")
@EnableCaching
public class CalendarServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalendarServiceApplication.class, args);
        System.out.println("📅 Calendar Service started on port 8084");
        System.out.println("📋 Endpoints: /api/v1/calendar/availability, /api/v1/calendar/dentists");
        System.out.println("🔗 WebSocket: /ws/calendar/updates (coming soon)");
    }
}

