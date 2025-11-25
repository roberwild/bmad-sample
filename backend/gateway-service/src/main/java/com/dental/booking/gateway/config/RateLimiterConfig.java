package com.dental.booking.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

/**
 * Rate Limiter Configuration
 * Story 1.4: API Gateway & Service Mesh Setup
 * NFR-S2: Rate limiting configuration
 */
@Configuration
public class RateLimiterConfig {

    /**
     * Define a key resolver for rate limiting
     * Uses client IP address as the key
     */
    @Bean
    @Primary
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // Use IP address as key for rate limiting
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }

    /**
     * Default RedisRateLimiter configuration
     * These are fallback values if not specified in routes
     */
    @Bean
    public RedisRateLimiter defaultRedisRateLimiter() {
        return new RedisRateLimiter(
            100,  // replenishRate: tokens per second
            200   // burstCapacity: maximum tokens
        );
    }
}

