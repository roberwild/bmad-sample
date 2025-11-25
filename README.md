# DentalBooking - Sistema de Gestión de Citas Dentales

**Versión:** 1.0.0-MVP  
**Fecha:** 2025-11-21  
**Stack:** Spring Boot + React + Flutter + PostgreSQL + RabbitMQ + AWS

---

## 🎯 Descripción

DentalBooking es una aplicación web y móvil para gestión de citas de una clínica dental de 3 dentistas en España. Reemplaza el proceso manual actual (llamadas, WhatsApp, papel) con un sistema digital donde:

- **Pacientes** solicitan citas 24/7 viendo disponibilidad en tiempo real
- **Personal** valida solicitudes en modo batch sin interrupciones  
- **Sistema** envía recordatorios SMS automáticos 24h antes

**Objetivo de adopción:** 60% de pacientes usando el sistema en 3 meses

---

## 🏗️ Arquitectura

**Microservicios Backend (Spring Boot 3.x):**
- `auth-service` (8081) - OAuth 2.0 + JWT authentication
- `user-service` (8082) - Patient and staff profiles
- `appointment-service` (8083) - Appointment requests and confirmations
- `calendar-service` (8084) - Availability and scheduling
- `notification-service` (8085) - SMS (AWS SNS) and push notifications
- `admin-service` (8086) - Admin portal operations
- `gateway-service` (8080) - API Gateway (Spring Cloud Gateway)
- `audit-service` (8088) - Audit logs and compliance

**Frontend:**
- `web-app` - React 18+ with Vite, Redux Toolkit, Material-UI
- `mobile-app` - Flutter 3.x for iOS & Android

**Infraestructura:**
- PostgreSQL 15+ - Primary datastore
- RabbitMQ 3.x - Event-driven messaging
- Redis - Caching layer
- AWS SNS - SMS delivery
- AWS ECS - Container orchestration
- AWS RDS - Managed PostgreSQL

---

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Node.js 18+
- Flutter 3.x
- Docker & Docker Compose
- Maven 3.8+
- PostgreSQL 15+ (or use Docker)

### 1. Start Infrastructure Services

```bash
docker-compose up -d
```

This starts: PostgreSQL, RabbitMQ, Redis

### 2. Backend Services

```bash
cd backend
mvn clean install
mvn spring-boot:run -pl auth-service
mvn spring-boot:run -pl gateway-service
# ... etc for other services
```

### 3. Web App

```bash
cd web-app
npm install
npm run dev
```

Access at: `http://localhost:3000`

### 4. Mobile App

```bash
cd mobile-app
flutter pub get
flutter run
```

---

## 📁 Estructura del Proyecto

```
bmad-sample/
├── backend/
│   ├── common-lib/           # Shared DTOs, utilities, security
│   ├── auth-service/          # Authentication & authorization
│   ├── user-service/          # User management
│   ├── appointment-service/   # Appointment logic
│   ├── calendar-service/      # Availability & scheduling
│   ├── notification-service/  # SMS & push notifications
│   ├── admin-service/         # Admin portal backend
│   ├── gateway-service/       # API Gateway
│   ├── audit-service/         # Audit logs
│   └── pom.xml                # Parent POM (multi-module)
├── web-app/                   # React web application
├── mobile-app/                # Flutter mobile app
├── docs/                      # Documentation
│   ├── prd.md                 # Product Requirements (125 FRs)
│   ├── architecture.md        # System architecture
│   ├── ux-design-specification.md  # UX design
│   └── epics.md               # Epic breakdown (9 epics, 80+ stories)
├── docker-compose.yml         # Local infrastructure
└── README.md
```

---

## 🔑 Environment Variables

### Backend Services

```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=dental_booking
DB_USER=dental_user
DB_PASSWORD=dental_password

# RabbitMQ
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=guest
RABBITMQ_PASSWORD=guest

# JWT
JWT_SECRET=your-secret-key-min-256-bits
JWT_EXPIRATION=86400000  # 24 hours in ms

# AWS SNS (for SMS)
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
AWS_REGION=eu-west-1
AWS_SNS_SENDER_ID=DentalClinic
```

### Web App

```bash
VITE_API_URL=http://localhost:8080
VITE_WS_URL=ws://localhost:8080
```

### Mobile App

```bash
API_BASE_URL=https://api.dentalbooking.com
```

---

## 🧪 Testing

### Backend

```bash
cd backend
mvn test                      # Unit tests
mvn verify                    # Integration tests
```

Target: 80%+ code coverage for business logic

### Frontend

```bash
cd web-app
npm test                      # Jest + React Testing Library

cd mobile-app
flutter test                  # Widget & unit tests
```

---

## 🚢 Deployment

### Development
- Local Docker Compose

### Staging
- AWS ECS with Auto Scaling
- RDS PostgreSQL (Multi-AZ)
- ElastiCache Redis

### Production
- Blue-green deployment via GitHub Actions
- AWS ECS Fargate
- CloudFront CDN for static assets
- Route 53 for DNS

**CI/CD:** GitHub Actions
- Build & test on PR
- Deploy to staging on merge to `main`
- Manual approval for production

---

## 📊 Key Metrics & Success Criteria

**Adoption Goals:**
- 60% de pacientes registrados en 3 meses
- Reducción de 60%+ en llamadas telefónicas
- <10% tasa de no-shows (vs 15% actual)

**Performance Targets:**
- Response time: <300ms (95th percentile)
- Page load (FCP): <1.5s
- Uptime: 99.5%

**Security:**
- GDPR compliance (Spain)
- Bcrypt password hashing (cost 12)
- HTTPS/TLS 1.3 only
- JWT tokens (24h expiry)

---

## 📖 Documentation

- **Product Requirements:** `docs/prd.md` (125 FRs + 45 NFRs)
- **Architecture:** `docs/architecture.md` (microservices, data models, decisions)
- **UX Design:** `docs/ux-design-specification.md` (interaction patterns, mockups)
- **Epic Breakdown:** `docs/epics.md` (9 epics, 80+ stories)
- **API Documentation:** `http://localhost:8080/swagger-ui.html` (when running)

---

## 🤝 Contributing

Este proyecto sigue el **BMAD Method** (BMM - BMAD Method Methodology):

1. **Phase 1: Planning** - PRD ✅
2. **Phase 2: Design** - UX + Architecture ✅
3. **Phase 3: Solutioning** - Epic breakdown ✅
4. **Phase 4: Implementation** - ⏳ En progreso

Cada historia sigue formato BDD (Given/When/Then) con acceptance criteria claros.

---

## 📞 Support

- **Email:** soporte@clinicadental.com
- **Documentation:** `docs/` folder
- **Issues:** GitHub Issues

---

## 📄 License

Proprietary - Clínica Dental Madrid © 2025

---

**Built with ❤️ using BMAD Method**




