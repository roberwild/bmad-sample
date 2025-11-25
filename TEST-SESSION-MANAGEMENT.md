# 🧪 Testing Guide: Login & Session Management (Story 2.2)

**Fecha**: 24 de Noviembre 2025  
**Status**: ✅ Completo

---

## 🎯 Objetivo

Probar el flujo completo de login y gestión de sesiones:
- Session timeout modal (30 min inactivity)
- Remember me functionality (localStorage vs sessionStorage)
- Account lockout (5 failed attempts → 15min block)
- JWT auto-refresh (when token < 1h remaining)

---

## 📋 Pre-requisitos

✅ Todos los servicios corriendo:

```powershell
# 1. Infrastructure
docker-compose up -d

# 2. Auth Service
.\start-auth-service.ps1

# 3. React App
cd web-app
npm run dev
```

**URLs**:
- React App: http://localhost:5173
- Auth Service: http://localhost:8081

---

## 🧪 Test 1: Session Timeout Modal

### Objetivo
Verificar que después de 30 minutos de inactividad, aparezca modal de warning y luego auto-logout.

### Nota
Para testing manual, el timeout está configurado a 30 minutos, pero puedes modificarlo temporalmente en `SessionTimeoutModal.tsx` para acelerar las pruebas:

```typescript
// Para testing rápido, cambiar temporalmente:
timeout={2 * 60 * 1000}  // 2 minutos en lugar de 30
warningPeriod={30 * 1000} // 30 segundos en lugar de 1 minuto
```

### Pasos

1. **Login**: Inicia sesión en http://localhost:5173/login
2. **Ir a Dashboard**: Deberías estar en `/dashboard`
3. **Esperar sin actividad**:
   - Con configuración real: 30 minutos
   - Con configuración de testing: 2 minutos

**Expected Result**:
- ✅ Después de 30min (o 2min en testing): Modal aparece
- ✅ Modal muestra: "⏰ Sesión a punto de expirar"
- ✅ Countdown de 60 segundos (o 30s en testing)
- ✅ Progress bar se reduce
- ✅ Si no hay acción: Auto-logout
- ✅ Redirect a `/login` con mensaje: "Tu sesión ha expirado por inactividad"

### Test 1.1: Botón "Continuar"

1. Cuando aparezca modal
2. Click "Continuar"

**Expected**:
- ✅ Modal se cierra
- ✅ Sesión se mantiene activa
- ✅ Timer se reinicia
- ✅ Usuario sigue en dashboard

### Test 1.2: Botón "Cerrar Sesión"

1. Cuando aparezca modal
2. Click "Cerrar Sesión"

**Expected**:
- ✅ Logout inmediato
- ✅ Redirect a `/login`
- ✅ Tokens eliminados

### Test 1.3: Actividad del Usuario

1. Durante los 30 minutos, hacer click, scroll, o escribir
2. El timer debería reiniciarse con cada actividad

**Expected**:
- ✅ Modal no aparece si hay actividad
- ✅ Timer se reinicia en cada interacción

---

## 🧪 Test 2: Remember Me Functionality

### Objetivo
Verificar que "Remember Me" determina si los tokens persisten después de cerrar el navegador.

### Test 2.1: Remember Me = Checked (True)

1. **Login** con "Recordarme" ✅ checked
2. **Verificar localStorage**:
   ```javascript
   // En DevTools Console:
   localStorage.getItem('accessToken')  // Debería existir
   localStorage.getItem('refreshToken') // Debería existir
   localStorage.getItem('rememberMe')   // 'true'
   ```
3. **Cerrar navegador completamente**
4. **Reabrir navegador** → Ir a http://localhost:5173

**Expected**:
- ✅ Usuario sigue autenticado
- ✅ Redirect automático a `/dashboard`
- ✅ Tokens persisten en localStorage

### Test 2.2: Remember Me = Unchecked (False)

1. **Logout** si estás logueado
2. **Login** con "Recordarme" ☐ **unchecked**
3. **Verificar sessionStorage**:
   ```javascript
   // En DevTools Console:
   sessionStorage.getItem('accessToken')  // Debería existir
   sessionStorage.getItem('refreshToken') // Debería existir
   sessionStorage.getItem('rememberMe')   // 'false'
   
   localStorage.getItem('accessToken')    // null
   ```
