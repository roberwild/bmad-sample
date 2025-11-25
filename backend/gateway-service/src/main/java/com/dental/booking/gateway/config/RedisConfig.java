package com.dental.booking.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Redis Configuration for Rate Limiting
 * Story 1.4: API Gateway & Service Mesh Setup
 * 
 * Note: We rely on Spring Boot's auto-configuration for Redis
 * This class just logs the configuration
 */
@Configuration
@Slf4j
public class RedisConfig {

    @Value("${spring.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.redis.port:6379}")
    private int redisPort;

    @PostConstruct
    public void logRedisConfig() {
        log.info("✅ Redis configured for rate limiting: {}:{}", redisHost, redisPort);
        log.info("📊 Using Spring Boot auto-configuration for ReactiveRedisConnectionFactory");
    }
}

