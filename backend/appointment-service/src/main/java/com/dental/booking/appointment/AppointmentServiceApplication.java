package com.dental.booking.appointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Appointment Service Application
 * Story 4.1: Appointment Request Form
 * 
 * Microservice for appointment requests and management
 * Port: 8083
 */
@SpringBootApplication
@EntityScan("com.dental.booking.appointment.entity")
@EnableJpaRepositories("com.dental.booking.appointment.repository")
public class AppointmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppointmentServiceApplication.class, args);
        System.out.println("📅 Appointment Service started on port 8083");
        System.out.println("📋 Endpoints: /api/v1/appointments/request, /api/v1/appointments/my-appointments");
    }
}

