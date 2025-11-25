# Epic 3: Appointment Discovery - Plan de Implementación

**Fecha Inicio**: 24 de Noviembre 2025  
**Status**: 🚧 En Progreso

---

## 🎯 Objetivo

Permitir a los pacientes explorar la disponibilidad de dentistas en tiempo real a través de una interfaz de calendario intuitiva.

**User Value**: Los pacientes pueden ver los slots disponibles antes de solicitar una cita, tomando decisiones informadas sobre cuándo agendar.

---

## 📋 Stories y Progreso

### Story 3.1: Real-Time Availability Calendar API ⏳
**FRs**: FR19-FR22  
**Status**: 🚧 Pending  
**Estimado**: 3-4 horas

**Componentes**:
- [ ] Calendar Service microservicio (puerto 8084)
- [ ] Database: availability_slots table
- [ ] API: GET `/api/v1/calendar/availability`
- [ ] WebSocket endpoint para real-time updates
- [ ] Redis caching (30s TTL)
- [ ] Integration con Gateway

**Tech Stack**:
- Spring Boot
- WebSocket (STOMP)
- Redis
- PostgreSQL

---

### Story 3.2: Interactive Calendar UI (React) ⏸️
**FRs**: FR19-FR26  
**Status**: ⏸️ Pending  
**Estimado**: 3-4 horas

**Componentes**:
- [ ] Calendar page `/availability`
- [ ] Calendar component (react-big-calendar o similar)
- [ ] Dentist filter
- [ ] Slot selection
- [ ] WebSocket integration
- [ ] Real-time updates
- [ ] Mobile responsive

**Tech Stack**:
- React
- Material-UI
- react-big-calendar o fullcalendar
- WebSocket client

---

### Story 3.3: Calendar UI (Flutter) ⏸️
**FRs**: FR19-FR26  
**Status**: ⏸️ Post-MVP  
**Estimado**: 3-4 horas

**Componentes**:
- [ ] Flutter availability screen
- [ ] Mobile-optimized calendar
- [ ] WebSocket integration
- [ ] Offline support

**Tech Stack**:
- Flutter
- table_calendar package
- web_socket_channel

---

## 🏗️ Arquitectura Epic 3

```
┌────────────────────────────────────────────────┐
│            Frontend (React)                    │
├────────────────────────────────────────────────┤
│  /availability - Calendar Page                 │
│  - Month/Week/Day views                        │
│  - Dentist filter                              │
│  - Slot selection                              │
│  - WebSocket connection                        │
└────────┬───────────────────────────────────────┘
         │ REST API + WebSocket
         ▼
┌────────────────────────────────────────────────┐
│          API Gateway (Port 8080)               │
│  - Routes /api/v1/calendar/* → Calendar Service│
│  - WebSocket proxy /ws/calendar               │
└────────┬───────────────────────────────────────┘
         │
         ▼
┌────────────────────────────────────────────────┐
│      Calendar Service (Port 8084)              │
│                                                │
│  REST Endpoints:                               │
│  - GET  /api/v1/calendar/availability          │
│  - GET  /api/v1/calendar/dentists              │
│  - POST /api/v1/calendar/slots (admin)         │
│                                                │
│  WebSocket:                                    │
│  - /ws/calendar/updates                        │
│  - Events: slot.booked, slot.freed, slot.blocked│
│                                                │
│  Features:                                     │
│  - Real-time availability                      │
│  - Redis caching (30s TTL)                     │
│  - 3 dentists support                          │
│  - 30-day range                                │
└────────┬───────────────────────────────────────┘
         │
         ├─────────────┬─────────────┐
         │             │             │
         ▼             ▼             ▼
    ┌────────┐   ┌─────────┐   ┌─────────┐
    │Postgres│   │  Redis  │   │RabbitMQ │
    │        │   │ (cache) │   │ (events)│
    │• slots │   │         │   │         │
    │• dent  │   └─────────┘   └─────────┘
    └────────┘
```

---

## 📝 Nuevas Entidades y Tablas

