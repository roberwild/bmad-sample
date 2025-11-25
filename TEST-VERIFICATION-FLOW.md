# 🧪 Testing Guide: Email Verification Flow (Story 2.1)

**Fecha**: 24 de Noviembre 2025  
**Status**: ✅ Backend + Frontend Completo

---

## 🎯 Objetivo

Probar el flujo completo de registro y verificación de email desde el frontend React.

---

## 📋 Pre-requisitos

✅ Todos los servicios deben estar corriendo:

```powershell
# 1. Infrastructure
docker-compose up -d

# 2. Auth Service
.\start-auth-service.ps1

# 3. React App
cd web-app
npm run dev
```

**Verificar servicios**:
- ✅ Auth Service: http://localhost:8081 (respondiendo)
- ✅ React App: http://localhost:5173 (corriendo)
- ✅ MailHog UI: http://localhost:8025 (corriendo)
- ✅ PostgreSQL: puerto 5432 (healthy)

---

## 🧪 Test Manual - Flujo Completo

### Step 1: Registro de Usuario

1. **Abrir navegador**: http://localhost:5173
2. **Ir a Register**: Click en "¿No tienes cuenta? Regístrate"
3. **Llenar formulario**:
   - Nombre completo: `Test User Verification`
   - Email: `test.verification.manual@example.com`
   - Teléfono: `+34612345678`
   - Contraseña: `Password123`
   - ✅ Aceptar GDPR

4. **Submit**: Click en "Registrarse"

**Expected Result**:
- ✅ Registration successful
- ✅ Redirect a `/verify-email`
- ✅ Email mostrado en la página
- ✅ 6 input boxes para código

---

### Step 2: Verificar Email en MailHog

1. **Abrir MailHog UI**: http://localhost:8025
2. **Ver último email**: Debería aparecer email a `test.verification.manual@example.com`
3. **Abrir email**: Click en el email
4. **Copiar código**: El email contiene:
   ```
   Tu código de verificación es:
       
       123456  ← (ejemplo, será diferente)
   
   Este código expirará en 15 minutos.
   ```

**Expected Result**:
- ✅ Email recibido en MailHog
- ✅ De: `noreply@clinicadental.com`
- ✅ Para: `test.verification.manual@example.com`
- ✅ Subject: "Verifica tu cuenta - Clínica Dental"
- ✅ Body contiene código de 6 dígitos

---

### Step 3: Ingresar Código de Verificación

**Opción A: Escribir dígito por dígito**
1. Click en primer input
2. Escribir primer dígito → auto-advance al siguiente
3. Escribir segundo dígito → auto-advance
4. Continuar hasta el 6to dígito
5. Al ingresar 6to dígito → auto-submit

**Opción B: Pegar código completo**
1. Copiar código de 6 dígitos del email
2. Click en primer input
3. Ctrl+V (paste)
4. Código se distribuye en los 6 inputs
5. Auto-submit automático

**Expected Result**:
- ✅ Auto-advance entre inputs funciona
- ✅ Paste distribuye código correctamente
- ✅ Loading spinner durante verificación
- ✅ Success message: "¡Email verificado! Redirigiendo..."
- ✅ Redirect a `/dashboard` después de 2 segundos

---

### Step 4: Verificar en Dashboard

**Expected Result**:
- ✅ Dashboard se carga correctamente
- ✅ Usuario está autenticado
- ✅ Puede navegar normalmente

---

## 🧪 Test de Casos de Error

### Test 4.1: Código Incorrecto

1. Registrar nuevo usuario
2. Ir a `/verify-email`
3. Ingresar código incorrecto: `999999`
4. Click "Verificar Código"

**Expected Result**:
- ❌ Error message: "Código incorrecto. Por favor intenta de nuevo."
- ✅ Inputs se limpian
- ✅ Focus regresa al primer input
- ✅ Puede intentar de nuevo (máx 3 intentos)

---

### Test 4.2: Código Expirado

1. Registrar usuario
2. Esperar 16 minutos (o modificar DB para expirar código)
3. Intentar verificar

**Expected Result**:
- ❌ Error: "Código expirado. Solicita uno nuevo."
- ✅ Puede hacer click en "Reenviar código"

---

### Test 4.3: Reenviar Código

1. Registrar usuario
2. En página de verificación, click "Reenviar código"
3. Verificar countdown de 60 segundos
4. Abrir MailHog y verificar nuevo email

**Expected Result**:
- ✅ Botón deshabilitado durante 60 segundos
- ✅ Texto cambia a "Reenviar código en Xs"
- ✅ Nuevo email recibido en MailHog
- ✅ Nuevo código diferente al anterior
- ✅ Success message temporal

---

### Test 4.4: Máximo de Intentos

1. Registrar usuario
2. Ingresar código incorrecto 3 veces

**Expected Result**:
- ❌ Error: "Máximo de intentos alcanzado. Solicita un nuevo código."
- ✅ Inputs deshabilitados
- ✅ Solo puede hacer "Reenviar código"

---

## 🎨 Test de UI/UX

