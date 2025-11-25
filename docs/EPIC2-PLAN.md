# Epic 2: Patient Onboarding - Plan de Implementación

**Fecha Inicio**: 24 de Noviembre 2025  
**Status**: 🚧 En Progreso

---

## 🎯 Objetivo

Implementar el flujo completo de onboarding de pacientes:
- ✅ Registro con verificación de email
- ✅ Login con gestión de sesiones  
- ✅ Recuperación de contraseña
- ✅ Dashboard del paciente

---

## 📋 Stories y Progreso

### Story 2.1: Patient Registration with Email Verification ⏳
**FRs**: FR1-FR4  
**Status**: 🚧 In Progress  
**Estimado**: 3-4 horas

**Componentes**:
- [⏳] Backend: Email verification code system
- [⏳] Backend: Email service (MailHog para dev)
- [⏳] Frontend: Verification code page (6 inputs)
- [⏳] API: POST `/api/v1/auth/verify`
- [⏳] Testing: Verification flow end-to-end

**Tech Stack**:
- Spring Mail (SMTP)
- MailHog (dev email server)
- Material-UI (verification inputs)
- Redux Toolkit (verification state)

---

### Story 2.2: Patient Login with Session Management ⏸️
**FRs**: FR5, FR6, FR9-FR11  
**Status**: ⏸️ Pending  
**Estimado**: 2-3 horas

**Componentes**:
- [ ] Backend: Login attempt tracking (ya existe en Auth Service)
- [ ] Backend: Account lockout logic (ya existe)
- [ ] Frontend: Login page mejorada (biometric prep)
- [ ] Frontend: Session timeout modal
- [ ] API: Auto-refresh JWT interceptor (ya existe)
- [ ] Testing: Login flow + rate limiting

**Tech Stack**:
- Spring Security (account lockout)
- React + Redux (session management)
- Material-UI (login form mejorado)

---

### Story 2.3: Password Recovery Flow ⏸️
**FRs**: FR7-FR8  
**Status**: ⏸️ Pending  
**Estimado**: 2-3 horas

**Componentes**:
- [ ] Backend: Password reset tokens table
- [ ] Backend: Token generation & validation
- [ ] Backend: Email template para recovery
- [ ] Frontend: Forgot password page
- [ ] Frontend: Reset password page
- [ ] API: POST `/api/v1/auth/forgot-password`
- [ ] API: POST `/api/v1/auth/reset-password`
- [ ] Testing: Recovery flow end-to-end

**Tech Stack**:
- UUID tokens (1h expiry)
- Spring Mail (email templates)
- Material-UI (recovery forms)

---

### Story 2.4: Patient Dashboard Landing Page ⏸️
**FRs**: FR12-FR18 (parcial)  
**Status**: ⏸️ Pending  
**Estimado**: 3-4 horas

**Componentes**:
- [ ] Backend: User profile endpoints
- [ ] Backend: Upcoming appointments endpoint
- [ ] Frontend: Dashboard layout
- [ ] Frontend: Quick action cards
- [ ] Frontend: Upcoming appointments list
- [ ] Frontend: User avatar & profile menu
- [ ] API: GET `/api/v1/users/me`
- [ ] API: GET `/api/v1/appointments/upcoming`
- [ ] Testing: Dashboard loading & interactions

**Tech Stack**:
- Material-UI (cards, avatars)
- React Router (navigation)
- Redux Toolkit (user state)

---

## 🏗️ Arquitectura Epic 2