4. **Cerrar tab/navegador**
5. **Reabrir navegador** → Ir a http://localhost:5173

**Expected**:
- ✅ Usuario NO está autenticado
- ✅ Redirect a `/login`
- ✅ sessionStorage vacío (se limpia al cerrar navegador)

### Test 2.3: Cambiar de Remember Me

1. Login con Remember Me = true
2. Verificar localStorage tiene tokens
3. Logout
4. Login con Remember Me = false
5. Verificar:
   ```javascript
   sessionStorage.getItem('accessToken')  // Existe
   localStorage.getItem('accessToken')    // null (limpiado)
   ```

**Expected**:
- ✅ Tokens se mueven de localStorage → sessionStorage
- ✅ localStorage limpio
- ✅ sessionStorage tiene tokens

---

## 🧪 Test 3: Account Lockout (5 Failed Attempts)

### Objetivo
Verificar que después de 5 intentos fallidos de login, la cuenta se bloquea por 15 minutos.

### Pasos

1. **Crear usuario de prueba** (o usar uno existente):
   - Email: `test.lockout@example.com`
   - Password: `CorrectPassword123`

2. **Intentar login con password incorrecta** (5 veces):
   - Email: `test.lockout@example.com`
   - Password: `WrongPassword` ❌

**Intento 1-4**:
- ✅ Error: "Email o contraseña incorrectos"
- ✅ Puede intentar de nuevo

**Intento 5**:
- ✅ Error: "Cuenta bloqueada por 15 minutos"
- ✅ Backend registra lockout

3. **Intentar login con password CORRECTA** (después del 5to intento fallido):
   - Email: `test.lockout@example.com`
   - Password: `CorrectPassword123` ✅

**Expected**:
- ❌ Login rechazado
- ✅ Error: "Cuenta bloqueada por 15 minutos"

4. **Esperar 15 minutos** (o modificar DB para testing rápido):
   ```sql
   -- En Adminer (http://localhost:8090)
   UPDATE dental_booking_users.users 
   SET locked_until = NULL 
   WHERE email = 'test.lockout@example.com';
   ```

5. **Intentar login nuevamente con password correcta**

**Expected**:
- ✅ Login exitoso
- ✅ failed_login_attempts reset a 0

---

## 🧪 Test 4: JWT Auto-Refresh

### Objetivo
Verificar que el JWT access token se renueva automáticamente cuando está próximo a expirar.

### Configuración Actual
- Access Token: 24 horas (no expira rápido para testing normal)
- Refresh Token: 30 días

### Test Manual

1. **Login** como usuario normal
2. **Abrir DevTools → Console**
3. **Revisar token expiration**:
   ```javascript
   // Decode JWT (sin verificar signature)
   const token = localStorage.getItem('accessToken');
   const payload = JSON.parse(atob(token.split('.')[1]));
   console.log('Expires:', new Date(payload.exp * 1000));
   ```

4. **Modificar token manualmente para que expire pronto** (para testing):
   - Opción A: Modificar backend para JWT de 5 minutos
   - Opción B: Esperar cerca de 24h (no práctico)

5. **Hacer request a API** (ej: ir a Dashboard, hacer refresh)

**Expected (cuando token < 1h restante)**:
- ✅ Request inicial falla con 401
- ✅ Auto-refresh se ejecuta
- ✅ Nuevo accessToken obtenido
- ✅ Request original se reintenta con nuevo token
- ✅ Usuario no nota nada (seamless)

### Verificación en DevTools

```javascript
// Ver logs en Console durante auto-refresh:
// [API Error] GET /some-endpoint { status: 401 }
// [API Request] POST /auth/refresh
// [API Response] POST /auth/refresh { accessToken: "...", refreshToken: "..." }
// [API Request] GET /some-endpoint (retry)
// [API Response] GET /some-endpoint { data: "..." }
```

---

## 🧪 Test 5: Multiple Tabs Synchronization

### Objetivo
Verificar comportamiento cuando usuario está en múltiples tabs.

### Pasos

1. **Login** en Tab 1
2. **Abrir Tab 2** → http://localhost:5173
3. **Tab 2** debería estar autenticado automáticamente

