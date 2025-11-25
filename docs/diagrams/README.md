# 📊 Diagramas de Secuencia UML - DentalBooking

Diagramas de secuencia que ilustran la comunicación entre microservicios para cada caso de uso del sistema DentalBooking.

**Fecha de generación:** 2025-11-24  
**Arquitectura:** 8 microservicios + API Gateway  
**Formato:** PNG (1920x1080, fondo transparente)

---

## 📁 Archivos Disponibles

### 1. Registro de Paciente
**Archivo:** `01-registro-paciente.png`  
**Descripción:** Flujo completo de registro de un nuevo paciente en el sistema.

**Microservicios involucrados:**
- API Gateway (8080)
- Auth Service (8081) - Principal
- User Service (8082)
- Notification Service (8085)
- Audit Service (8088)

**Eventos RabbitMQ:**
- `UserRegistered` → Notification, Audit

**Características:**
- Validación de email único
- Hash de contraseña con BCrypt (cost 12)
- Generación de JWT tokens (access 24h + refresh 30d)
- Envío de código de verificación por email (6 dígitos, expira en 15 min)
- Auditoría completa del registro

---

### 2. Login de Usuario
**Archivo:** `02-login-usuario.png`  
**Descripción:** Autenticación de usuario con manejo de intentos fallidos y bloqueo de cuenta.

**Microservicios involucrados:**
- API Gateway (8080)
- Auth Service (8081) - Principal
- Audit Service (8088)

**Eventos RabbitMQ:**
- `LoginSuccess` → Audit
- `LoginFailed` → Audit

**Características:**
- Verificación de contraseña con BCrypt
- Rate limiting: 5 intentos fallidos → bloqueo de 15 minutos
- Validación de status de cuenta (ACTIVE vs UNVERIFIED)
- Opción "Remember me" (guarda refresh token 30 días)
- Auditoría de intentos de login exitosos y fallidos

---

### 3. Solicitar Cita
**Archivo:** `03-solicitar-cita.png`  
**Descripción:** Proceso en 2 pasos: ver disponibilidad en tiempo real + crear solicitud de cita.

**Microservicios involucrados:**
- API Gateway (8080)
- Calendar Service (8084)
- Appointment Service (8083) - Principal
- Notification Service (8085)
- Audit Service (8088)
- Redis (cache + locks)

**Eventos RabbitMQ:**
- `AppointmentRequested` → Notification, Audit

**Características:**
- Cache de disponibilidad en Redis (TTL: 60s)
- Lock optimista con Redis (prevenir double-booking)
- Transacción ACID para actualizar slot
- SELECT FOR UPDATE en PostgreSQL
- Confirmación por email al paciente
- Invalidación de cache tras creación

---

### 4. Validación de Cita por Admin
**Archivo:** `04-validacion-cita-admin.png`  
**Descripción:** Personal administrativo valida solicitudes pendientes y confirma citas.

**Microservicios involucrados:**
- API Gateway (8080)
- Admin Service (8086) - Portal
- Appointment Service (8083) - Principal
- Calendar Service (8084)
- Notification Service (8085)
- Audit Service (8088)
- AWS SNS (SMS)

**Eventos RabbitMQ:**
- `AppointmentConfirmed` → Notification (SMS + Email), Calendar, Audit

**Características:**
- Validación de rol (ADMIN o STAFF)
- Procesamiento en modo batch (lista de pendientes)
- Confirmación vía SMS y email al paciente
- Actualización de slot a BOOKED
- Invalidación de cache del calendario
- Auditoría con ID del admin que confirmó

---

### 5. Recordatorio SMS Automático (24h antes)
**Archivo:** `05-recordatorio-sms.png`  
**Descripción:** Job automático que envía recordatorios SMS 24 horas antes de cada cita.

**Microservicios involucrados:**
- Appointment Service (8083) - Cron Job
- Notification Service (8085) - Principal
- Audit Service (8088)
- AWS SNS (SMS)

**Eventos RabbitMQ:**
- `ReminderScheduled` → Notification
- `ReminderSent` / `ReminderFailed` → Audit

**Características:**
- Job programado: ejecuta cada hora (@Scheduled)
- Selecciona citas entre NOW() + 23h y NOW() + 25h
- Marca reminder_sent = TRUE para evitar duplicados
- Manejo de errores y retry logic con exponential backoff
- Logging de SMS enviados/fallidos
- Auditoría completa de recordatorios