### Visual Design ✅
- ✅ 6 input boxes bien espaciados
- ✅ Números centrados y grandes (2rem, bold)
- ✅ Responsive en mobile
- ✅ Loading states claros (spinner)
- ✅ Error messages en Alert rojo
- ✅ Success messages en Alert verde

### Interactions ✅
- ✅ Auto-focus en primer input al cargar
- ✅ Auto-advance entre inputs
- ✅ Backspace regresa al input anterior
- ✅ Paste funciona correctamente
- ✅ Solo acepta números (0-9)
- ✅ Máximo 1 dígito por input

### Countdown Timer ✅
- ✅ Muestra segundos restantes
- ✅ Actualiza cada segundo
- ✅ Botón habilitado cuando llega a 0
- ✅ Loading state durante resend

---

## 📊 Test de Integración

### Backend Integration ✅
```
POST /api/v1/auth/register
  → User created (UNVERIFIED)
  → Email sent
  → Tokens returned

POST /api/v1/auth/verify
  Headers: Authorization: Bearer {token}
  Body: { "code": "123456" }
  → Code validated
  → User status: ACTIVE
  → Success response

POST /api/v1/auth/resend-code
  Headers: Authorization: Bearer {token}
  → New code generated
  → Email sent
  → 60s cooldown enforced
```

---

## 🐛 Troubleshooting

### Email no llega a MailHog
**Solución**:
```powershell
# Verificar MailHog
docker-compose ps | Select-String mailhog

# Ver logs de Auth Service
# En terminal donde corre auth-service, buscar:
# "✉️  Verification code sent to: email@example.com"
```

### Código no valida
**Verificar**:
1. Token JWT válido en localStorage
2. Código correcto (copiar exacto de MailHog)
3. No expirado (< 15 min)
4. No más de 3 intentos

### React app no carga
**Solución**:
```powershell
cd web-app
npm install
npm run dev
```

---

## ✅ Checklist de Aceptación

### Funcionalidad
- [ ] Usuario puede registrarse
- [ ] Email enviado con código de 6 dígitos
- [ ] Código expira en 15 minutos
- [ ] Máximo 3 intentos de verificación por código
- [ ] Reenviar código con 60s cooldown
- [ ] Máximo 5 códigos por hora (rate limiting backend)
- [ ] Al verificar, status cambia UNVERIFIED → ACTIVE
- [ ] Redirect a dashboard después de verificación exitosa

### UI/UX
- [ ] Auto-advance entre inputs funciona
- [ ] Paste distribuye código correctamente
- [ ] Backspace navega al input anterior
- [ ] Solo acepta números
- [ ] Loading states visibles
- [ ] Error messages claros
- [ ] Success messages visibles
- [ ] Countdown timer preciso
- [ ] Responsive en mobile y desktop

### Edge Cases
- [ ] Código incorrecto muestra error
- [ ] Código expirado muestra error
- [ ] Max intentos bloqu ea verificación
- [ ] Resend respeta cooldown de 60s
- [ ] Sin token redirect a login
- [ ] Navegación back/forward funciona

---

## 📸 Screenshots Esperados

### 1. Página de Verificación
```
┌─────────────────────────────────────┐
│      Verifica tu Email              │
│                                     │
│ Hemos enviado un código de 6        │
│ dígitos a                           │
│ test.verification.manual@example.com│
│                                     │
│  ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐│
│  │ 1 │ │ 2 │ │ 3 │ │ 4 │ │ 5 │ │ 6 ││
│  └───┘ └───┘ └───┘ └───┘ └───┘ └───┘│
│                                     │
│  [ Verificar Código ]               │
│                                     │
│  ¿No recibiste el código?           │
│  [ Reenviar código ]                │
│                                     │
│  El código expira en 15 minutos.    │
└─────────────────────────────────────┘
```

### 2. Success State
```
┌─────────────────────────────────────┐
│ ✅ ¡Email verificado! Redirigiendo...│
│                                     │
│  ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐│
│  │ 1 │ │ 2 │ │ 3 │ │ 4 │ │ 5 │ │ 6 ││
│  └───┘ └───┘ └───┘ └───┘ └───┘ └───┘│
└─────────────────────────────────────┘
```

### 3. Error State
```
┌─────────────────────────────────────┐
│ ❌ Código incorrecto. Intenta de nuevo│
│                                     │
│  ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐ ┌───┐│
│  │   │ │   │ │   │ │   │ │   │ │   ││ ← Limpios
│  └───┘ └───┘ └───┘ └───┘ └───┘ └───┘│
└─────────────────────────────────────┘
```

---

## 🎉 Success Criteria

**Story 2.1 es COMPLETA cuando**:
✅ Todos los tests manuales pasan  
✅ Todos los edge cases manejados  
✅ UI/UX responde correctamente  
✅ Integration backend/frontend funciona  
✅ Mobile responsive  
✅ No console errors  

---

**Happy Testing! 🧪**

*Guía creada: 24 de Noviembre 2025*  
*Última actualización: 24/11/2025 16:00 CET*

