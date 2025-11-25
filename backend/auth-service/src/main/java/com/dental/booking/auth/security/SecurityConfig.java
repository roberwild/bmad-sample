package com.dental.booking.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security Configuration
 * - BCrypt password encoder (cost 12 - NFR-S1)
 * - Stateless session (JWT-based)
 * - Public endpoints: /auth/login, /register, /forgot-password
 * - CORS configuration
 * 
 * Story 1.3: OAuth 2.0 Authentication Service
 * NFR-S1: Bcrypt cost factor ≥12
 * NFR-S4: CORS protection
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        System.out.println("🔓 SecurityConfig: TESTING MODE - Security temporalmente permisivo");

        http
                .csrf(csrf -> csrf.disable()) // Stateless API with JWT
                .cors(cors -> cors.disable()) // CORS is handled by Gateway
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // TODO: TESTING ONLY - Permitir todo temporalmente
                        .anyRequest().permitAll());

        System.out.println("✅ SecurityConfig: Filtros configurados (modo testing)");
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt with strength 12 (NFR-S1: cost factor ≥12)
        return new BCryptPasswordEncoder(12);
    }

    // CORS is now handled by Gateway Service only
    // @Bean
    // public CorsConfigurationSource corsConfigurationSource() {
    //     CorsConfiguration configuration = new CorsConfiguration();
    //     configuration.setAllowedOrigins(Arrays.asList(
    //             "http://localhost:3000", // React dev server
    //             "http://localhost:5173", // Vite dev server
    //             "https://dentalbooking.com",
    //             "https://admin.dentalbooking.com"));
    //     configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    //     configuration.setAllowedHeaders(Arrays.asList("*"));
    //     configuration.setAllowCredentials(true);
    //     configuration.setMaxAge(3600L);
    //
    //     UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    //     source.registerCorsConfiguration("/**", configuration);
    //     return source;
    // }
}
