package com.dental.booking.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Role Filter - Validates user roles for protected routes
 * 
 * Applied after AuthenticationFilter
 * Checks if user role matches required roles
 * Used for admin-only routes
 * 
 * Story 1.4: API Gateway & Service Mesh Setup
 * Story 6.1: Admin Authentication (ADMIN/STAFF roles)
 * NFR-S3: Role-based access control
 */
@Component
@Slf4j
public class RoleFilter extends AbstractGatewayFilterFactory<RoleFilter.Config> {

    public RoleFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // Get user role from header (set by AuthenticationFilter)
            String userRole = request.getHeaders().getFirst("X-User-Role");

            if (userRole == null) {
                return onError(exchange, "User role not found", HttpStatus.FORBIDDEN);
            }

            // Check if user has required role
            List<String> allowedRoles = config.getRoles();
            if (!allowedRoles.contains(userRole)) {
                log.warn("Access denied for user with role: {}. Required roles: {}", userRole, allowedRoles);
                return onError(exchange, "Insufficient permissions", HttpStatus.FORBIDDEN);
            }

            log.debug("Role check passed: {} matches {}", userRole, allowedRoles);
            return chain.filter(exchange);
        };
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");
        
        String errorBody = String.format("{\"error\":\"%s\",\"status\":%d}", message, status.value());
        
        return response.writeWith(Mono.just(response.bufferFactory()
                .wrap(errorBody.getBytes(StandardCharsets.UTF_8))));
    }

    public static class Config {
        private List<String> roles;

        public List<String> getRoles() {
            return roles;
        }

        public void setRoles(List<String> roles) {
            this.roles = roles;
        }

        public void setRoles(String... roles) {
            this.roles = Arrays.asList(roles);
        }
    }
}




