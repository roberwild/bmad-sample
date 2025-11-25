# 🧪 Guía de Testing - DentalBooking

**Fecha**: 24 de Noviembre 2025  
**Versión**: 1.0  

---

## 🚀 PASO 1: INICIAR INFRAESTRUCTURA

### 1.1 Docker Compose (PostgreSQL, Redis, RabbitMQ, MailHog)

```powershell
# En la raíz del proyecto
docker-compose up -d

# Verificar que todos los contenedores estén corriendo
docker-compose ps
```

**Servicios esperados**:
- ✅ dental_postgres (5432)
- ✅ dental_redis (6379)
- ✅ dental_rabbitmq (5672, 15672)
- ✅ dental_mailhog (1025, 8025)
- ✅ dental_adminer (8090)

**Esperar 10 segundos** para que PostgreSQL inicialice la base de datos.

---

## 🔧 PASO 2: INICIAR MICROSERVICIOS

### 2.1 Auth Service (Puerto 8081)

**Terminal 1**:
```powershell
.\start-auth-service.ps1
```

Espera a ver: **"🔐 Auth Service started on port 8081"**

---

### 2.2 Gateway Service (Puerto 8080)

**Terminal 2**:
```powershell
.\start-gateway-service.ps1
```

Espera a ver: **"🌐 Gateway Service started on port 8080"**

---

### 2.3 Calendar Service (Puerto 8084)

**Terminal 3**:
```powershell
.\start-calendar-service.ps1
```

Espera a ver: **"📅 Calendar Service started on port 8084"**

---

### 2.4 Appointment Service (Puerto 8083)

**Terminal 4**:
```powershell
.\start-appointment-service.ps1
```

Espera a ver: **"📅 Appointment Service started on port 8083"**

---

### 2.5 React Frontend (Puerto 5173)

**Terminal 5**:
```powershell
cd web-app
npm run dev
```

Espera a ver: **"Local: http://localhost:5173/"**

---

## ✅ PASO 3: VERIFICAR QUE TODO FUNCIONA

### 3.1 Health Checks (PowerShell)

```powershell
# Auth Service
curl http://localhost:8081/api/v1/auth/validate

# Calendar Service
curl http://localhost:8084/api/v1/calendar/health

# Appointment Service
curl http://localhost:8083/api/v1/appointments/health

# Gateway
curl http://localhost:8080/actuator/health
```

Todos deben responder con **HTTP 200**.

---

## 🧪 PASO 4: TESTING MANUAL - FLUJO COMPLETO

### 4.1 Registro de Usuario

1. **Abre el navegador**: http://localhost:5173
2. Click en **"Registrarse"**
3. Completa el formulario:
   ```
   Nombre completo: Juan Pérez
   Email: juan.perez@test.com
   Teléfono: +34612345678
   Contraseña: Test1234!
   Confirmar contraseña: Test1234!
   ✅ Acepto GDPR
   ```
4. Click **"Registrarse"**

**Resultado esperado**: Redirección a `/verify-email`

---

### 4.2 Verificación de Email

1. **Abre MailHog**: http://localhost:8025
2. Verás un email con asunto **"Verifica tu email para Clínica Dental"**
3. Copia el código de 6 dígitos del email
4. En la app, pega el código en los 6 campos
5. Click **"Verificar Email"**

**Resultado esperado**: 
- ✅ "Email verificado exitosamente"
- Redirección a `/dashboard`

---

### 4.3 Dashboard

Verás:
- ✅ Saludo personalizado: "Hola, Juan 👋"
- ✅ 3 Quick Action Cards:
  - 🔵 Solicitar Cita
  - 🟢 Mis Citas
  - ⚫ Mi Perfil
- ✅ Sección "Próximas Citas" (vacía por ahora)

---

### 4.4 Ver Disponibilidad

1. Click en **"Solicitar Cita"** (card azul)
2. Serás redirigido a `/availability`

**Verás**:
- ✅ Calendario semanal con slots disponibles
- ✅ Filtro de dentistas (Todos / Dr. García / Dra. López / Dr. Martínez)
- ✅ Navegación por semanas (Anterior / Hoy / Siguiente)
- ✅ Toggle Week/Day view
- ✅ Slots en color verde (disponibles)

**Pruebas**:
- Cambia el filtro a "Dr. García" → Los slots se actualizan
- Click "Siguiente" → Carga próxima semana
- Click "Hoy" → Vuelve a la semana actual

---

### 4.5 Seleccionar Slot

