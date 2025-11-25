package com.dental.booking.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

/**
 * DentalBooking API Gateway
 * Port: 8080 (Main entry point)
 * 
 * Routes requests to:
 * - auth-service (8081)
 * - user-service (8082)
 * - appointment-service (8083)
 * - calendar-service (8084)
 * - notification-service (8085)
 * - admin-service (8086)
 * - audit-service (8088)
 * 
 * Features:
 * - JWT Authentication
 * - Rate Limiting (Redis-based)
 * - CORS Configuration
 * - Request/Response Logging
 * - Role-based Authorization
 * 
 * Story 1.4: API Gateway & Service Mesh Setup
 * NFR-S4: Rate limiting (100 req/min public, 500 req/min authenticated)
 * NFR-P1: Response time <300ms
 */
@SpringBootApplication
public class GatewayServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayServiceApplication.class, args);
        System.out.println("🚪 API Gateway started on port 8080");
        System.out.println("📡 Routing to 7 microservices");
        System.out.println("🔐 JWT Authentication enabled");
        System.out.println("⚡ Rate limiting configured (Redis)");
    }
}