---

### 6. Verificación de Email
**Archivo:** `06-verificacion-email.png`  
**Descripción:** Usuario ingresa código de 6 dígitos recibido por email para activar su cuenta.

**Microservicios involucrados:**
- API Gateway (8080)
- Auth Service (8081) - Principal
- User Service (8082)
- Audit Service (8088)

**Eventos RabbitMQ:**
- `EmailVerified` → User Service, Audit

**Características:**
- Validación de código (6 dígitos, expira en 15 min, uso único)
- Cambio de status: UNVERIFIED → ACTIVE
- Marcado de código como usado (prevents reuse)
- Actualización de cache de perfil de usuario
- Auditoría del evento de verificación

---

### 7. Refresh Token (Renovar Access Token)
**Archivo:** `07-refresh-token.png`  
**Descripción:** Renovación automática del access token cuando expira (24h).

**Microservicios involucrados:**
- API Gateway (8080)
- Auth Service (8081) - Principal
- Audit Service (8088)

**Eventos RabbitMQ:**
- `TokenRefreshed` → Audit

**Características:**
- Triggered automáticamente por el frontend al recibir 401
- Refresh token de un solo uso (revocado tras uso)
- Generación de nuevo par de tokens (access + refresh)
- Retry automático de request fallido tras renovación
- Redirect a login si refresh token es inválido
- Auditoría de renovaciones de token

---

### 8. Recuperación de Contraseña
**Archivo:** `08-recuperacion-password.png`  
**Descripción:** Proceso en 2 pasos: solicitar reset + ingresar nueva contraseña.

**Microservicios involucrados:**
- API Gateway (8080)
- Auth Service (8081) - Principal
- Notification Service (8085)
- Audit Service (8088)
- MailHog (Email testing)

**Eventos RabbitMQ:**
- `PasswordResetRequested` → Notification, Audit
- `PasswordReset` → Notification, Audit

**Características:**
- Token UUID con expiración de 1 hora
- No revela si email existe (seguridad)
- Envío de link de reset por email
- Hash de nueva contraseña con BCrypt
- Revocación de todas las sesiones activas (refresh tokens)
- Email de confirmación tras cambio
- Auditoría completa del proceso

---

### 9. Actualizar Perfil de Usuario
**Archivo:** `09-actualizar-perfil.png`  
**Descripción:** Usuario modifica sus datos personales y preferencias de notificación.

**Microservicios involucrados:**
- API Gateway (8080)
- User Service (8082) - Principal
- Audit Service (8088)

**Eventos RabbitMQ:**
- `UserProfileUpdated` → Audit

**Características:**
- Validación de JWT para identificar usuario
- Actualización de datos personales (teléfono, nombre, etc.)
- Actualización de preferencias de notificación (SMS, email, push)
- Auditoría con valores BEFORE y AFTER en formato JSONB
- Tracking de quién hizo el cambio (usuario mismo u admin)

---

### 10. Ejercer Derecho GDPR (Eliminar Datos)
**Archivo:** `10-gdpr-eliminacion.png`  
**Descripción:** Usuario solicita eliminación completa de su cuenta (derecho GDPR).

**Microservicios involucrados:**
- API Gateway (8080)
- User Service (8082) - Coordinador
- Appointment Service (8083)
- Notification Service (8085)
- Audit Service (8088)

**Eventos RabbitMQ:**
- `UserDeletionRequested` → Todos los servicios
- `UserDeleted` → Audit

**Características:**
- Confirmación GDPR (doble confirmación)
- Eliminación en cascada en todos los microservicios
- Appointment requests: eliminación completa
- Appointments: anonimización (user_id = NULL, mantener stats)
- Push tokens y notification logs: eliminación completa
- Refresh tokens y verification codes: eliminación completa
- Auditoría con ID anonimizado (hash del email original)
- Clear de tokens en frontend y redirect

---

## 📋 Resumen de Comunicación entre Microservicios

### Comunicación Síncrona (HTTP/REST)
```
Gateway → Auth Service      (login, registro, tokens)
Gateway → User Service      (perfiles, GDPR)
Gateway → Appointment       (CRUD citas)
Gateway → Calendar          (disponibilidad)
Gateway → Admin             (operaciones admin)
Admin → Appointment         (validación interna)
Appointment → Calendar      (actualizar slots)
```

