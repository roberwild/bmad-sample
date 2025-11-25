package com.dental.booking.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Logging Filter - Logs all requests and responses
 * 
 * Global filter applied to all routes
 * Logs: method, path, status, response time, user ID
 * Used for monitoring and debugging
 * 
 * Story 1.4: API Gateway & Service Mesh Setup
 * NFR-M3: Structured logging for monitoring
 * NFR-P1: Track response times (<300ms target)
 */
@Component
@Slf4j
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        long startTime = System.currentTimeMillis();

        String method = request.getMethod().toString();
        String path = request.getPath().toString();
        String clientIp = getClientIp(request);

        log.info("➡️ Incoming request: {} {} from {}", method, path, clientIp);

        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            ServerHttpResponse response = exchange.getResponse();
            long duration = System.currentTimeMillis() - startTime;
            
            int statusCode = response.getStatusCode() != null ? 
                response.getStatusCode().value() : 500;

            // Get user info if available (set by AuthenticationFilter)
            String userId = request.getHeaders().getFirst("X-User-Id");
            String userRole = request.getHeaders().getFirst("X-User-Role");

            // Log response with structured data
            log.info("⬅️ Response: {} {} | Status: {} | Duration: {}ms | User: {} ({})", 
                    method, path, statusCode, duration, 
                    userId != null ? userId : "anonymous",
                    userRole != null ? userRole : "none");

            // Warn if response time is slow (NFR-P1: <300ms target)
            if (duration > 300) {
                log.warn("⚠️ Slow response detected: {}ms for {} {}", duration, method, path);
            }
        }));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE; // Run last to measure total time
    }

    /**
     * Extract client IP from request
     * Handles X-Forwarded-For header for proxies
     */
    private String getClientIp(ServerHttpRequest request) {
        String ip = request.getHeaders().getFirst("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getHeaders().getFirst("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddress() != null ? 
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
        }
        return ip;
    }
}




