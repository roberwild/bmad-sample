package com.dental.booking.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Email Service - Sends verification codes and notifications
 * Story 2.1: Patient Registration with Email Verification
 * 
 * Uses MailHog for development (configured in application.yml)
 * Production: Will use AWS SES
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    
    @Value("${app.frontend-url}")
    private String frontendUrl;

    /**
     * Send verification code email
     * Async to not block registration
     */
    @Async
    public void sendVerificationCode(String toEmail, String fullName, String code) {
        log.info("Sending verification code to: {}", toEmail);
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@clinicadental.com");
            message.setTo(toEmail);
            message.setSubject("Verifica tu cuenta - Clínica Dental");
            message.setText(buildVerificationEmailBody(fullName, code));
            
            mailSender.send(message);
            log.info("✅ Verification email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("❌ Failed to send verification email to: {}", toEmail, e);
            // Don't throw exception - email failure shouldn't block registration
        }
    }

    /**
     * Send password reset email
     * Story 2.3: Password Recovery
     */
    @Async
    public void sendPasswordResetEmail(String toEmail, String fullName, String resetToken) {
        log.info("Sending password reset email to: {}", toEmail);
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("noreply@clinicadental.com");
            message.setTo(toEmail);
            message.setSubject("Recupera tu contraseña - Clínica Dental");
            message.setText(buildPasswordResetEmailBody(fullName, resetToken));
            
            mailSender.send(message);
            log.info("✅ Password reset email sent successfully to: {}", toEmail);
            
        } catch (Exception e) {
            log.error("❌ Failed to send password reset email to: {}", toEmail, e);
        }
    }

    /**
     * Build verification email body
     */
    private String buildVerificationEmailBody(String fullName, String code) {
        String verificationLink = frontendUrl + "/verify-email";
        
        return String.format("""
            Hola %s,
            
            ¡Bienvenido a Clínica Dental!
            
            Tu código de verificación es:
            
                %s
            
            Este código expirará en 15 minutos.
            
            Para verificar tu cuenta, haz clic en el siguiente enlace y ingresa el código:
            %s
            
            Si no solicitaste este registro, puedes ignorar este correo.
            
            Saludos,
            Equipo de Clínica Dental
            
            ---
            Este es un correo automático, por favor no respondas.
            """, fullName, code, verificationLink);
    }

    /**
     * Build password reset email body
     */
    private String buildPasswordResetEmailBody(String fullName, String resetToken) {
        String resetLink = frontendUrl + "/reset-password?token=" + resetToken;
        
        return String.format("""
            Hola %s,
            
            Recibimos una solicitud para restablecer tu contraseña.
            
            Haz clic en el siguiente enlace para continuar:
            %s
            
            Este enlace expirará en 1 hora.
            
            Si no solicitaste este cambio, puedes ignorar este correo y tu contraseña permanecerá sin cambios.
            
            Saludos,
            Equipo de Clínica Dental
            
            ---
            Este es un correo automático, por favor no respondas.
            """, fullName, resetLink);
    }
}