### 1. Dentists Table
```sql
CREATE TABLE IF NOT EXISTS dentists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name VARCHAR(100) NOT NULL,
    specialty VARCHAR(50),
    email VARCHAR(255) UNIQUE,
    phone VARCHAR(20),
    photo_url VARCHAR(500),
    bio TEXT,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 2. Availability Slots Table
```sql
CREATE TABLE IF NOT EXISTS availability_slots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    dentist_id UUID NOT NULL REFERENCES dentists(id),
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration INT NOT NULL DEFAULT 30, -- minutes
    status VARCHAR(20) DEFAULT 'available', -- available, booked, blocked
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dentist FOREIGN KEY (dentist_id) REFERENCES dentists(id)
);

CREATE INDEX idx_slots_date_dentist ON availability_slots(date, dentist_id);
CREATE INDEX idx_slots_status ON availability_slots(status);
```

---

## 🔧 Configuración Requerida

### Calendar Service Configuration
```yaml
# application.yml
server:
  port: 8084

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dental_booking
    username: dental_user
    password: dental_password
  
  redis:
    host: localhost
    port: 6379
  
  rabbitmq:
    host: localhost
    port: 5672
    username: dental_user
    password: dental_password

calendar:
  availability:
    range-days: 30
    cache-ttl: 30 # seconds
