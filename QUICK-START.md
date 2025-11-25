# 🚀 DentalBooking - Quick Start Guide

**Versión:** 1.0.0-SNAPSHOT  
**Fecha:** 2025-11-21  
**Estado:** Epic 1 - 50% Completado

---

## ⚡ Inicio Rápido (5 minutos)

### 1. Iniciar Infraestructura

```bash
cd C:\Proyectos\bmad-sample
docker-compose up -d
```

**Servicios iniciados:**
- ✅ PostgreSQL: localhost:5432
- ✅ RabbitMQ: localhost:5672 (UI: http://localhost:15672)
- ✅ Redis: localhost:6379
- ✅ Adminer: http://localhost:8090

### 2. Iniciar Auth Service

```bash
cd backend/auth-service
mvn clean install
mvn spring-boot:run
```

✅ Service running on: **http://localhost:8081**

### 3. Iniciar API Gateway (nueva terminal)

```bash
cd backend/gateway-service
mvn clean install
mvn spring-boot:run
```

✅ Gateway running on: **http://localhost:8080**

### 4. Probar el Sistema

**Registrar paciente:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Juan Pérez",
    "email": "juan.perez@example.com",
    "phone": "+34612345678",
    "password": "Password123",
    "gdprConsent": true
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "juan.perez@example.com",
    "password": "Password123",
    "rememberMe": true
  }'
```

**Validar token:**
```bash
curl -X GET http://localhost:8080/api/v1/auth/validate \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## 📊 Estado del Proyecto

### ✅ Completado (Epic 1 - 50%)

| Story | Descripción | Status |
|-------|-------------|--------|
| 1.1 | Project Setup | ✅ 100% |
| 1.2 | Database Schema | ✅ 100% |
| 1.3 | Auth Service (OAuth 2.0 + JWT) | ✅ 100% |
| 1.4 | API Gateway | ✅ 100% |

**Métricas:**
- 35+ archivos creados
- ~4,500 líneas de código
- 37 test cases (80%+ coverage)
- 2 microservicios funcionales

### ⏳ Pendiente

| Story | Descripción | Status |
|-------|-------------|--------|
| 1.5 | RabbitMQ Setup | ⏳ Pendiente |
| 1.6 | CI/CD Pipeline | ⏳ Pendiente |
| 1.7 | React Foundation | ⏳ Pendiente |
| 1.8 | Flutter Foundation | ⏳ Pendiente |
| Epic 2-9 | Patient Onboarding, Appointments, etc. | ⏳ Pendiente |

---

## 🔍 Recursos Útiles

### Documentación

- **README.md** - Overview del proyecto
- **docs/IMPLEMENTATION-SUMMARY.md** - Resumen completo de implementación
- **docs/EPIC1-COMPLETE.md** - Reporte detallado de Epic 1
- **docs/IMPLEMENTATION-STATUS.md** - Estado detallado por historia
- **docs/prd.md** - Product Requirements (125 FRs + 45 NFRs)
- **docs/architecture.md** - Arquitectura del sistema
- **docs/epics.md** - 9 epics, 80+ stories

### UIs Disponibles

- **Adminer (DB UI):** http://localhost:8090
  - System: PostgreSQL
  - Server: postgres
  - Username: dental_user
  - Password: dental_password
  - Database: dental_booking

- **RabbitMQ Management:** http://localhost:15672
  - Username: dental_user
  - Password: dental_password

### Ejecutar Tests

```bash
cd backend/auth-service
mvn test                       # Run 37 tests
mvn clean test jacoco:report   # Generate coverage report
# Open: target/site/jacoco/index.html
```

---

## 🎯 Próximos Pasos Recomendados

### Opción A: Completar Epic 1 (Foundation)
1. Story 1.5: RabbitMQ Setup (2-3 días)
2. Story 1.6: CI/CD Pipeline (2-3 días)
3. Story 1.7: React Foundation (2-3 días)
4. Story 1.8: Flutter Foundation (2-3 días)

### Opción B: Epic 2 (Patient Onboarding) ⭐ RECOMENDADO
1. Story 1.7: React Foundation (minimal setup)
2. Story 2.1: Patient Registration (backend + frontend)
3. Story 2.2: Patient Login (frontend)
4. Story 2.3: Password Recovery
5. Story 2.4: Profile Management

**Razón:** Foundation está lista, ahora se puede construir funcionalidad end-to-end con valor para usuarios.

---

## 🆘 Troubleshooting

### Docker no inicia
```bash
docker-compose down
docker-compose up -d
docker-compose ps
```

### Base de datos no inicializa
```bash
docker-compose down -v  # Remove volumes
docker-compose up -d
```

### Port already in use
```bash
# Find and kill process using port 8080/8081
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Maven build fails
```bash
mvn clean install -U  # Force update dependencies
```

---

## 📞 Soporte

**Proyecto:** DentalBooking MVP  
**Tech Stack:** Spring Boot, PostgreSQL, Redis, RabbitMQ, React, Flutter  
**Architecture:** Microservices (8 services planned)

**Servicios completados:**
1. ✅ auth-service (8081) - OAuth 2.0 + JWT
2. ✅ gateway-service (8080) - Routing + Auth + Rate Limiting

**Servicios pendientes:**
3. ⏳ user-service (8082)
4. ⏳ appointment-service (8083)
5. ⏳ calendar-service (8084)
6. ⏳ notification-service (8085)
7. ⏳ admin-service (8086)
8. ⏳ audit-service (8088)

---

**¡Sistema listo para desarrollo! 🎉**