1. Click en cualquier slot verde (ej: "10:00")
2. El slot se resalta con borde azul
3. Aparece un **FAB** (botón flotante) en la esquina inferior derecha
4. Click en **"Solicitar esta cita"**

**Resultado esperado**: Redirección a `/request?slotId=xxx`

---

### 4.6 Solicitar Cita

Verás:
- ✅ Card azul con información del slot seleccionado
- ✅ Fecha, hora, dentista
- ✅ Campo "Motivo de la consulta" (opcional)
- ✅ Checkbox "Confirmo que asistiré"

**Pasos**:
1. Escribe un motivo: "Revisión general"
2. Marca el checkbox ✅
3. Click **"Enviar solicitud"**

**Resultado esperado**:
- ✅ Pantalla de éxito con 🎉
- ✅ "¡Solicitud enviada con éxito!"
- ✅ Resumen de la cita con badge "Pendiente de validación"

---

### 4.7 Ver Mis Citas

1. Click en **"Ver mis citas"**
2. Serás redirigido a `/appointments`

**Verás**:
- ✅ Tab "Pendientes (1)"
- ✅ Card con tu solicitud:
  - Badge amarillo "Pendiente de validación"
  - Fecha y hora
  - Nombre del dentista
  - Motivo: "Revisión general"
  - "Solicitada hace X minutos"

**Pruebas**:
- Click en tab "Confirmadas" → Vacío (empty state)
- Click en tab "Canceladas" → Vacío
- Vuelve a "Pendientes" → Tu solicitud sigue ahí

---

### 4.8 Probar Session Management

1. **Opción A - Session Timeout**:
   - Espera 30 minutos sin tocar nada
   - Aparecerá modal: "Sesión a punto de expirar"
   - Countdown de 60 segundos
   - Click "Continuar Sesión" → Modal desaparece

2. **Opción B - Logout Manual**:
   - Click en tu avatar (esquina superior derecha)
   - Click "Cerrar Sesión"
   - Serás redirigido a `/login`

---

### 4.9 Login

1. En `/login`, ingresa:
   ```
   Email: juan.perez@test.com
   Contraseña: Test1234!
   ✅ Recordarme
   ```
2. Click **"Iniciar sesión"**

**Resultado esperado**: Redirección a `/dashboard`

---

### 4.10 Probar Password Recovery

1. Logout (si estás logueado)
2. En `/login`, click **"¿Olvidaste tu contraseña?"**
3. Ingresa: `juan.perez@test.com`
4. Click **"Enviar Enlace de Recuperación"**

**Resultado esperado**: 
- ✅ "Si el email existe, recibirás un enlace..."

5. **Abre MailHog**: http://localhost:8025
6. Verás email: "Recupera tu contraseña - Clínica Dental"
7. Copia el enlace (último párrafo del email)
8. Pégalo en el navegador
9. Ingresa nueva contraseña:
   ```
   Nueva contraseña: NewTest1234!
   Confirmar: NewTest1234!
   ```
10. Click **"Restablecer Contraseña"**

**Resultado esperado**:
- ✅ "Contraseña restablecida exitosamente"
- Redirección a `/login`

11. Login con nueva contraseña: `NewTest1234!`

---

## 🔍 PASO 5: INSPECCIONAR BASE DE DATOS

### Usando Adminer (GUI)

1. **Abre Adminer**: http://localhost:8090
2. Login:
   ```
   Sistema: PostgreSQL
   Servidor: dental_postgres
   Usuario: dental_user
   Contraseña: dental_password
   Base de datos: dental_booking
   ```

### Tablas a revisar:

**dental_booking_users.users**:
- Tu usuario registrado con status='ACTIVE'

**dental_booking_users.email_verification_codes**:
- Código de verificación usado

**dental_booking_users.dentists**:
- 3 dentistas: García, López, Martínez

**dental_booking_appointments.availability_slots**:
- ~450 slots generados para próximos 30 días
- El slot que solicitaste tiene status='in_process'

**dental_booking_appointments.appointment_requests**:
- Tu solicitud con status='pending'

---

## 📧 PASO 6: VERIFICAR EMAILS (MailHog)

1. **Abre MailHog**: http://localhost:8025
2. Verás todos los emails enviados:
   - Email de verificación (6 dígitos)
   - Email de recuperación de contraseña (enlace)

---

## 🎯 PASO 7: TESTING AVANZADO

### 7.1 Múltiples Usuarios

Registra otro usuario:
```
Email: maria.lopez@test.com
Contraseña: Test1234!
```

Verifica que:
- ✅ Ambos usuarios pueden ver el mismo calendario
- ✅ Si un usuario solicita un slot, el otro NO puede solicitarlo (optimistic locking)