```

### Gateway Routes Update
```yaml
# gateway-service/application.yml
spring:
  cloud:
    gateway:
      routes:
        - id: calendar-service
          uri: http://localhost:8084
          predicates:
            - Path=/api/v1/calendar/**
          filters:
            - name: AuthenticationFilter
            - name: RequestRateLimiter
              args:
                redis-rate-limiter.replenishRate: 50
                redis-rate-limiter.burstCapacity: 100
```

---

## 📊 APIs a Implementar

### Calendar Service (8084)

```
📅 Availability Endpoints

GET /api/v1/calendar/availability
  Query params:
    - startDate: YYYY-MM-DD (required)
    - endDate: YYYY-MM-DD (required)
    - dentistId: UUID (optional)
  Response:
    {
      "slots": [
        {
          "id": "uuid",
          "dentistId": "uuid",
          "dentistName": "Dr. García",
          "date": "2025-11-23",
          "startTime": "10:00",
          "endTime": "10:30",
          "status": "available",
          "duration": 30
        }
      ],
      "dentists": [
        {
          "id": "uuid",
          "name": "Dr. García",
          "specialty": "General",
          "photoUrl": "..."
        }
      ]
    }

GET /api/v1/calendar/dentists
  Response:
    [
      {
        "id": "uuid",
        "fullName": "Dr. García",
        "specialty": "General",
        "photoUrl": "...",
        "bio": "..."
      }
    ]

🔌 WebSocket Endpoint

WS /ws/calendar/updates
  Connect with JWT token
  Events:
    - slot.booked: { slotId, dentistId, date, time }
    - slot.freed: { slotId, dentistId, date, time }
    - slot.blocked: { slotId, dentistId, date, time }
```

---

## ✅ Criterios de Aceptación Epic 3

### Story 3.1 - Calendar API
- [ ] Calendar Service running on port 8084
- [ ] GET /availability endpoint returns slots for 30-day range
- [ ] Dentist filter works correctly
- [ ] Response includes dentist information
- [ ] Redis caching implemented (30s TTL)
- [ ] WebSocket endpoint for real-time updates
- [ ] Database has dentists + availability_slots tables
- [ ] Initial seed data (3 dentists, multiple slots)

### Story 3.2 - React Calendar UI
- [ ] /availability page displays calendar
- [ ] Week view as default
- [ ] Month/year navigation works
- [ ] Dentist filter dropdown
- [ ] Available slots in green, booked in grey, blocked in red
- [ ] Click slot to select, shows FAB "Solicitar esta cita"
- [ ] WebSocket connection receives real-time updates
- [ ] Toast notifications on slot changes
- [ ] Mobile responsive (switches to day view)
- [ ] Loading skeleton screens
- [ ] Empty state when no slots

### Story 3.3 - Flutter Calendar (Post-MVP)
- [ ] Availability screen in Flutter
- [ ] Horizontal date picker
- [ ] Vertical slots list
- [ ] WebSocket integration
- [ ] Offline support with cache

---

## 🧪 Plan de Testing

### Unit Tests
- [ ] AvailabilityService: getSlots, filterByDentist
- [ ] WebSocket: connection, events, reconnection
- [ ] Redis: caching, TTL, invalidation

### Integration Tests
- [ ] GET /availability with various date ranges
- [ ] Dentist filter integration
- [ ] WebSocket events end-to-end

### E2E Tests (Manual)
- [ ] Open /availability → Calendar displays
- [ ] Change dentist filter → Slots update
- [ ] Select slot → FAB appears
- [ ] WebSocket: Simulate slot.booked → UI updates
- [ ] Mobile responsive testing

---

## 📦 Dependencias Nuevas

### Backend (Calendar Service)
```xml
<!-- Spring Boot Starter WebSocket -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- Spring Data Redis (already exists) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

### Frontend (React)
```json
{
  "dependencies": {
    "react-big-calendar": "^1.8.5",
    "date-fns": "^3.0.0",
    "sockjs-client": "^1.6.1",
    "@stomp/stompjs": "^7.0.0"
  }
}
```

---

## ⏱️ Estimación Total

| Story | Estimado | Componentes |
|-------|----------|-------------|
| 3.1 | 3-4h | Calendar Service + API + WebSocket + DB |
| 3.2 | 3-4h | React Calendar UI + WebSocket client |
| 3.3 | 3-4h | Flutter (Post-MVP) |
| **Total** | **6-8h** | **Epic completo (sin Flutter)** |

---

## 🚀 Orden de Implementación

1. **Database Setup** (30 min)
   - Create dentists table
   - Create availability_slots table
   - Seed initial data (3 dentists, multiple slots for next 30 days)

2. **Calendar Service - Basic Structure** (1h)
   - Create microservice project structure
   - Configure pom.xml, application.yml
   - Setup JPA entities (Dentist, AvailabilitySlot)

3. **Calendar Service - API** (1.5h)
   - AvailabilityService (business logic)
   - CalendarController (REST endpoints)
   - Redis caching integration
   - Testing

4. **Calendar Service - WebSocket** (1h)
   - WebSocket configuration
   - STOMP messaging
   - Event publishing (slot.booked, etc)

5. **Gateway Integration** (30 min)
   - Add calendar-service route
   - WebSocket proxy configuration

6. **React Calendar UI - Component** (2h)
   - Calendar page /availability
   - Calendar component with react-big-calendar
   - Dentist filter
   - Slot visualization (colors)

7. **React Calendar UI - WebSocket** (1h)
   - WebSocket client connection
   - Real-time updates handling
   - Toast notifications

8. **Testing & Refinement** (1h)
   - Manual E2E testing
   - Fix bugs
   - Mobile responsive testing

---

## 📝 Notas Técnicas

### Calendar Library Options
- **react-big-calendar**: Popular, flexible, good for week/month views
- **fullcalendar**: Feature-rich, commercial license needed for some features
- **react-calendar**: Lighter, simpler

**Recomendación**: react-big-calendar (open source, widely used)

### WebSocket Implementation
- **Backend**: Spring WebSocket with STOMP
- **Frontend**: @stomp/stompjs with SockJS fallback
- **Reconnection**: Exponential backoff strategy

### Performance Considerations
- Redis cache: 30s TTL balances freshness vs load
- Database indexes on (date, dentist_id)
- Limit response to 30 days max
- Pagination if slots > 1000

### Real-Time Updates
- Only send events for visible date range
- Client subscribes to specific topics (/topic/availability/{dateRange})
- Unsubscribe when leaving page

---

*Documento creado: 24 de Noviembre 2025*  
*Última actualización: 24/11/2025 17:30 CET*