```
┌────────────────────────────────────────────────┐
│            Frontend (React/Flutter)            │
├────────────────────────────────────────────────┤
│  Registration  │  Login  │  Recovery  │  Dashboard │
│  /register     │ /login  │ /recover   │ /dashboard │
└────────┬───────┴────┬────┴─────┬──────┴─────┬──────┘
         │            │          │            │
         │ REST API   │          │            │
         ▼            ▼          ▼            ▼
┌────────────────────────────────────────────────┐
│          API Gateway (Port 8080)               │
│  - JWT Authentication                          │
│  - Rate Limiting                               │
│  - Request Routing                             │
└────────┬───────────────────────────────────────┘
         │
         ├──────────────┬───────────────┬─────────┐
         ▼              ▼               ▼         ▼
┌───────────────┐  ┌──────────┐  ┌─────────┐  ┌────────┐
│  Auth Service │  │   User   │  │  Email  │  │Appoint │
│  Port 8081    │  │ Service  │  │ Service │  │Service │
│               │  │ Port 8082│  │(MailHog)│  │Port8083│
│ • Login       │  │          │  │         │  │        │
│ • Register    │  │ • Profile│  │ • Send  │  │• List  │
│ • Verify      │  │ • Update │  │ • Queue │  │• Get   │
│ • JWT         │  │ • Delete │  │         │  │        │
└───────┬───────┘  └────┬─────┘  └────┬────┘  └───┬────┘
        │               │             │           │
        └───────────────┴─────────────┴───────────┘
                        │
                        ▼
            ┌───────────────────────┐
            │    PostgreSQL DB      │
            │  • users              │
            │  • verification_codes │
            │  • password_resets    │
            │  • appointments       │
            └───────────────────────┘
```

---

## 📝 Nuevas Entidades

### 1. Email Verification Codes
```sql
CREATE TABLE IF NOT EXISTS email_verification_codes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(6) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    attempts INT DEFAULT 0,
    CONSTRAINT fk_verification_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_verification_user ON email_verification_codes(user_id);
CREATE INDEX idx_verification_code ON email_verification_codes(code);
```

### 2. Password Reset Tokens
```sql
-- Ya existe en 01-init-schemas.sql:
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(255) UNIQUE NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 🔧 Configuración Requerida

### MailHog (Development Email Server)
```yaml
# docker-compose.yml
mailhog:
  image: mailhog/mailhog:latest
  container_name: dental_mailhog
  ports:
    - "1025:1025"  # SMTP server
    - "8025:8025"  # Web UI
  networks:
    - dental_network
```

### Spring Mail Configuration
```yaml
# application.yml
spring:
  mail:
    host: localhost
    port: 1025
    username: ""
    password: ""
    properties:
      mail:
        smtp:
          auth: false
          starttls:
            enable: false
