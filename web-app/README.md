# DentalBooking - Web Application

**Frontend Web para el sistema de gestión de citas dentales**

**Stack:** React 18 + TypeScript + Vite + Material-UI + Redux Toolkit + React Router

---

## 🚀 Quick Start

### 1. Instalar Dependencias
```bash
npm install
```

### 2. Iniciar Servidor de Desarrollo
```bash
npm run dev
```

La aplicación estará disponible en: http://localhost:5173

### 3. Build para Producción
```bash
npm run build
npm run preview  # Preview production build
```

---

## 📁 Estructura del Proyecto

```
web-app/
├── src/
│   ├── api/                 # API clients y servicios
│   │   ├── client.ts        # Axios client con interceptors
│   │   └── authService.ts   # Servicio de autenticación
│   ├── components/          # Componentes reutilizables
│   │   └── ProtectedRoute.tsx
│   ├── pages/               # Páginas de la aplicación
│   │   ├── Login.tsx
│   │   ├── Register.tsx
│   │   └── Dashboard.tsx
│   ├── store/               # Redux store y slices
│   │   ├── index.ts         # Store configuration
│   │   ├── authSlice.ts     # Auth state management
│   │   └── hooks.ts         # Typed Redux hooks
│   ├── theme.ts             # Material-UI theme
│   ├── config.ts            # App configuration
│   ├── App.tsx              # Main app component
│   └── main.tsx             # Entry point
├── public/                  # Static assets
├── index.html               # HTML template
├── package.json             # Dependencies
├── tsconfig.json            # TypeScript config
└── vite.config.ts           # Vite config
```

---

## 🎨 Tema y Diseño

**Paleta de Colores (UX Design Specification):**
- **Primary:** Pastel Blue (#B0C4DE) - Confianza, profesionalismo
- **Secondary:** Pastel Green (#C1E1C1) - Salud, bienestar
- **Accent:** Soft Coral (#F08080) - Call-to-action
- **Background:** Soft off-white (#FAFAFA)
- **Text:** Near-black (#1A1A1A)

**Componentes:**
- Material-UI v5 con tema personalizado
- Bordes redondeados (12px) para feel amigable
- Botones sin transformación a mayúsculas
- Sombras sutiles para profundidad

---

## 🔐 Autenticación

**JWT Authentication con refresh token automático:**

1. **Login/Register:** Usuario obtiene access token (24h) + refresh token (30d)
2. **Token Storage:** Tokens guardados en localStorage
3. **Interceptors:** Axios agrega automáticamente JWT a requests
4. **Auto-refresh:** Si access token expira (401), se usa refresh token automáticamente
5. **Protected Routes:** ProtectedRoute component valida auth antes de renderizar

**Flujo:**
```
Login → JWT Token → localStorage → Axios Interceptor → API Calls
     ↓
  Expired? → Refresh Token → New JWT → Retry Request
     ↓
  Failed? → Clear Auth → Redirect to Login
```

---

## 📡 API Client

**Base URL:** `http://localhost:8080/api/v1` (API Gateway)

**Features:**
- ✅ Axios instance configurado
- ✅ Request interceptor (add JWT header)
- ✅ Response interceptor (handle errors, auto-refresh)
- ✅ 401 Unauthorized → auto-refresh token
- ✅ 403 Forbidden → log error
- ✅ 429 Too Many Requests → log rate limit
- ✅ Development logging

**Usage:**
```typescript
import apiClient from '@/api/client';

// GET request
const response = await apiClient.get('/users/me');

// POST request
const response = await apiClient.post('/appointments', data);
```

---

## 🗂️ Redux Store

**Slices implementados:**
- `authSlice` - Authentication state (user, tokens, loading, errors)

**Async Thunks:**
- `register(data)` - Register new patient
- `login(data)` - Login user
- `logout()` - Logout user
- `validateToken()` - Validate JWT token

**Selectors:**
```typescript
const { user, isAuthenticated, isLoading, error } = useAppSelector((state) => state.auth);
```

**Actions:**
```typescript
dispatch(login({ email, password, rememberMe }));
dispatch(logout());
dispatch(clearError());
```

---

## 🛣️ Rutas

| Ruta | Componente | Acceso | Descripción |
|------|------------|--------|-------------|
| `/` | Dashboard | Protected | Redirect to dashboard or login |
| `/login` | Login | Public | Login page |
| `/register` | Register | Public | Registration page |
| `/dashboard` | Dashboard | Protected | Main dashboard for patients |

**Agregar nuevas rutas:**
```typescript
// Public route
<Route path="/about" element={<About />} />

// Protected route
<Route
  path="/profile"
  element={
    <ProtectedRoute>
      <Profile />
    </ProtectedRoute>
  }
/>

// Admin-only route
<Route
  path="/admin"
  element={
    <ProtectedRoute requiredRole="ADMIN">
      <AdminPanel />
    </ProtectedRoute>
  }
/>
```

---

## 🧪 Testing (TODO)

```bash
# Run unit tests
npm run test

# Run with coverage
npm run test:coverage

# E2E tests
npm run test:e2e
```

---

## 📦 Scripts Disponibles

| Script | Descripción |
|--------|-------------|
| `npm run dev` | Start development server (port 5173) |
| `npm run build` | Build for production |
| `npm run preview` | Preview production build |
| `npm run lint` | Run ESLint |
| `npm run typecheck` | Run TypeScript type checking |

---

## 🔧 Configuración

### Variables de Entorno

Crea un archivo `.env` en la raíz del proyecto:

```env
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_ENV=development
```

### TypeScript

El proyecto usa TypeScript strict mode. Configuración en `tsconfig.json`.

### Vite

Configuración de Vite en `vite.config.ts`. Incluye:
- React plugin
- Path aliases
- Proxy para API (opcional)

---

## 📚 Tecnologías

| Librería | Versión | Uso |
|----------|---------|-----|
| React | 18.x | UI library |
| TypeScript | 5.x | Type safety |
| Vite | 5.x | Build tool |
| Material-UI | 5.x | Component library |
| Redux Toolkit | 2.x | State management |
| React Router | 6.x | Routing |
| Axios | 1.x | HTTP client |
| Emotion | 11.x | CSS-in-JS (MUI dependency) |

---

## 🎯 Próximos Pasos

### Epic 2: Patient Onboarding
- [ ] Email verification flow
- [ ] Password recovery
- [ ] Profile management

### Epic 3: Appointment Booking
- [ ] Calendar view
- [ ] Appointment booking flow
- [ ] Appointment management

### Epic 4: Notifications
- [ ] Real-time notifications
- [ ] Notification preferences
- [ ] Email/SMS notifications

---

## 🐛 Troubleshooting

### Puerto 5173 ya en uso
```bash
# Cambiar puerto en vite.config.ts
server: {
  port: 3000
}
```

### API no responde
1. Verifica que API Gateway esté corriendo (port 8080)
2. Verifica que Auth Service esté corriendo (port 8081)
3. Revisa CORS configuration en backend

### TypeScript errors
```bash
npm run typecheck
```

---

## 📄 Licencia

DentalBooking MVP - Internal Project

---

**Desarrollado con ❤️ para gestión de citas dentales**

**Story 1.7: React Foundation** ✅ Completada