---

### 7.2 Filtros de Dentista

1. En `/availability`, selecciona "Dr. García"
2. Verás solo slots de Dr. García
3. Selecciona "Dra. López"
4. Los slots cambian

---

### 7.3 Mobile Responsive

1. En el navegador, presiona **F12** (DevTools)
2. Click en el ícono de dispositivo móvil (📱)
3. Selecciona "iPhone 12 Pro"
4. Verás:
   - ✅ Bottom navigation bar
   - ✅ Cards apiladas verticalmente
   - ✅ Hamburger menu
   - ✅ FAB centrado en la parte inferior

---

## ⚡ SHORTCUTS DE TESTING

### Registro Rápido (Bypass Email)

Si quieres saltarte la verificación de email para testing:

**Opción 1 - Verificar manualmente en DB**:
```sql
-- En Adminer o psql
UPDATE dental_booking_users.users 
SET status = 'ACTIVE' 
WHERE email = 'test@test.com';
```

**Opción 2 - Usar admin account** (ya verificado):
```
Email: admin@clinicadental.com
Contraseña: Admin123!
```

---

## 🐛 TROUBLESHOOTING

### Error: "No es posible conectar con el servidor remoto"

**Solución**: Verifica que todos los servicios estén corriendo:
```powershell
# Verifica Docker
docker-compose ps

# Verifica Java services (deberías ver 4 procesos)
Get-Process java
```

---

### Error: "El email ya está registrado"

**Solución**: Usa otro email o elimina el usuario de la DB:
```sql
DELETE FROM dental_booking_users.users WHERE email = 'test@test.com';
```

---

### Error: "Este horario ya no está disponible"

**Solución**: El slot ya fue solicitado por otro usuario. Selecciona otro slot.

---

### Calendar no carga slots

**Solución**: 
1. Verifica Calendar Service: `curl http://localhost:8084/api/v1/calendar/health`
2. Verifica slots en DB:
```sql
SELECT COUNT(*) FROM dental_booking_appointments.availability_slots 
WHERE status = 'available';
```

---

## 📊 MÉTRICAS A VERIFICAR

Durante las pruebas, verifica:

### Performance:
- ✅ Login < 1 segundo
- ✅ Dashboard load < 1 segundo
- ✅ Calendar load < 1 segundo
- ✅ Request submission < 2 segundos

### Funcionalidad:
- ✅ Todos los endpoints responden 200
- ✅ Emails llegan a MailHog
- ✅ Tokens JWT funcionan
- ✅ Rate limiting en Gateway
- ✅ Session timeout a los 30 min

### UX:
- ✅ Skeleton screens durante carga
- ✅ Error messages claros
- ✅ Success confirmations
- ✅ Mobile responsive
- ✅ Navegación intuitiva

---

## 🎯 CHECKLIST COMPLETO

Marca cada item cuando lo pruebes:

### Autenticación
- [ ] Registro de usuario
- [ ] Verificación de email
- [ ] Login exitoso
- [ ] Logout
- [ ] Password recovery
- [ ] Session timeout (30 min)
- [ ] Remember me

### Calendario
- [ ] Ver disponibilidad (30 días)
- [ ] Filtrar por dentista
- [ ] Navegar semanas
- [ ] Toggle Week/Day view
- [ ] Seleccionar slot
- [ ] FAB aparece

### Solicitudes
- [ ] Crear solicitud
- [ ] Ver solicitudes pendientes
- [ ] Ver confirmadas (empty state)
- [ ] Ver canceladas (empty state)
- [ ] Status badges correctos
- [ ] Time ago display

### Dashboard
- [ ] Saludo personalizado
- [ ] Quick action cards
- [ ] Empty state citas
- [ ] Header con avatar
- [ ] Profile menu

### Mobile
- [ ] Bottom navigation
- [ ] Responsive cards
- [ ] FAB centrado
- [ ] Touch-friendly

---

## 🌟 TESTING COMPLETO

**Si todo funciona**:
- ✅ Sistema funcionando end-to-end
- ✅ 4 microservicios activos
- ✅ Frontend completo
- ✅ Base de datos operativa
- ✅ Emails funcionando
- ✅ Ready for production (con ajustes)

---

## 📞 SOPORTE

Si encuentras problemas:
1. Revisa logs en las terminales de cada servicio
2. Verifica Docker: `docker-compose logs`
3. Revisa DB en Adminer
4. Verifica emails en MailHog

---

**¡Disfruta probando DentalBooking!** 🎉

*Última actualización: 24 de Noviembre 2025*

