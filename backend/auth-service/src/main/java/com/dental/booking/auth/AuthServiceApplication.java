package com.dental.booking.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * DentalBooking Auth Service - OAuth 2.0 + JWT Authentication
 * Port: 8081
 * Provides: Login, Registration, Token Validation, Password Recovery, Email Verification
 * 
 * Story 1.3: OAuth 2.0 Authentication Service
 * Story 2.1: Patient Registration with Email Verification
 * Architecture: Microservice for centralized authentication
 */
@SpringBootApplication
@EntityScan("com.dental.booking.auth.entity")
@EnableJpaRepositories("com.dental.booking.auth.repository")
@EnableAsync
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
        System.out.println("🔐 Auth Service started on port 8081");
        System.out.println("📋 Endpoints: /api/v1/auth/login, /register, /verify, /refresh, /validate");
        System.out.println("✉️  Email verification enabled (MailHog: http://localhost:8025)");
    }
}




