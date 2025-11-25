# DentalBooking - Epic Breakdown (Continuation)

## Epic 2: Patient Onboarding

**Goal:** Enable patients to create accounts, log in securely, and recover access, providing the foundation for all patient-facing features.

**User Value:** Patients can register and access the system to start managing their appointments.

**FRs Covered:** FR1-FR11

**Architecture Context:** `user-service` (port 8082), OAuth 2.0 via `auth-service`, React web + Flutter mobile UIs.

---

### Story 2.1: Patient Registration with Email Verification

**As a** new patient,  
**I want** to create an account with email verification,  
**So that** I can securely access DentalBooking.

**Acceptance Criteria:**

**Given** I'm on the registration page (UX section 4.1.1 - Registration Flow)  
**When** I submit the registration form  
**Then** I see form with minimal fields:
- Full name (single text input, max 100 chars)
- Email (validated format RFC 5322, unique check)
- Mobile phone (format +34 XXX XXX XXX, auto-formatted)
- Password (8+ chars, 1 uppercase, 1 number, strength meter with 3 levels: weak/medium/strong in red/orange/green)
- GDPR consent checkbox with link to Privacy Policy (FR4)

**And** validation happens in real-time:
- Email uniqueness checked on blur (200ms debounce)
- Password strength updates as I type
- Error messages appear below field in red 14px (UX section 3.3)
- Cannot submit until all valid + GDPR accepted

**And** on submit (API: POST `/api/v1/users/register`):
- Account created with status "unverified"
- 6-digit verification code sent to email (expires 15 min)
- Redirect to verification page with email pre-filled
- Loading state shows spinner overlay (UX section 2.3)

**And** verification code page:
- 6 input boxes for code digits (auto-advance on digit entry)
- "Resend code" link (disabled for 60s countdown)
- Submit code → API: POST `/api/v1/users/verify` → Account status "active"
- Success → Redirect to onboarding tutorial (2 screens max, UX section 4.1.2)

**Prerequisites:** Story 1.3 (auth service), Story 1.7 (React foundation), Story 1.8 (Flutter foundation)