**Expected**:
- ✅ Ambos tabs comparten mismo token (localStorage)
- ✅ Tab 2 puede navegar sin problema

4. **En Tab 1**: Hacer logout

**Expected**:
- ✅ Tab 1 redirige a `/login`
- ⚠️ Tab 2 sigue mostrando dashboard (hasta next API call)
  - Al hacer request, verá 401 y redirigirá a login

---

## 📊 Checklist de Aceptación

### Session Timeout
- [ ] Modal aparece después de 30 min inactivity
- [ ] Countdown funciona (60s)
- [ ] Progress bar visual
- [ ] Botón "Continuar" reinicia timer
- [ ] Botón "Cerrar Sesión" hace logout
- [ ] Auto-logout si countdown llega a 0
- [ ] Mensaje en login: "Sesión expirada"
- [ ] Actividad del usuario reinicia timer

### Remember Me
- [ ] Remember Me = true → tokens en localStorage
- [ ] Remember Me = false → tokens en sessionStorage
- [ ] localStorage persiste después de cerrar navegador
- [ ] sessionStorage se limpia al cerrar navegador
- [ ] Cambiar Remember Me mueve tokens correctamente

### Account Lockout
- [ ] 5 intentos fallidos bloquean cuenta
- [ ] Error message claro: "Cuenta bloqueada por 15 minutos"
- [ ] Lockout persiste incluso con password correcta
- [ ] Después de 15 min, cuenta se desbloquea
- [ ] Failed attempts se resetean después de login exitoso
- [ ] Backend registra lockout en logs

### JWT Auto-Refresh
- [ ] Token se renueva automáticamente en 401
- [ ] Request original se reintenta después de refresh
- [ ] Nuevo accessToken + refreshToken guardados
- [ ] Usuario no ve interrupciones
- [ ] Si refresh falla → logout + redirect

---

## 🐛 Troubleshooting

### Modal no aparece
**Solución**: Verificar que estás autenticado y en ruta protegida.
```javascript
// DevTools Console:
localStorage.getItem('accessToken') // Debe existir
```

### Remember Me no funciona
**Solución**: Verificar storage en DevTools:
```javascript
// Application Tab → Storage
localStorage  // Si Remember Me = true
sessionStorage  // Si Remember Me = false
```

### Account Lockout no funciona
**Verificar backend logs**:
```
WARN: Account locked for user: test@example.com after 5 failed attempts
```

**Resetear lockout en DB**:
```sql
UPDATE dental_booking_users.users 
SET locked_until = NULL, failed_login_attempts = 0 
WHERE email = 'test@example.com';
```

---

## ✅ Success Criteria

**Story 2.2 es COMPLETA cuando**:
✅ Todos los tests manuales pasan  
✅ Session timeout funciona correctamente  
✅ Remember Me persiste/no persiste apropiadamente  
✅ Account lockout bloquea después de 5 intentos  
✅ JWT auto-refresh seamless  
✅ No console errors  

---

## 📸 Screenshots Esperados

### Session Timeout Modal
```
┌──────────────────────────────────────────┐
│    ⏰ Sesión a punto de expirar         │
│                                          │
│ Tu sesión expirará por inactividad en:  │
│                                          │
│              42s                         │
│                                          │
│ ▓▓▓▓▓▓▓▓▓▓▓░░░░░░░░░░  70%             │
│                                          │
│ Por seguridad, cerramos tu sesión       │
│ después de 30 minutos de inactividad.   │
│                                          │
│  [Cerrar Sesión]  [Continuar]           │
└──────────────────────────────────────────┘
```

### Account Lockout Error
```
┌──────────────────────────────────────────┐
│            DentalBooking                 │
│        Inicia sesión en tu cuenta        │
│                                          │
│  ❌ Cuenta bloqueada por 15 minutos     │
│                                          │
│  [Email] test@example.com                │
│  [Password] ********                     │
│  ✅ Recordarme                           │
│                                          │
│  [Iniciar Sesión]                        │
│                                          │
│  ¿Olvidaste tu contraseña?               │
└──────────────────────────────────────────┘
```

---

**Happy Testing! 🧪**

*Guía creada: 24 de Noviembre 2025*  
*Última actualización: 24/11/2025 17:00 CET*