### Comunicación Asíncrona (RabbitMQ Events)
```
UserRegistered         → Notification, Audit
EmailVerified          → User Service, Audit
LoginSuccess/Failed    → Audit
AppointmentRequested   → Notification, Audit
AppointmentConfirmed   → Notification, Calendar, Audit
ReminderScheduled      → Notification
ReminderSent/Failed    → Audit
TokenRefreshed         → Audit
PasswordResetRequested → Notification, Audit
PasswordReset          → Notification, Audit
UserProfileUpdated     → Audit
UserDeletionRequested  → Todos los servicios
UserDeleted            → Audit
```

### Uso de Redis
```
Cache de disponibilidad (Calendar Service, TTL: 60s)
Locks optimistas        (Appointment Service, prevenir double-booking)
Rate limiting           (Gateway Service)
WebSocket Pub/Sub       (Para actualizaciones en tiempo real del calendario)
```

---

## 🎨 Cómo Usar Estos Diagramas

### Para Presentaciones en Teams
1. **Descarga los PNG** desde esta carpeta
2. **Inserta en PowerPoint/Google Slides** con fondo blanco o gris claro
3. Los diagramas tienen fondo transparente, se adaptan a cualquier tema
4. Resolución: 1920x1080 (Full HD), se ven nítidos en proyector

### Para Documentación Técnica
1. **Referencia en documentos Word/Confluence**
2. Cada diagrama documenta un caso de uso completo
3. Incluye nombres de servicios, puertos, y eventos RabbitMQ

### Para Onboarding de Desarrolladores
1. Muestra cómo se comunican los microservicios
2. Explica el flujo de datos end-to-end
3. Identifica dependencias y puntos de integración

---

## 🔄 Regenerar Diagramas

Si necesitas actualizar los diagramas:

```powershell
# 1. Edita los archivos .mmd con tu editor favorito
# 2. Regenera los PNG:
cd docs/diagrams
Get-ChildItem -Filter "*.mmd" | ForEach-Object {
    mmdc -i $_.Name -o "$($_.BaseName).png" -w 1920 -H 1080 -b transparent
}
```

---

## 📦 Archivos en Esta Carpeta

```
docs/diagrams/
├── README.md                          # Este archivo
├── puppeteer-config.json              # Config para mermaid-cli
│
├── 01-registro-paciente.mmd           # Código fuente Mermaid
├── 01-registro-paciente.png           # Diagrama PNG (103 KB)
│
├── 02-login-usuario.mmd
├── 02-login-usuario.png               # (247 KB)
│
├── 03-solicitar-cita.mmd
├── 03-solicitar-cita.png              # (248 KB)
│
├── 04-validacion-cita-admin.mmd
├── 04-validacion-cita-admin.png       # (195 KB)
│
├── 05-recordatorio-sms.mmd
├── 05-recordatorio-sms.png            # (196 KB)
│
├── 06-verificacion-email.mmd
├── 06-verificacion-email.png          # (181 KB)
│
├── 07-refresh-token.mmd
├── 07-refresh-token.png               # (155 KB)
│
├── 08-recuperacion-password.mmd
├── 08-recuperacion-password.png       # (248 KB)
│
├── 09-actualizar-perfil.mmd
├── 09-actualizar-perfil.png           # (108 KB)
│
├── 10-gdpr-eliminacion.mmd
└── 10-gdpr-eliminacion.png            # (177 KB)
```

**Total:** 10 diagramas en PNG (tamaño promedio: ~186 KB)

---

## 🏗️ Arquitectura del Sistema

**Microservicios Backend:**
- Auth Service (8081) - OAuth 2.0 + JWT
- User Service (8082) - Gestión de usuarios
- Appointment Service (8083) - Gestión de citas
- Calendar Service (8084) - Disponibilidad
- Notification Service (8085) - SMS + Email + Push
- Admin Service (8086) - Portal administrativo
- Audit Service (8088) - Auditoría inmutable
- Gateway Service (8080) - API Gateway

**Infraestructura:**
- PostgreSQL 15 (Base de datos)
- RabbitMQ 3 (Message broker)
- Redis 7 (Cache + Locks)
- AWS SNS (SMS)
- Firebase (Push notifications)

---

**Generado:** 2025-11-24  
**Herramienta:** Mermaid CLI v11.12.0  
**Proyecto:** DentalBooking MVP