**Technical Notes:**
- FR1-FR4: Registration requirements
- NFR-U1: Registration completes in <2 minutes
- UX section 4.1.1: Registration uses pastel blue (#B0C4DE) primary button, green (#00AA44) for success
- Email verification via AWS SES (Simple Email Service)
- Store consent timestamp in `users.gdpr_consent_at` (FR4)
- Mobile: Use bottom sheet for GDPR policy, native keyboard types

---

### Story 2.2: Patient Login with Session Management

**As a** registered patient,  
**I want** to log in securely with persistent sessions,  
**So that** I don't have to re-enter credentials frequently.

**Acceptance Criteria:**

**Given** I'm on the login page (UX section 4.1.3)  
**When** I view the page  
**Then** I see:
- Email input (type="email", autocomplete enabled)
- Password input with visibility toggle icon (eye icon)
- "Remember me" checkbox (checked by default)
- "Forgot password?" link below password
- Large "Iniciar Sesión" button (pastel blue, full width on mobile)
- Link to registration: "¿No tienes cuenta? Regístrate"

**And** when I submit valid credentials (API: POST `/api/v1/auth/login`):
- Loading state: Button disabled, spinner inside button (UX section 2.3)
- Receives JWT access token (24h expiry) + refresh token (30d expiry)
- If "Remember me" checked: Store refresh token in secure storage (localStorage web, flutter_secure_storage mobile)
- If unchecked: Session-only storage (expires on browser close)
- Redirect to dashboard (`/dashboard`)

**And** when credentials are invalid:
- Error message appears above form: "Email o contraseña incorrectos" (red background, white text)
- Password field clears
- Email field retains value
- After 5 failed attempts: "Cuenta bloqueada por 15 minutos" (FR6)

**And** session management works:
- JWT token auto-refreshes when <1h remaining (silent refresh via interceptor)
- Inactivity timeout: 30 min → Show modal "Sesión expirando en 1 min" with "Continuar" button (FR11)
- If no action: Logout → Redirect to login with message "Sesión expirada"

**And** mobile-specific features (Flutter):
- Biometric authentication option shown if device supports (Story 1.8 prepared this)
- "Login con huella" button (post-MVP, Story 1.8 noted this)

**Prerequisites:** Story 1.3 (auth service), Story 2.1 (registration), Story 1.7/1.8 (frontends)

**Technical Notes:**
- FR5-FR11: Login and session requirements
- NFR-S1: Bcrypt password validation, rate limiting 5 attempts
- UX section 4.1.3: Login flow with clear error states
- JWT stored in localStorage (web) and secure storage (mobile)
- Auto-refresh logic in API interceptor (axios/dio)

---

### Story 2.3: Password Recovery Flow

**As a** patient who forgot my password,  
**I want** to reset it securely via email,  
**So that** I can regain access to my account.

**Acceptance Criteria:**

**Given** I click "Forgot password?" on login page  
**When** I'm on the password recovery page  
**Then** I see:
- Email input field
- "Enviar enlace de recuperación" button
- Back to login link
- Explanation text: "Te enviaremos un enlace para restablecer tu contraseña"

**And** when I submit my email (API: POST `/api/v1/auth/forgot-password`):
- Success message shown regardless of email existence (security best practice)
- Message: "Si el email existe, recibirás un enlace de recuperación en 5 minutos"
- If email exists: Email sent with recovery link (expires 1h) via AWS SES
- Recovery link format: `https://dentalbooking.com/reset-password?token={uuid}`

**And** when I click recovery link:
- Token validated (API: GET `/api/v1/auth/reset-password/validate?token={token}`)
- If valid: Show password reset form
- If expired/invalid: Error message "Enlace expirado o inválido. Solicita uno nuevo"

**And** password reset form shows:
- New password input with strength meter
- Confirm password input
- Submit button "Restablecer contraseña"

**And** on submit (API: POST `/api/v1/auth/reset-password`):
- Password updated with bcrypt hashing
- All active sessions/refresh tokens invalidated (force re-login everywhere)
- Success message: "Contraseña actualizada. Inicia sesión con tu nueva contraseña"
- Redirect to login page after 3 seconds

**Prerequisites:** Story 2.2 (login), Story 1.3 (auth service)

**Technical Notes:**
- FR7-FR8: Password recovery requirements
- NFR-S1: New password must meet complexity rules
- UX section 4.1.4: Recovery flow with clear status messages
- Recovery tokens stored in `password_reset_tokens` table with expiration
- Email template: Simple text with clinic branding (pastel blue header)

---

### Story 2.4: Patient Dashboard Landing Page

**As a** logged-in patient,  
**I want** to see a dashboard with quick actions and upcoming appointments,  
**So that** I can navigate the app efficiently.

**Acceptance Criteria:**

**Given** I successfully log in  
**When** I land on `/dashboard`  
**Then** I see personalized greeting:
- "Hola, [First Name]" (extract from full name)
- Current date and time
- Weather widget (optional, post-MVP)

**And** I see quick action cards (UX section 4.2.1):
- **"Solicitar cita"** card: Blue gradient background, calendar icon, click → `/availability`
- **"Mis citas"** card: Green gradient, list icon, shows count badge if upcoming appointments, click → `/appointments`
- **"Mi perfil"** card: Grey, user icon, click → `/profile`

**And** upcoming appointments section:
- Shows next 3 confirmed appointments (sorted by date ascending)
- Each appointment card displays:
  - Date and time (e.g., "Martes 23 Nov, 10:00 AM")
  - Dentist name with avatar (placeholder if no photo)
  - "Ver detalles" link → `/appointments/{id}`
  - "Agregar a calendario" icon button
- If no appointments: Empty state with illustration + "No tienes citas próximas. ¡Solicita una!"

**And** status indicators shown:
- Pending requests: Yellow badge with count in top-right of dashboard
- Unread notifications: Red dot on bell icon in header

**And** navigation header is consistent (UX section 2.1):
- DentalBooking logo (left) → Click returns to dashboard
- Search icon (optional, post-MVP)
- Notifications bell icon with badge
- User avatar menu (right): Profile, Settings, Logout

**And** mobile adaptation:
- Cards stack vertically
- Hamburger menu for navigation
- Bottom navigation bar: Home, Appointments, Availability, Profile

**Prerequisites:** Story 2.2 (login), Story 1.7/1.8 (frontends)

**Technical Notes:**
- UX section 4.2: Dashboard design with quick actions
- API: GET `/api/v1/users/me` for user details
- API: GET `/api/v1/appointments/upcoming` for next appointments
- NFR-P1: Dashboard loads in <1 second
- Use skeleton screens while loading (UX section 2.3)
- Mobile: Bottom navigation matches iOS/Android standards

---

## Epic 3: Appointment Discovery

**Goal:** Enable patients to explore dentist availability in real-time through an intuitive calendar interface.

**User Value:** Patients can see available slots before requesting, making informed decisions about when to book.

**FRs Covered:** FR19-FR26

**Architecture Context:** `calendar-service` (port 8084), WebSocket for real-time updates, React Calendar UI, Flutter calendar widgets.

---

### Story 3.1: Real-Time Availability Calendar API

**As a** backend developer,  
**I want** calendar service providing real-time availability data,  
**So that** patients see accurate slot availability.

**Acceptance Criteria:**

**Given** `calendar-service` microservice is running  
**When** client requests availability  
**Then** API endpoint exists:
- GET `/api/v1/calendar/availability?startDate={date}&endDate={date}&dentistId={id}`
- Query params: startDate (required), endDate (required), dentistId (optional, filter by dentist)
- Returns JSON array of availability slots for next 30 days (FR19)

**And** response format includes:
```json
{
  "slots": [
    {
      "id": "slot-uuid",
      "dentistId": "dentist-uuid",
      "dentistName": "Dr. García",
      "date": "2025-11-23",
      "startTime": "10:00",
      "endTime": "10:30",
      "status": "available|booked|blocked",
      "duration": 30
    }
  ],
  "dentists": [
    {"id": "uuid", "name": "Dr. García", "specialty": "General", "photoUrl": "..."}
  ]
}
```

**And** availability calculation logic:
- Query `availability_slots` table joined with `dentists` table
- Filter by date range (30 days from today, FR19)
- Exclude slots with status "booked" or "blocked"
- Apply dentist filter if dentistId provided (FR21)
- Group by dentist and date for efficient rendering

**And** performance optimization (NFR-P3):
- Response time <1 second for 30-day range
- Database indexes on `availability_slots.date + dentist_id`
- Caching: Redis cache for 30 seconds (availability changes infrequently)
- Cache invalidation when slot booked or blocked

**And** WebSocket support for real-time updates:
- WebSocket endpoint: `wss://api.dentalbooking.com/calendar/updates`
- Clients subscribe with JWT token
- Server pushes updates when slot status changes:
  - Event: `slot.booked` → Remove from available
  - Event: `slot.freed` → Add back to available
  - Event: `slot.blocked` → Remove from available

**Prerequisites:** Story 1.2 (database), Story 1.4 (gateway), Story 1.5 (RabbitMQ listens to slot changes)

**Technical Notes:**
- FR19-FR22: Availability visualization requirements
- Architecture section 5.6: WebSockets for real-time calendar sync
- NFR-P3: Calendar rendering <1 second
- Use Spring WebSocket for real-time push
- Redis cache TTL: 30 seconds (balance freshness vs performance)

---

### Story 3.2: Interactive Calendar UI (Web - React)

**As a** patient using web app,  
**I want** to see available slots in an intuitive calendar,  
**So that** I can explore options visually before requesting.

**Acceptance Criteria:**

**Given** I'm on `/availability` page  
**When** page loads  
**Then** I see calendar interface (UX section 4.3.1):

**Header controls:**
- Month/year selector (e.g., "Noviembre 2025") with prev/next arrows
- "Hoy" button to jump to current date
- Dentist filter dropdown: "Todos los dentistas" | "Dr. García" | "Dra. López" | "Dr. Martínez" (FR21)

**Calendar grid:**
- Week view by default (FR23: navigable by week/month, UX section 4.3.2 prefers week)
- 7 columns (days), time slots as rows (9 AM - 6 PM, 30-min intervals)
- 3 lanes (one per dentist) if "Todos" selected, 1 lane if filtered

**Slot visual design (UX section 4.3.3):**
- **Available slots:** Pastel green background (#C1E1C1), "Disponible" text, clickable with hover effect (scale 1.02)
- **Booked slots:** Grey background (#E0E0E0), "Ocupado" text, not clickable
- **Blocked slots:** Red background (#FFE0E0), "No disponible", not clickable
- Each slot shows: Time (e.g., "10:00") + Dentist name

**And** interaction behavior:
- Click available slot → Highlight with blue border, show floating action button "Solicitar esta cita"
- FAB position: Bottom-right corner (desktop), bottom center (mobile)
- Click FAB → Redirect to `/request?slotId={id}` (Story 4.1)

**And** real-time updates (WebSocket from Story 3.1):
- Connect to WebSocket on page load
- On `slot.booked` event: Mark slot as booked, fade animation (500ms)
- On `slot.freed` event: Mark as available, pulse animation
- Show toast notification: "Disponibilidad actualizada" (bottom-left, 3s duration)

**And** loading and empty states (UX section 2.3):
- Initial load: Skeleton calendar with shimmer effect
- No slots available: Empty state illustration + "No hay horarios disponibles en este rango. Intenta otra semana"

**And** mobile responsive (breakpoint <768px):
- Switch to day view (easier to scroll vertically)
- Dentist filter becomes bottom sheet
- Slots stack vertically with full width

**Prerequisites:** Story 3.1 (calendar API), Story 1.7 (React foundation)

**Technical Notes:**
- UX section 4.3: Calendar interaction design
- Use `react-big-calendar` or `fullcalendar` library
- NFR-P3: Render 30 days in <1 second
- WebSocket reconnection logic with exponential backoff
- Color palette from UX section 3.1

---

### Story 3.3: Calendar UI (Mobile - Flutter)

**As a** patient using mobile app,  
**I want** mobile-optimized calendar for viewing availability,  
**So that** I can easily browse slots on my smartphone.

**Acceptance Criteria:**

**Given** I'm on availability screen in Flutter app  
**When** screen loads  
**Then** I see mobile-first calendar (UX section 6.2):

**Date selector (top):**
- Horizontal scrollable date picker (7 days visible)
- Today highlighted with blue circle background
- Selected date has blue underline
- Swipe left/right to load more dates

**Dentist filter:**
- Horizontal scrollable chips (Material Design)
- "Todos" | "Dr. García" | "Dra. López" | "Dr. Martínez"
- Selected chip: Filled blue background, white text
- Unselected: Outlined, pastel blue border

**Slots list (vertical scroll):**
- Time-grouped list: "Mañana (9:00-12:00)", "Tarde (12:00-18:00)"
- Each slot card:
  - Time (large, bold): "10:00 AM"
  - Dentist name with small avatar: "Dr. García"
  - Duration: "30 minutos"
  - Availability badge: Green "Disponible" | Grey "Ocupado" | Red "No disponible"
- Available slots: Tap to select → Card expands, shows "Solicitar" button

**And** interactions:
- Pull-to-refresh to update availability
- Selected slot: Animate expand (300ms), show details + action button
- Tap "Solicitar" → Navigate to request flow (Story 4.2)

**And** real-time updates via WebSocket:
- Same events as web (Story 3.2)
- Show Snackbar: "Disponibilidad actualizada" when slots change
- Animate slot removal/addition

**And** loading states:
- Initial: Shimmer effect on date picker + slot list placeholders (3 skeleton cards)
- Empty state: Illustration + "No hay horarios disponibles"

**And** offline handling (NFR capability):
- If no connection: Show cached availability (last loaded)
- Banner at top: "Sin conexión - Mostrando última disponibilidad conocida"
- Disable request action until connection restored

**Prerequisites:** Story 3.1 (calendar API), Story 1.8 (Flutter foundation)

**Technical Notes:**
- UX section 6.2: Mobile calendar optimized for vertical scrolling
- Use `table_calendar` or `syncfusion_flutter_calendar` package
- NFR-P6: Screen renders in <200ms
- WebSocket via `web_socket_channel` package
- Cache last 7 days of availability in local storage (Hive or SharedPreferences)

---

### Story 3.4: Dentist Profile Quick View

**As a** patient,  
**I want** to see dentist information when browsing availability,  
**So that** I can choose a dentist based on specialty or preference.

**Acceptance Criteria:**

**Given** I'm viewing the availability calendar  
**When** I click/tap on a dentist name or avatar  
**Then** a modal/bottom sheet opens with dentist profile (UX section 4.3.4):

**Profile modal content:**
- Large avatar/photo (placeholder if none)
- Full name: "Dr. María García"
- Specialty: "Odontología General" (FR24)
- Short bio (optional, post-MVP): "15 años de experiencia..."
- Contact (optional, post-MVP): Email, extension

**And** appointment stats (optional):
- "Próxima disponibilidad: Hoy 14:00"
- Patient rating (post-MVP): 4.8 ⭐ (127 reviews)

**And** actions:
- "Ver solo citas con este dentista" button → Filters calendar to this dentist (FR21)
- "Cerrar" button or tap outside to close modal

**And** responsive design:
- Desktop: Centered modal (400px width), overlay background
- Mobile: Bottom sheet slides up from bottom (70% screen height)

**Prerequisites:** Story 3.2/3.3 (calendar UIs)

**Technical Notes:**
- FR24: Show dentist name and specialty
- API: GET `/api/v1/dentists/{id}` for detailed profile
- UX section 4.3.4: Dentist profile modal
- Store dentist preference in localStorage for future sessions (post-MVP)

---