```

---

## 📊 APIs a Implementar

### Auth Service (8081)
```
✅ POST /api/v1/auth/register      - Ya existe
✅ POST /api/v1/auth/login         - Ya existe
⏳ POST /api/v1/auth/verify        - Nuevo
⏳ POST /api/v1/auth/resend-code   - Nuevo
⏳ POST /api/v1/auth/forgot-password - Actualizar
⏳ POST /api/v1/auth/reset-password  - Actualizar
⏳ GET  /api/v1/auth/reset/validate  - Nuevo
```

### User Service (8082) - Nuevo
```
⏳ GET    /api/v1/users/me          - Profile
⏳ PUT    /api/v1/users/me          - Update profile
⏳ DELETE /api/v1/users/me          - Delete account
⏳ GET    /api/v1/users/me/data     - Export data (PDF)
⏳ PUT    /api/v1/users/me/notifications - Update preferences
```

---

## ✅ Criterios de Aceptación Epic 2

**Story 2.1 - Registration:**
- [ ] Usuario puede registrarse con email, nombre, teléfono, contraseña
- [ ] Email de verificación enviado con código de 6 dígitos
- [ ] Código expira en 15 minutos
- [ ] Usuario puede reenviar código (60s cooldown)
- [ ] Al verificar, status cambia de UNVERIFIED a ACTIVE
- [ ] Validaciones en tiempo real (email único, password strength)

**Story 2.2 - Login:**
- [ ] Usuario puede hacer login con email/password
- [ ] JWT access token (24h) + refresh token (30d)
- [ ] "Remember me" checkbox funciona
- [ ] Después de 5 intentos fallidos, cuenta bloqueada 15 min
- [ ] Auto-refresh de JWT cuando <1h restante
- [ ] Timeout de inactividad (30 min) con modal de warning

**Story 2.3 - Password Recovery:**
- [ ] Usuario puede solicitar recovery link por email
- [ ] Link expira en 1 hora
- [ ] Password reset form con strength meter
- [ ] Al resetear, todas las sesiones se invalidan
- [ ] Redirect a login después de success

**Story 2.4 - Dashboard:**
- [ ] Greeting personalizado con nombre del usuario
- [ ] 3 quick action cards (Solicitar cita, Mis citas, Mi perfil)
- [ ] Próximas 3 citas confirmadas
- [ ] Empty state si no hay citas
- [ ] Header con logo, notifications, avatar menu
- [ ] Mobile: bottom navigation bar

---

## 🧪 Plan de Testing

### Unit Tests
- [ ] VerificationCodeService: generate, validate, expire
- [ ] PasswordResetService: generate token, validate, use
- [ ] EmailService: send verification, send recovery
- [ ] UserService: CRUD operations

### Integration Tests
- [ ] Registration + verification flow
- [ ] Login + session management
- [ ] Password recovery flow
- [ ] Dashboard data loading

### E2E Tests (Manual primero)
- [ ] Complete onboarding journey
- [ ] Password recovery journey
- [ ] Login with various scenarios

---

## 📦 Dependencias Nuevas

### Backend
```xml
<!-- Ya existe en auth-service -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

### Frontend
```json
// React - ninguna nueva requerida
// Ya tenemos: Material-UI, Redux, Router, Axios
```

---

## ⏱️ Estimación Total

| Story | Estimado | Componentes |
|-------|----------|-------------|
| 2.1 | 3-4h | Backend verification + Email + Frontend page |
| 2.2 | 2-3h | Session management + Timeout modal |
| 2.3 | 2-3h | Reset tokens + Email + Frontend pages |
| 2.4 | 3-4h | Dashboard layout + API integration |
| **Total** | **10-14h** | **Epic completo** |

---

## 🚀 Orden de Implementación

1. **MailHog Setup** (15 min)
   - Añadir a docker-compose
   - Configurar Spring Mail
   - Test email sending

2. **Story 2.1 - Email Verification** (3-4h)
   - Backend: Verification code system
   - Email service integration
   - Frontend: Verification page
   - Testing

3. **Story 2.2 - Login Improvements** (2-3h)
   - Frontend: Session timeout modal
   - Testing: Lockout scenarios

4. **Story 2.3 - Password Recovery** (2-3h)
   - Backend: Reset tokens
   - Frontend: Recovery pages
   - Testing

5. **Story 2.4 - Dashboard** (3-4h)
   - User Service básico
   - Frontend: Dashboard layout
   - Testing

---

## 📝 Notas Técnicas

### Security Considerations
- ✅ Verification codes: 6 dígitos numéricos (1M combinaciones)
- ✅ Rate limiting: Max 3 intentos de verificación
- ✅ Códigos expiran en 15 minutos
- ✅ Resend code: Cooldown de 60 segundos
- ✅ Password reset tokens: UUID (imposible de adivinar)
- ✅ Reset tokens: 1 hora de validez

### UX Considerations
- ✅ Auto-advance en inputs de código (6 dígitos)
- ✅ Password strength meter visual
- ✅ Loading states en todos los forms
- ✅ Error messages claros y en español
- ✅ Success animations (confetti opcional)

### Performance
- ✅ Email sending asíncrono (no bloquear registro)
- ✅ Dashboard: Load con skeleton screens
- ✅ Auto-refresh JWT: Silent, no interrumpe UX

---

*Documento creado: 24 de Noviembre 2025*  
*Última actualización: 24/11/2025 14:30 CET*

