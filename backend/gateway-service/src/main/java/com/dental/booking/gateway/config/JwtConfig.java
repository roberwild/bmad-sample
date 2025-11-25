package com.dental.booking.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT Configuration Properties
 * Story 1.4: API Gateway & Service Mesh Setup
 */
@Configuration
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtConfig {
    
    private String secret = "your-secret-key-must-be-at-least-256-bits-long-for-HS256-algorithm-this-is-development-only";
    
    private long expiration = 86400000; // 24 hours
    
    private long refreshExpiration = 2592000000L; // 30 days
}

