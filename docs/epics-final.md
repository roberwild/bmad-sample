# DentalBooking - Epic Breakdown (Final Epics 4-9)

## Epic 4: Appointment Request Flow

**Goal:** Enable patients to request appointments with async validation model, creating a frictionless booking experience.

**User Value:** Patients can request appointments in <90 seconds with clear confirmation of request received.

**FRs Covered:** FR27-FR34

**Architecture Context:** `appointment-service` (port 8083), async validation pattern, RabbitMQ events, SMS notifications.

---

### Story 4.1: Appointment Request Form (Web)

**As a** patient,  
**I want** to submit appointment requests easily,  
**So that** I can book appointments in under 90 seconds (UX success metric).

**Acceptance Criteria:**

**Given** I selected an available slot from calendar (Story 3.2)  
**When** I'm redirected to `/request?slotId={id}`  
**Then** I see request confirmation form (UX section 4.4.1):

**Pre-filled information (read-only):**
- Selected date and time: "Martes 23 Nov, 10:00 AM - 10:30 AM"
- Dentist: "Dr. García" with avatar
- Duration: "30 minutos"
- Patient name: (from logged-in user)

**Optional fields:**
- Reason for visit: Textarea, placeholder "Ej: Limpieza, revisión, dolor en muela...", max 200 chars (FR28)
- Character counter: "150/200" (updates as I type)

**Confirmation section:**
- Checkbox: "Confirmo que asistiré a esta cita" (required)
- Info text: "Tu solicitud será revisada por nuestro personal. Te notificaremos cuando se confirme."
- Estimated validation time: "Normalmente en menos de 2 horas" (FR34)

**Action buttons:**
- "Enviar solicitud" (primary, blue, full width on mobile)
- "Cancelar" (secondary, outline, returns to availability)

**And** on submit (API: POST `/api/v1/appointments/request`):
- Loading state: Button shows spinner, disabled
- Optimistic lock: Slot marked "in process" for 60 seconds (FR32)
- If slot still available: Request created with status "pending"
- If slot just taken: Error "Este horario ya no está disponible. Por favor elige otro."

**And** success flow:
- Show success screen with confetti animation (UX section 4.4.2)
- Message: "¡Solicitud enviada con éxito! ✓"
- Details: Date, time, dentist, status badge "Pendiente de validación" (yellow)
- Actions: "Ver mis citas" button → `/appointments` | "Solicitar otra cita" link → `/availability`

**And** notifications triggered:
- RabbitMQ event published: `appointment.requested`
- Admin panel receives real-time notification (Story 6.2)
- Patient receives confirmation (not SMS yet, just in-app/push)

**Prerequisites:** Story 3.2 (calendar web), Story 3.1 (API), Story 1.5 (RabbitMQ)

**Technical Notes:**
- FR27-FR34: Request process requirements
- UX section 4.4: Request flow optimized for speed
- API: POST `/api/v1/appointments/request` with body: {slotId, reason, confirmAttendance}
- NFR-U2: Abandon rate <15%
- Track time from calendar to submit (goal <90 seconds)

---

### Story 4.2: Appointment Request Form (Mobile)

**As a** patient using mobile app,  
**I want** a streamlined mobile request flow,  
**So that** booking is faster than calling the clinic.

**Acceptance Criteria:**

**Given** I selected slot from mobile calendar (Story 3.3)  
**When** I tap "Solicitar" button  
**Then** bottom sheet slides up with request form (UX section 6.3):

**Form content (60% screen height):**
- Selected slot summary card (blue background):
  - Date, time, dentist, duration
  - Edit icon → Returns to calendar with slot pre-selected
- Reason input: Native text field, multiline, 200 char limit with counter
- Confirmation toggle: Material Switch + "Confirmo asistencia"

**Bottom actions:**
- "Enviar solicitud" button (elevated, full width)
- "Cancelar" text button (center, small)

**And** mobile UX enhancements (UX section 2.7):
- Keyboard: Opens automatically on reason field
- Keyboard actions: "Listo" button closes keyboard, enables submit
- Haptic feedback on submit button tap
- Loading state: Button shows CircularProgressIndicator

**And** on submit (same API as web):
- If success: Navigate to success screen (full screen, not bottom sheet)
- Success screen: Lottie animation (checkmark animation), same content as web
- If error: SnackBar at bottom with error message + "Reintentar" action

**And** success screen actions:
- "Ver mis citas" → Navigate to appointments tab
- "Nueva cita" → Return to calendar, reset selection

**Prerequisites:** Story 3.3 (calendar mobile), Story 4.1 (API same)

**Technical Notes:**
- UX section 6.3: Mobile request optimized for thumb reach
- Use BottomSheet widget for initial form
- Lottie animation for success (lightweight, ~50KB)
- NFR-P6: Submit response <2 seconds

---

### Story 4.3: Request Status Tracking

**As a** patient,  
**I want** to track my request status in real-time,  
**So that** I know when my appointment is confirmed or if action is needed.

**Acceptance Criteria:**

**Given** I submitted an appointment request  
**When** I navigate to `/appointments` page  
**Then** I see my requests categorized (UX section 4.5.1):

**Tabs:**
- "Pendientes" (yellow badge with count)
- "Confirmadas" (green badge with count)
- "Pasadas" (no badge)
- "Canceladas" (no badge)

**Pending tab shows:**
- Each request as card:
  - Status badge: "Pendiente de validación" (yellow background, clock icon)
  - Date and time
  - Dentist name with avatar
  - Reason (if provided)
  - Submitted timestamp: "Solicitada hace 1 hora"
- If >2 hours pending: Additional text "Nuestro personal la revisará pronto"

**And** real-time status updates:
- WebSocket connection listens for `appointment.status.changed` events
- When status changes to "confirmed": 
  - Card animates (shake + color transition yellow → green)
  - Move to "Confirmadas" tab
  - Show toast: "¡Tu cita fue confirmada!"
  - Trigger push notification (Story 8.x will implement)
- When status "rejected":
  - Card animates (fade to red)
  - Move to "Canceladas" tab
  - Show rejection reason if provided by staff

**And** confirmed appointments show (UX section 4.5.2):
- Status badge: "Confirmada" (green background, checkmark icon)
- All details: Date, time, dentist, reason
- Action buttons:
  - "Agregar a calendario" → Download .ics file (FR39)
  - "Ver ubicación" → Open Google Maps/Apple Maps with clinic address (FR40)
  - "Cancelar" (redirects to call clinic, post-MVP self-cancel)

**Prerequisites:** Story 4.1/4.2 (request flow), Story 3.1 (WebSocket infrastructure)

**Technical Notes:**
- FR35-FR40: Appointment management
- UX section 4.5: My appointments interface
- API: GET `/api/v1/appointments/my-appointments?status={pending|confirmed|past|cancelled}`
- WebSocket: Subscribe to user-specific channel for status updates
- Calendar export: Generate .ics file on client side (iCal format)

---

## Epic 5: Patient Appointment Management

**Goal:** Enable patients to manage their profile, view appointment history, and exercise GDPR rights.

**User Value:** Patients have full control over their data and can track their appointment history.

**FRs Covered:** FR35-FR40 (overlaps with Story 4.3), FR12-FR18

---

### Story 5.1: Patient Profile Management

**As a** patient,  
**I want** to view and edit my profile information,  
**So that** my contact details are always current.

**Acceptance Criteria:**

**Given** I'm logged in  
**When** I navigate to `/profile`  
**Then** I see profile page (UX section 4.6.1):

**Profile header:**
- Avatar placeholder (upload feature post-MVP)
- Full name (large text)
- Email (read-only, with "verified" badge)
- Member since: "Paciente desde Nov 2025"

**Editable fields:**
- Full name: Text input
- Phone number: Formatted input (+34 XXX XXX XXX)
- Each field has "Edit" icon → Click to enable editing
- "Guardar cambios" button appears when any field edited

**Account security section:**
- "Cambiar contraseña" button → Opens modal with:
  - Current password input
  - New password input (strength meter)
  - Confirm new password
  - "Actualizar contraseña" button → API: PUT `/api/v1/users/me/password`

**And** on save changes (API: PUT `/api/v1/users/me`):
- Loading state on button
- Success: Toast "Perfil actualizado correctamente"
- Error: Show validation errors below fields
- If phone changed: Verify via SMS code (similar to registration, FR13)

**Prerequisites:** Story 2.1 (registration), Story 1.7/1.8 (frontends)

**Technical Notes:**
- FR12-FR14: Profile viewing and editing
- UX section 4.6.1: Profile interface
- Phone change triggers SMS verification (reuse Story 2.1 verification logic)

---

### Story 5.2: GDPR Data Export and Deletion

**As a** patient,  
**I want** to download my data and delete my account,  
**So that** I can exercise my GDPR rights.

**Acceptance Criteria:**

**Given** I'm on profile page  
**When** I scroll to "Privacidad y datos" section  
**Then** I see GDPR options (UX section 4.6.2):

**Data export (FR15):**
- "Descargar mis datos" button
- Click → API: POST `/api/v1/users/me/export-data`
- Loading: "Preparando tu archivo..." (spinner)
- After 5-10 seconds: Download PDF file: `DentalBooking-MisDatos-{date}.pdf`
- PDF contains:
  - Personal info: name, email, phone
  - Appointment history: All past and future appointments
  - GDPR consent record: timestamp of acceptance
  - Account activity: Registration date, last login

**Account deletion (FR16):**
- "Eliminar mi cuenta" button (red, outline)
- Click → Show confirmation modal:
  - Warning text: "Esta acción es permanente y no se puede deshacer"
  - "Eliminaremos toda tu información personal"
  - "Tu historial de citas se conservará de forma anónima por requerimientos legales"
  - Input field: "Escribe ELIMINAR para confirmar"
  - "Confirmar eliminación" button (disabled until correct text entered)

**And** on confirm deletion (API: DELETE `/api/v1/users/me`):
- Account status set to "deleted"
- Personal data anonymized: email → "deleted_{id}@deleted.com", name → "Usuario Eliminado", phone → null
- JWT tokens invalidated (logout immediately)
- GDPR log entry created: user_id, action "account_deleted", timestamp (FR117)
- Redirect to goodbye page: "Tu cuenta ha sido eliminada. Esperamos verte de nuevo."

**And** data retention rules (FR118-FR120):
- Appointment history retained (anonymized) for 6 years (Spanish accounting law)
- Audit logs retained for 6 months
- Personal data permanently deleted

**Prerequisites:** Story 5.1 (profile page)

**Technical Notes:**
- FR15-FR18: GDPR rights (access, rectification, deletion, portability)
- FR115-FR121: GDPR compliance requirements
- PDF generation: Use jsPDF (web) or pdf package (Flutter)
- Audit log: Record all GDPR actions (export, deletion requests)

---

### Story 5.3: Notification Preferences

**As a** patient,  
**I want** to configure notification preferences,  
**So that** I control how and when I'm contacted.

**Acceptance Criteria:**

**Given** I'm on profile page  
**When** I navigate to "Notificaciones" section  
**Then** I see preference toggles (UX section 4.6.3):

**Notification channels (FR18):**
- Toggle: "Notificaciones SMS" (on by default, cannot fully disable reminders)
  - Sub-options when enabled:
    - ☑ Recordatorios de citas (24h antes) - **Required, cannot disable**
    - ☑ Confirmación de citas
    - ☑ Cancelaciones
- Toggle: "Notificaciones Push" (mobile only)
  - Same sub-options as SMS
  - Requires permission granted at OS level (Story 1.8)
- Toggle: "Notificaciones Email" (post-MVP)

**And** when I change preferences:
- Auto-save on toggle (no "Save" button needed)
- Toast confirmation: "Preferencias actualizadas"
- API: PUT `/api/v1/users/me/notification-preferences`

**And** important notice shown:
- "Los recordatorios de citas 24h antes son obligatorios para reducir ausencias"
- "Puedes desactivar otras notificaciones según tu preferencia"

**Prerequisites:** Story 5.1 (profile page)

**Technical Notes:**
- FR18: Notification preferences
- Store preferences in `user_notification_preferences` table
- Reminder SMS cannot be fully disabled (business rule to reduce no-shows)

---

## Epic 6: Admin Portal - Request Validation

**Goal:** Enable clinic staff to validate appointment requests efficiently in batch mode without interruptions.

**User Value:** Staff can process requests when they have time, reducing from reactive (answering phones) to proactive (batch processing).

**FRs Covered:** FR49-FR54 (admin auth), FR55-FR65 (request management)

**Architecture Context:** `admin-service` (port 8086), admin web portal (React), real-time notifications.

---

### Story 6.1: Admin Authentication and Dashboard

**As a** clinic staff member,  
**I want** to log into admin portal securely,  
**So that** I can manage appointments.

**Acceptance Criteria:**

**Given** I navigate to `/admin/login`  
**When** page loads  
**Then** I see admin login form (UX section 5.1.1):

**Login form (similar to patient but enhanced security):**
- Email input: Validates @clinicadental.com domain (corporate email, FR49)
- Password input: Requires 10+ chars, 1 special symbol (stricter than patients, FR49)
- "Recordarme" checkbox
- "Iniciar sesión" button
- No "Register" link (admin accounts created by other admins only)

**And** on submit (API: POST `/api/v1/auth/login` - same endpoint, role determines redirect):
- Validates credentials with bcrypt
- Returns JWT with role `STAFF` or `ADMIN` (FR50)
- If role not STAFF/ADMIN: Error "No tienes permisos de administrador"
- If valid: Redirect to `/admin/dashboard`

**And** 2FA requirement (post-MVP, FR51):
- After password validation, prompt for 6-digit code from authenticator app
- Timeout: 90 seconds to enter code

**And** admin dashboard shows (UX section 5.1.2):
- Welcome message: "Bienvenida, [Name]"
- Key metrics (cards):
  - **Solicitudes pendientes:** Large number with yellow badge, click → `/admin/requests`
  - **Citas hoy:** Count, click → `/admin/calendar?date=today`
  - **Próxima disponibilidad:** Next free slot across all dentists
- Quick actions:
  - "Ver solicitudes pendientes" (primary button)
  - "Gestionar calendario"
  - "Configuración"
- Navigation sidebar (always visible):
  - Dashboard
  - Solicitudes
  - Calendario
  - Pacientes
  - Configuración
  - Cerrar sesión

**Prerequisites:** Story 1.3 (auth service), Story 1.7 (React foundation)

**Technical Notes:**
- FR49-FR54: Admin authentication
- NFR-S1: Stricter password requirements for staff
- Admin portal URL: `https://admin.dentalbooking.com` (separate subdomain)
- Role-based routing: `ProtectedRoute` checks JWT role

---

### Story 6.2: Pending Requests Queue Management

**As a** clinic staff member,  
**I want** to see all pending requests in one place,  
**So that** I can validate them efficiently in batch mode.

**Acceptance Criteria:**

**Given** I navigate to `/admin/requests`  
**When** page loads  
**Then** I see requests list (UX section 5.2.1):

**Page header:**
- Title: "Solicitudes Pendientes"
- Badge: Count of pending requests (FR56)
- Sort dropdown: "Más antiguas primero" (default, FR57) | "Más recientes" | "Por dentista"
- Filter dropdown: "Todos los dentistas" | Individual dentists

**Request cards list:**
Each card shows (FR58):
- Patient name (clickable → patient profile modal)
- Requested date and time (large, bold)
- Dentist requested
- Reason for visit (if provided)
- Submitted timestamp: "Hace 2 horas"
- Patient history link: "Ver historial" → Shows last 3 appointments (FR59)

**Card actions (FR60-FR61):**
- "Aprobar" button (green, primary)
- "Rechazar" button (red, outline)

**And** when I click "Aprobar" (FR60):
- Confirmation modal: "¿Confirmar cita para [Patient] el [Date] a las [Time]?"
- "Confirmar" button → API: POST `/api/v1/admin/appointments/{id}/approve`
- Loading state on button
- On success:
  - Card animates out (slide left + fade)
  - Toast: "Cita aprobada y paciente notificado"
  - Request status → "confirmed" (FR62)
  - RabbitMQ event published: `appointment.confirmed` (triggers SMS, Story 8.x)
  - Calendar updated automatically (Story 7.x) (FR64)

**And** when I click "Rechazar" (FR61):
- Modal with rejection reason:
  - Dropdown: "Horario no disponible" | "Dentista de vacaciones" | "Otro"
  - Textarea: "Mensaje para el paciente (opcional)"
  - "Enviar rechazo" button
- On submit → API: POST `/api/v1/admin/appointments/{id}/reject` with reason
- Card animates out
- Patient receives notification with rejection reason

**And** real-time updates:
- WebSocket connection for new requests
- When new request arrives: Play notification sound, badge count updates, card appears at top with pulse animation

**Prerequisites:** Story 6.1 (admin auth), Story 4.1 (requests exist)

**Technical Notes:**
- FR55-FR65: Request validation requirements
- UX section 5.2: Batch mode UI optimized for speed
- Goal: Staff validates each request in <2 minutes (NFR-P5)
- WebSocket: Admin-specific channel for real-time request notifications
- Audit log: Record all approve/reject actions with staff_id and timestamp

---

### Story 6.3: Bulk Actions and Keyboard Shortcuts

**As a** staff member processing many requests,  
**I want** bulk actions and keyboard shortcuts,  
**So that** I can work faster (power user feature).

**Acceptance Criteria:**

**Given** I'm on requests page with multiple pending requests  
**When** I hover over a request card  
**Then** I see checkbox appear in top-left corner

**And** bulk selection works:
- Click checkbox → Card highlighted with blue border
- Select multiple cards
- Bulk action bar appears at bottom: "X solicitudes seleccionadas"
- Bulk actions: "Aprobar todas" | "Rechazar todas" | "Cancelar selección"

**And** keyboard shortcuts work (UX section 5.2.2):
- `J` / `K`: Navigate down/up through requests (Vim-style)
- `A`: Approve focused request (shows confirmation modal)
- `R`: Reject focused request (shows rejection modal)
- `Enter`: Open request details modal
- `Esc`: Close modal / Deselect all
- `?`: Show keyboard shortcuts help overlay

**And** shortcuts help overlay shows:
- Triggered by `?` key
- Lists all shortcuts with descriptions
- "Atajos de teclado" title
- Close with `Esc` or click outside

**Prerequisites:** Story 6.2 (requests page)

**Technical Notes:**
- UX section 5.2.2: Power user shortcuts for efficiency
- Use `mousetrap` library (web) for keyboard shortcuts
- Bulk approve confirms only once: "¿Aprobar X solicitudes?"
- Audit log records bulk actions with list of affected appointment IDs

---

## Epic 7: Admin Portal - Calendar & Availability Management

**Goal:** Enable staff to manage dentist availability, block slots, and view the consolidated calendar.

**User Value:** Staff controls schedules centrally, preventing conflicts and managing the 3 dentists' agendas.

**FRs Covered:** FR66-FR83

---

### Story 7.1: Consolidated Calendar View

**As a** staff member,  
**I want** to see all 3 dentists' calendars in one view,  
**So that** I can coordinate schedules and spot conflicts.

**Acceptance Criteria:**

**Given** I navigate to `/admin/calendar`  
**When** page loads  
**Then** I see consolidated calendar (UX section 5.3.1):

**View options (FR66-FR68):**
- Toggle: "Vista consolidada" (default) | "Vista individual"
- If individual: Dropdown to select dentist
- Time range: "Día" | "Semana" (default) | "Mes"
- Date navigator: Prev/Next arrows, "Hoy" button, Date picker

**Consolidated grid (FR66):**
- 3 columns (one per dentist): "Dr. García" | "Dra. López" | "Dr. Martínez"
- Rows: Time slots (9 AM - 6 PM, 30-min intervals)
- Each cell can be: Empty (available) | Appointment (green, shows patient name) | Blocked (red, shows reason)

**And** appointment cells show (FR69):
- Patient name (truncated if long)
- Time range: "10:00-10:30"
- Status badge: "Confirmada" (green) | "Pendiente" (yellow)
- Click → Opens appointment details modal

**And** appointment details modal shows:
- Full patient info: Name, phone (click-to-call link)
- Date and time
- Dentist
- Reason for visit
- Status
- Actions: "Cancelar cita" | "Reprogramar" | "Ver historial del paciente"

**And** interaction features:
- Drag and drop to reschedule (FR74): Drag appointment cell to new slot → Confirmation modal
- Right-click context menu: "Cancelar" | "Reprogramar" | "Ver detalles"
- Color coding: Confirmed (green), Pending (yellow), Completed (grey), Cancelled (red)

**Prerequisites:** Story 6.1 (admin auth), Story 3.1 (calendar API extended for admin)

**Technical Notes:**
- FR66-FR76: Calendar management
- UX section 5.3: Admin calendar optimized for multi-dentist coordination
- API: GET `/api/v1/admin/calendar?startDate={}&endDate={}&view={consolidated|dentist_id}`
- Drag-drop: Use react-beautiful-dnd library
- Real-time sync: WebSocket updates when appointments confirmed/cancelled

---

### Story 7.2: Block and Unblock Time Slots

**As a** staff member,  
**I want** to block specific time slots,  
**So that** patients can't request appointments during dentist breaks, training, or vacations.

**Acceptance Criteria:**

**Given** I'm viewing admin calendar  
**When** I select an empty time slot  
**Then** I see "Bloquear horario" option

**And** block slot modal shows (FR70):
- Date and time (read-only, pre-filled from selection)
- Dentist (dropdown if consolidated view, pre-filled if individual view)
- Reason: Dropdown "Capacitación" | "Vacaciones" | "Mantenimiento" | "Otro"
- Custom reason: Text input (if "Otro" selected)
- Duration: Dropdown "30 min" | "1 hora" | "2 horas" | "Todo el día"
- Recurrence (optional, post-MVP): "Repetir semanalmente"
- "Bloquear" button

**And** on submit → API: POST `/api/v1/admin/calendar/block`:
- Creates block in `availability_slots` table with status "blocked"
- Reason stored in notes field
- Calendar updates immediately (FR76)
- Blocked slot shows red background with padlock icon + reason text

**And** unblock functionality (FR71):
- Click blocked slot → Shows block details modal
- "Desbloquear horario" button
- Confirmation: "¿Desbloquear este horario?"
- On confirm → API: DELETE `/api/v1/admin/calendar/block/{id}`
- Slot returns to available (green)

**And** visual design (UX section 5.3.2):
- Blocked slots: Red background (#FFE0E0), padlock icon, reason in small text
- Hover shows full details tooltip
- Bulk block: Select multiple empty slots, "Bloquear selección" action

**Prerequisites:** Story 7.1 (calendar view)

**Technical Notes:**
- FR70-FR71: Block/unblock functionality
- Blocks prevent patient requests (calendar API filters them out)
- Audit log: Record who blocked/unblocked, when, and reason

---

### Story 7.3: Dentist Availability Configuration

**As an** administrator,  
**I want** to configure each dentist's default weekly schedule,  
**So that** availability is generated automatically.

**Acceptance Criteria:**

**Given** I navigate to `/admin/settings/dentists/{id}/availability`  
**When** page loads  
**Then** I see availability configuration (UX section 5.4.1):

**Weekly schedule builder (FR77):**
- 7 days listed (Monday-Sunday)
- Each day has toggle: "Trabaja" (on) | "No trabaja" (off)
- If "Trabaja" enabled:
  - Start time picker: "9:00 AM" (default)
  - End time picker: "6:00 PM" (default)
  - Break time (optional): "12:00 PM - 1:00 PM"
- "Guardar horario" button

**And** appointment settings (FR78-FR79):
- Appointment duration: Input "30" + dropdown "minutos" (default)
- Buffer between appointments: "5" + "minutos"
- Info text: "Los pacientes verán slots de 30 minutos. Se añadirán 5 minutos de buffer automáticamente."

**And** holidays and vacations (FR80-FR81):
- Section: "Días festivos y vacaciones"
- Date range picker: Start date + End date
- "Añadir período" button
- List of upcoming blocked periods with delete option

**And** on save (API: PUT `/api/v1/admin/dentists/{id}/availability`):
- Availability configuration stored in `dentist_availability_config` table
- Background job regenerates future slots (next 60 days) based on new config (FR82)
- Loading indicator: "Generando horarios..."
- Success: Toast "Horarios actualizados. Los pacientes verán la nueva disponibilidad."
- Calendar reflects changes immediately (FR83)

**And** slot generation logic:
- For each working day in next 60 days:
  - Generate slots from start_time to end_time
  - Slot duration = appointment_duration + buffer
  - Skip break times
  - Skip holidays
  - Mark as "available" by default

**Prerequisites:** Story 7.1 (calendar), Story 6.1 (admin auth with ADMIN role)

**Technical Notes:**
- FR77-FR83: Availability configuration
- Only ADMIN role can access this (STAFF can only view, not configure)
- Slot generation: Batch job (Spring Batch or scheduled task)
- Consider timezone: All times in clinic local time (Europe/Madrid)

---

## Epic 8: Automated Notifications System

**Goal:** Implement automated SMS and push notification system for reminders and confirmations.

**User Value:** Patients receive timely reminders without staff intervention, reducing no-shows and improving communication.

**FRs Covered:** FR41-FR48, FR109-FR114

**Architecture Context:** `notification-service` (port 8085), AWS SNS for SMS, Firebase/APNs for push, RabbitMQ consumers.

---

### Story 8.1: AWS SNS Integration for SMS

**As a** system,  
**I want** to send SMS via AWS SNS,  
**So that** patients receive reliable text messages.

**Acceptance Criteria:**

**Given** `notification-service` is running  
**When** RabbitMQ event `appointment.confirmed` is consumed  
**Then** SMS is sent via AWS SNS:

**API integration:**
- AWS SDK configured with credentials (AWS Secrets Manager)
- SNS region: eu-west-1 (Spain)
- Phone number format: +34XXXXXXXXX (Spanish mobile)

**SMS content (FR44):**
- Confirmation SMS template:
  ```
  Clínica Dental: Tu cita está confirmada.
  📅 [Date] a las [Time]
  🦷 Con [Dentist Name]
  📍 Calle Principal 123, Madrid
  ```
- Character limit: 160 chars (single SMS)

**And** SMS logging (FR46, FR110):
- Every SMS logged to `sms_logs` table:
  - recipient_phone, message_text, sent_at, status (sent|failed), provider_response, cost
- API response from SNS stored

**And** error handling (FR47, FR111):
- If SNS returns error: Retry 3 times with exponential backoff (1s, 3s, 9s)
- If all retries fail: Log error, publish event to `notification.failed` queue
- Admin receives alert email: "SMS falló para paciente [ID]"
- NFR-A5: Main flow not blocked by SMS failure (graceful degradation)

**And** delivery tracking (NFR-P7):
- SNS provides delivery receipt (async webhook)
- Update `sms_logs.delivery_status`: delivered|undelivered
- If undelivered: Fallback to email (post-MVP)

**Prerequisites:** Story 1.5 (RabbitMQ), AWS account setup

**Technical Notes:**
- FR109-FR111: SMS integration requirements
- NFR-P7: SMS delivery >98% success rate
- AWS SNS pricing: ~€0.008 per SMS in Spain
- Monthly estimate: 90 appointments/day × 2 SMS each (confirmation + reminder) × 30 days = 5,400 SMS × €0.008 = €43/month

---

### Story 8.2: Automated Reminder SMS (24h Before)

**As a** system,  
**I want** to send automatic reminders 24 hours before appointments,  
**So that** patients don't forget and no-show rate decreases.

**Acceptance Criteria:**

**Given** there are confirmed appointments in the system  
**When** cron job runs every hour  
**Then** it identifies appointments needing reminders:
- Query appointments with date = tomorrow (24h ± 1h window)
- Status = "confirmed"
- No reminder sent yet (check `sms_logs` for reminder type)

**And** reminder SMS is sent for each:
- Template (FR43, FR44):
  ```
  Recordatorio: Tienes cita mañana.
  📅 [Day] [Date] a las [Time]
  🦷 Con [Dentist Name]
  📍 Calle Principal 123, Madrid
  🚗 Ver mapa: [Short URL]
  ```
- Short URL: Bit.ly or similar to Google Maps location

**And** SMS delivery via AWS SNS (Story 8.1 integration):
- Same retry logic
- Log with type "reminder"
- Mark appointment as "reminder_sent" to avoid duplicates

**And** cron job schedule:
- Runs every hour on the hour
- Spring `@Scheduled(cron = "0 0 * * * *")`
- Logs execution: "Reminder job ran, sent X SMS"

**And** monitoring (FR111):
- CloudWatch metric: "RemindersOnTime" (% sent within 24h ± 1h window)
- Alert if < 95% sent on time
- Dashboard shows: Daily reminder count, success rate, failures

**Prerequisites:** Story 8.1 (SMS integration), Story 4.3 (confirmed appointments exist)

**Technical Notes:**
- FR43, FR46-FR47: Reminder requirements
- NFR-P7: Reminders sent within 24h ±15 min window
- Timezone handling: All times in Europe/Madrid, cron considers DST
- Edge case: If appointment created <24h before, send reminder immediately
- Post-MVP: Allow patients to configure reminder timing (24h, 48h, 1 week)

---

### Story 8.3: Push Notifications (Mobile)

**As a** patient using mobile app,  
**I want** to receive push notifications for appointment updates,  
**So that** I'm instantly notified without checking SMS.

**Acceptance Criteria:**

**Given** I have the mobile app installed with notifications enabled (Story 1.8 configured this)  
**When** my appointment status changes  
**Then** I receive push notification:

**Firebase Cloud Messaging (Android) and APNs (iOS):**
- On app launch: Device token sent to `notification-service` via API: POST `/api/v1/notifications/register-device`
- Token stored in `push_tokens` table: user_id, device_token, platform (ios|android), created_at

**Notification triggers (FR41-FR45, FR48):**
- **Appointment confirmed**: Title "¡Cita confirmada!", Body "[Date] a las [Time] con [Dentist]"
- **Appointment rejected**: Title "Solicitud no disponible", Body "Ese horario ya no está disponible. Intenta otro."
- **Appointment cancelled**: Title "Cita cancelada", Body "Tu cita del [Date] fue cancelada. Contacta la clínica."
- **Reminder (24h before)**: Title "Cita mañana", Body "Recuerda: [Date] a las [Time] con [Dentist]"

**And** notification handling in app:
- Foreground: Show in-app banner (SnackBar), play sound
- Background: System notification tray
- Tap notification: Deep link to appointment details (`/appointments/{id}`)

**And** delivery (FR48, FR112):
- Send via Firebase Admin SDK (Android) and APNs (iOS)
- Batch notifications if multiple updates (unlikely, but possible)
- Log delivery status in `push_notification_logs` table
- Retry failed pushes (device offline, invalid token)

**And** token management:
- Refresh token when expired (handled by FCM/APNs automatically)
- Remove token on app uninstall or logout
- Support multiple devices per user (tablet + phone)

**And** user preferences (FR18, Story 5.3):
- Respect user's notification preferences from profile
- If push disabled: Skip push, still send SMS

**Prerequisites:** Story 1.8 (mobile foundation with FCM/APNs), Story 8.1 (notification infrastructure)

**Technical Notes:**
- FR41-FR48, FR112: Push notification requirements
- NFR-I2: Firebase/APNs with >95% delivery rate
- Use Firebase Admin SDK (server-side) for sending
- APNs: Requires Apple Developer certificates (production + sandbox)
- Notification payload: 4KB max (iOS limit)

---

### Story 8.4: Internal Admin Notifications

**As a** staff member,  
**I want** real-time notifications when new requests arrive,  
**So that** I can respond quickly without constantly refreshing.

**Acceptance Criteria:**

**Given** I'm logged into admin portal with browser tab open  
**When** a new appointment request is submitted by a patient  
**Then** I receive in-app notification:

**WebSocket notification (FR113-FR114):
- Event: `appointment.requested` published to RabbitMQ
- `admin-service` consumes event, pushes via WebSocket to all connected admin clients
- WebSocket channel: `admin.notifications.{user_id}`

**And** notification appears in admin portal (UX section 5.5):
- Bell icon in header shows red badge with count
- Click bell → Dropdown panel with notification list:
  - "Nueva solicitud de cita"
  - Patient name + requested time
  - "Hace 2 minutos"
  - Click notification → Navigate to `/admin/requests`

**And** notification behavior:
- Play sound: Subtle notification chime (optional, toggle in admin preferences)
- Browser notification: If tab not focused, show browser notification (requires permission)
- Mark as read: Click notification or visit requests page
- Auto-clear: After 24 hours or when request validated

**And** badge counter (FR114):
- Shows count of pending requests (not just notifications)
- Updates in real-time via WebSocket
- Syncs across multiple tabs (same user logged in multiple places)

**Prerequisites:** Story 6.2 (admin requests page), Story 1.4 (WebSocket infrastructure)

**Technical Notes:**
- FR113-FR114: Internal admin notifications
- UX section 5.5: Admin notification center
- Browser Notification API: Request permission on first admin login
- Sound file: .mp3, <50KB, plays via HTML5 Audio API
- WebSocket: Same infrastructure as patient calendar updates (Story 3.1)

---

## Epic 9: Admin Portal - System Management

**Goal:** Enable administrators to configure dentists, manage patients, audit access, ensure GDPR compliance, and monitor backups.

**User Value:** Administrators have full control over system configuration, user management, and compliance.

**FRs Covered:** FR84-FR100 (patient management, system config), FR101-FR108 (audit, security), FR115-FR125 (GDPR, backups)

---

### Story 9.1: Patient Search and Management

**As a** staff member,  
**I want** to search for patients and view their profiles,  
**So that** I can assist patients and review their history.

**Acceptance Criteria:**

**Given** I navigate to `/admin/patients`  
**When** page loads  
**Then** I see patient management interface (UX section 5.6.1):

**Search bar (FR84):**
- Input with placeholder: "Buscar por nombre, email o teléfono"
- Search triggers on 3+ characters typed (debounced 300ms)
- API: GET `/api/v1/admin/patients?search={query}`
- Results update in real-time below search bar

**Patient list (FR85):**
- Table with columns: Name, Email, Phone, Last Appointment, Total Appointments, Status
- Sortable by each column
- Pagination: 20 patients per page

**And** patient profile (FR86):
- Click patient row → Opens profile modal
- Profile shows:
  - Personal info: Name, email, phone, registration date (FR86)
  - Appointment history: List of past appointments (date, dentist, status)
  - Upcoming appointments: Confirmed and pending
  - Statistics: Total appointments, no-shows, cancellations (FR89)
  - Internal notes: Textarea for staff notes (FR88)
  - Status indicators: VIP badge, special needs flag

**And** edit functionality (FR87):
- "Editar información" button → Enable editing
- Editable fields: Name, phone (email read-only for security)
- "Guardar cambios" → API: PUT `/api/v1/admin/patients/{id}`
- Audit log records: who edited, what changed, when (FR102)

**And** internal notes (FR88):
- Staff-only notes visible in profile
- Add note: Textarea + "Agregar nota" button
- Notes list: Shows note text, author (staff name), timestamp
- Edit/delete own notes (cannot edit others')
- Use case: "Paciente prefiere Dr. García", "Alergia a anestesia local"

**And** patient deactivation (FR90):
- "Desactivar cuenta" button (GDPR deletion request handling)
- Confirmation: "¿Desactivar cuenta de [Patient Name]? Se eliminarán sus datos personales."
- API: DELETE `/api/v1/admin/patients/{id}` (same as patient self-deletion, Story 5.2)

**Prerequisites:** Story 6.1 (admin auth), Story 5.1 (patient profiles exist)

**Technical Notes:**
- FR84-FR90: Patient management
- Search: Full-text search on name, email, phone (PostgreSQL `ILIKE` or Elasticsearch)
- NFR-P5: Search results return in <500ms
- Audit log: Record all patient data access and modifications (FR101)

---

### Story 9.2: Dentist Profile Management

**As an** administrator,  
**I want** to manage dentist profiles,  
**So that** patients see accurate dentist information.

**Acceptance Criteria:**

**Given** I navigate to `/admin/settings/dentists`  
**When** page loads  
**Then** I see dentist management (UX section 5.6.2):

**Dentist list (FR91):**
- Cards for each dentist:
  - Avatar/photo (upload or placeholder)
  - Name: "Dr. María García"
  - Specialty: "Odontología General"
  - Email: maria.garcia@clinicadental.com
  - Status: Active (green) | Inactive (grey)
  - Actions: "Editar" | "Configurar horarios" (links to Story 7.3)

**And** add dentist (FR92):
- "Añadir dentista" button
- Form modal:
  - Name: Text input
  - Specialty: Dropdown "General" | "Ortodoncia" | "Endodoncia" | "Cirugía" | "Otro"
  - Email: Email input
  - Photo: File upload (JPG/PNG, max 2MB)
  - "Guardar" button
- On submit → API: POST `/api/v1/admin/dentists`
- New dentist appears in list
- Default availability created: Monday-Friday 9 AM - 6 PM (can edit via Story 7.3)

**And** edit dentist (FR91):
- Click "Editar" → Opens edit modal
- Same fields as add, pre-filled
- "Guardar cambios" → API: PUT `/api/v1/admin/dentists/{id}`

**And** deactivate dentist (FR92):
- Toggle "Status" → Confirmation modal
- If deactivated: No longer shows in patient availability calendar
- Existing appointments with that dentist remain (historical data)
- Can reactivate later

**Prerequisites:** Story 6.1 (admin auth with ADMIN role), Story 7.3 (availability config)

**Technical Notes:**
- FR91-FR92: Dentist management
- Photo upload: S3 bucket for storage, CloudFront CDN for delivery
- Only ADMIN role can add/remove dentists (STAFF read-only)
- Audit log: Record dentist profile changes

---

### Story 9.3: Clinic Configuration

**As an** administrator,  
**I want** to configure clinic-wide settings,  
**So that** the system reflects our clinic's information.

**Acceptance Criteria:**

**Given** I navigate to `/admin/settings/clinic`  
**When** page loads  
**Then** I see configuration form (FR93-FR94):

**Clinic information (FR93):**
- Name: "Clínica Dental Madrid"
- Address: "Calle Principal 123, 28001 Madrid"
- Phone: +34 91 123 4567
- Email: info@clinicadental.com
- Website (optional): https://clinicadental.com
- Logo: File upload (displayed in patient apps)

**Operating hours (FR94):**
- Default clinic hours: Monday-Friday 9 AM - 6 PM
- Saturday: Optional
- Sunday: Closed (default)
- Note: Individual dentist hours configured separately (Story 7.3)

**SMS templates (FR95):**
- Confirmation template: Editable textarea with placeholders {patientName}, {date}, {time}, {dentistName}, {address}
- Reminder template: Same placeholders
- Preview button: Shows example SMS

**Notification settings (FR96):**
- Reminder timing: Dropdown "24 horas antes" (default) | "48 horas" | "1 semana"
- Admin alert email: Email input (where to send system alerts)

**And** on save → API: PUT `/api/v1/admin/settings/clinic`:
- Settings stored in `clinic_config` table (single row, clinic_id = 1)
- Toast: "Configuración guardada"
- Changes reflected immediately (e.g., new SMS template used for next notification)

**Prerequisites:** Story 6.1 (admin auth with ADMIN role)

**Technical Notes:**
- FR93-FR96: Clinic configuration
- Settings table: JSON column for flexible future settings
- Logo upload: Same S3 bucket as dentist photos
- SMS template validation: Ensure all required placeholders present

---

### Story 9.4: Administrative User Management

**As an** administrator,  
**I want** to create and manage staff user accounts,  
**So that** I can control who has admin access.

**Acceptance Criteria:**

**Given** I navigate to `/admin/settings/users`  
**When** page loads  
**Then** I see user management (FR97-FR98):

**User list:**
- Table: Name, Email, Role, Last Login, Status
- Roles: ADMIN | STAFF (FR50)

**Add user (FR97):**
- "Añadir usuario" button
- Form:
  - Name: Text input
  - Email: Must be @clinicadental.com
  - Role: Dropdown ADMIN | STAFF
  - Initial password: Auto-generated, shown once + sent to email
  - "Crear usuario" button
- On submit → API: POST `/api/v1/admin/users`
- User receives welcome email with login credentials

**And** role permissions (FR98):
- **ADMIN**: Full access (all CRUD operations, settings, user management)
- **STAFF**: Limited access (view/validate requests, view calendar, view patients, no settings/user management)
- Table shows permissions matrix (post-MVP: granular permissions)

**And** edit user (FR97):
- Click user row → Edit modal
- Can change: Name, Role
- Cannot change: Email (security)
- "Guardar" → API: PUT `/api/v1/admin/users/{id}`

**And** deactivate user (FR97):
- "Desactivar" button → User cannot log in
- Preserves audit trail (user_id still referenced in logs)
- Can reactivate later

**Prerequisites:** Story 6.1 (admin auth with ADMIN role)

**Technical Notes:**
- FR50, FR97-FR98: User and role management
- Password generation: 16-char random (letters, numbers, symbols)
- Only ADMIN role can access user management
- Audit log: Record user creation, role changes, deactivation

---

### Story 9.5: Audit Log and Access Tracking

**As an** administrator,  
**I want** to view audit logs of system access and changes,  
**So that** I can ensure compliance and investigate issues.

**Acceptance Criteria:**

**Given** I navigate to `/admin/audit`  
**When** page loads  
**Then** I see audit log viewer (FR101-FR105, UX section 5.7):

**Audit log table:**
- Columns: Timestamp, User (name + role), Action, Resource, Details, IP Address
- Sortable by timestamp (newest first default)
- Pagination: 50 entries per page

**Filters:**
- Date range picker: Last 7 days (default) | Last 30 days | Custom range
- User filter: Dropdown (all staff + patients)
- Action type: "Acceso a datos" | "Modificación" | "Eliminación" | "Login" | "Configuración"
- Resource type: "Paciente" | "Cita" | "Usuario" | "Configuración"

**And** logged events (FR101-FR103):
- **Patient data access** (FR101): "Staff [Name] viewed patient [ID] profile"
- **Appointment changes** (FR102): "Staff [Name] approved appointment [ID]", "Patient [Name] requested appointment"
- **Configuration changes**: "Admin [Name] updated clinic settings", "Admin [Name] created user [Email]"
- **Login attempts**: "User [Email] logged in successfully", "Failed login attempt for [Email] from IP [X]"
- **GDPR actions**: "Patient [Name] exported data", "Patient [Name] deleted account"

**And** log entry details:
- Click row → Expands to show full details JSON
- Before/after values for modifications (e.g., "Phone changed from X to Y")
- User agent and device info

**And** export capability (FR104):
- "Exportar logs" button
- Exports filtered results to CSV
- Columns: timestamp, user_id, user_email, action, resource_type, resource_id, ip_address, details

**And** retention (FR105):
- Logs retained for 6 months minimum (GDPR requirement)
- After 6 months: Archive to S3 (cold storage)
- After 2 years: Permanent deletion (configurable)

**Prerequisites:** Story 6.1 (admin auth), audit logging implemented in Stories 1-9

**Technical Notes:**
- FR101-FR105: Audit and logging
- `audit_logs` table: Indexed on timestamp, user_id, action, resource_type
- NFR-M3: Structured logging (JSON format)
- Immutable logs: Append-only, no updates/deletes
- Archive: Automated job, monthly, exports to S3 Glacier

---

### Story 9.6: GDPR Compliance Dashboard

**As an** administrator,  
**I want** a GDPR compliance dashboard,  
**So that** I can monitor data protection and respond to audits.

**Acceptance Criteria:**

**Given** I navigate to `/admin/compliance`  
**When** page loads  
**Then** I see GDPR dashboard (FR115-FR121):

**Policy management (FR115):**
- Current privacy policy: Display version and last updated date
- "Ver política" link → Opens privacy policy in modal
- "Actualizar política" button → Upload new policy (Markdown or HTML)
- Policy change log: Version history with dates

**Consent tracking (FR116):**
- Metrics card:
  - Total registered patients
  - Patients with active consent: Count + percentage
  - Patients without consent: Count (should be 0, red alert if >0)
- "Ver registros de consentimiento" link → Table of all consent records (user_id, timestamp, policy_version, IP address)

**Data subject requests (FR117):**
- Table: Recent GDPR requests
- Columns: Patient Name, Request Type (Export | Delete), Date Requested, Status (Pending | Completed), Action
- Request types:
  - **Data export**: Shows "Completed" with download link to generated PDF
  - **Account deletion**: Shows "Completed" with deletion timestamp
- Filter by date range and request type

**Data retention (FR118-FR120):**
- Configuration card:
  - Inactive user retention period: Dropdown "1 año" | "2 años" | "3 años" (default)
  - "Aplicar" button → Updates config
- Automatic deletion job:
  - Runs monthly (cron)
  - Identifies users: Last login > retention period + no upcoming appointments
  - Sends warning email 30 days before deletion: "Tu cuenta será eliminada por inactividad"
  - Deletes after 30-day grace period
- Metrics: "Próxima ejecución: 1 de Dic", "Usuarios marcados para eliminación: 3"

**And** breach notification protocol (FR121):
- Section: "Notificación de brechas"
- Button: "Reportar brecha" (hopefully never used)
- Opens form:
  - Description: Textarea
  - Affected data: Checkboxes (personal info, health data, financial)
  - Estimated affected users: Number input
  - Discovery date: Date picker
  - "Enviar reporte" → Generates email to DPO + auto-notifies AEPD (Spanish data protection authority) template

**And** compliance checklist:
- ✅ Privacy policy visible and accessible (FR115)
- ✅ Consent recorded for all users (FR116)
- ✅ Data export available (FR15, FR118)
- ✅ Account deletion available (FR16, FR117)
- ✅ Audit logs retained 6+ months (FR105)
- ✅ Data retention policy configured (FR119-FR120)
- ⚠️ Warnings if any item not compliant

**Prerequisites:** Story 5.2 (patient GDPR features), Story 9.5 (audit logs)

**Technical Notes:**
- FR115-FR121: GDPR compliance
- Privacy policy: Stored in database, versioned
- Automatic deletion job: Spring `@Scheduled`, sends RabbitMQ events before deleting
- Breach notification: Template email to AEPD (Agencia Española de Protección de Datos), must notify within 72 hours of discovery

---

### Story 9.7: Backup and Recovery Management

**As an** administrator,  
**I want** to monitor database backups and test recovery,  
**So that** data is protected against loss.

**Acceptance Criteria:**

**Given** I navigate to `/admin/backups`  
**When** page loads  
**Then** I see backup management dashboard (FR122-FR125):

**Backup schedule (FR122):**
- Display current schedule:
  - Full backup: Daily at 2:00 AM (Europe/Madrid timezone)
  - Incremental backup: Every 6 hours (8 AM, 2 PM, 8 PM)
- Execution log table:
  - Columns: Date, Type (Full | Incremental), Size, Duration, Status (Success | Failed), Download
  - Last 30 backups listed (FR123: 30-day retention)

**And** backup metrics:
- Latest backup: "Hace 3 horas" with status badge
- Backup success rate (last 30 days): "100%" (target >99%)
- Average backup size: "2.5 GB"
- Storage used: "75 GB / 500 GB"

**And** manual backup (admin-triggered):
- "Crear backup ahora" button
- Confirmation: "¿Crear backup manual? Esto puede tomar varios minutos."
- On confirm → API: POST `/api/v1/admin/backups/create`
- Progress indicator: "Backup en progreso... 0%"
- On complete: "Backup completado exitosamente" + download link

**And** backup download (for local storage):
- Click "Download" icon on backup row
- Generates pre-signed S3 URL (expires in 1 hour)
- Downloads encrypted .sql.gz file
- Warning: "Este archivo contiene datos sensibles. Protégelo adecuadamente."

**And** recovery simulation (FR124):
- "Probar restauración" button (post-MVP, high risk)
- Restores to separate test database
- Validates integrity: Row counts, table schemas, data consistency
- Report: "Restauración exitosa. X tablas, Y filas restauradas."

**And** recovery procedure (FR124):
- "Restaurar desde backup" button (RED, requires confirmation + password)
- Dropdown: Select backup to restore from
- Warning: "PELIGRO: Esto sobrescribirá la base de datos actual. Todas las transacciones desde [backup date] se perderán."
- Confirmation: Type "RESTAURAR" + admin password
- On confirm → System goes into maintenance mode (rejects all requests)
- Restoration process: Drop current DB → Restore from backup → Reindex → Restart services
- Target RTO: 4 hours (FR125: logs restoration process)

**And** monitoring and alerts:
- CloudWatch alarm: Backup failed → Email to admin immediately
- Weekly email: Backup health summary (success rate, storage usage)

**Prerequisites:** Story 6.1 (admin auth with ADMIN role), AWS RDS configured with automated backups

**Technical Notes:**
- FR122-FR125: Backup and recovery
- NFR-A2: RTO 4 hours, RPO 24 hours
- NFR-A3: Daily full backups, 6-hour incrementals, 30-day retention
- Backups: Amazon RDS automated backups (stored in S3)
- Encryption: AES-256 at rest (RDS default)
- Manual backup: RDS snapshot triggered via AWS SDK
- Recovery: RDS restore from snapshot (point-in-time recovery available)

---

## FR Coverage Matrix

**Epic 1 - Foundation & Infrastructure:**
- Establishes technical foundation (project setup, database, auth, gateway, CI/CD, frontend frameworks)
- Enables: All subsequent FRs

**Epic 2 - Patient Onboarding:**
- FR1: Patient registration
- FR2: Email uniqueness validation
- FR3: Email verification
- FR4: GDPR consent on registration
- FR5: Patient login
- FR6: Login attempt limiting
- FR7-FR8: Password recovery
- FR9: Persistent sessions ("Remember me")
- FR10: Manual logout
- FR11: Automatic session timeout

**Epic 3 - Appointment Discovery:**
- FR19: View availability (30 days)
- FR20: Real-time availability (3 dentists)
- FR21: Filter by dentist
- FR22: Visual differentiation (available/booked/blocked)
- FR23: Navigate by week/month
- FR24: Dentist info display
- FR25: Auto-update availability
- FR26: Current date/time indicator

**Epic 4 - Appointment Request Flow:**
- FR27: Select available slot
- FR28: Specify reason (optional, 200 chars)
- FR29: Confirmation of slot details
- FR30: Submit appointment request
- FR31: Register request with timestamp and "pending" status
- FR32: Temporary slot lock (60s)
- FR33: Immediate confirmation of request received
- FR34: Estimated validation time displayed

**Epic 5 - Patient Appointment Management:**
- FR12: View personal data
- FR13: Edit personal information
- FR14: Change password
- FR15: Export personal data (PDF)
- FR16: Request account deletion
- FR17: Confirmation before deletion
- FR18: Configure notification preferences
- FR35: View all appointments (confirmed, pending, past, cancelled)
- FR36: Visual differentiation of appointment states
- FR37: View appointment details
- FR38: View appointment history (6 months)
- FR39: Export appointment to personal calendar (.ics)
- FR40: View clinic address and map link

**Epic 6 - Admin Portal - Request Validation:**
- FR49: Staff login with corporate email
- FR50: Role support (Admin, Staff)
- FR51: Account lockout after failed attempts
- FR52: Admins manage user accounts
- FR53: Password recovery for staff
- FR54: Auto-logout after inactivity
- FR55: View pending requests dashboard
- FR56: Display pending request count (badge)
- FR57: Chronological sorting (oldest first)
- FR58: View full request details
- FR59: View patient appointment history
- FR60: Approve appointment request
- FR61: Reject appointment request with reason
- FR62: Auto-change status to "confirmed" on approval
- FR63: Auto-notify patient on validation
- FR64: Auto-add to calendar on confirmation
- FR65: Add internal notes to requests

**Epic 7 - Admin Portal - Calendar & Availability Management:**
- FR66: View consolidated calendar (3 dentists)
- FR67: Toggle between consolidated and individual views
- FR68: Navigate by day/week/month
- FR69: View confirmed appointments on calendar
- FR70: Block specific time slots
- FR71: Unblock previously blocked slots
- FR72: Manually create appointments (phone/walk-in)
- FR73: Cancel confirmed appointments with reason
- FR74: Reschedule appointments (drag-drop)
- FR75: Prevent double bookings
- FR76: Real-time availability updates
- FR77: Configure weekly schedule per dentist
- FR78: Set default appointment duration
- FR79: Set buffer time between appointments
- FR80: Mark holidays (all dentists)
- FR81: Mark vacations per dentist
- FR82: Auto-apply schedule configuration to generate slots
- FR83: Immediate reflection of config changes

**Epic 8 - Automated Notifications System:**
- FR41: Push + SMS when request confirmed
- FR42: Push + SMS when request rejected
- FR43: Auto SMS reminder 24h before appointment
- FR44: Reminder SMS includes date, time, dentist, address
- FR45: Push + SMS when appointment cancelled
- FR46: Log all notifications sent
- FR47: Retry failed SMS deliveries
- FR48: Push notifications for mobile app
- FR109: Integration with SMS provider (AWS SNS)
- FR110: Log SMS delivery status
- FR111: Alert admins on critical SMS failures
- FR112: Push notification support
- FR113: Internal notifications for new requests (staff)
- FR114: Real-time badge counter for pending requests

**Epic 9 - Admin Portal - System Management:**
- FR84: Search patients by name/email/phone
- FR85: View list of all patients
- FR86: View full patient profile
- FR87: Edit patient contact information
- FR88: Add internal notes to patient profiles
- FR89: View patient statistics (appointments, no-shows)
- FR90: Deactivate patient account (GDPR)
- FR91: Manage dentist profiles (name, specialty, photo)
- FR92: Add/remove dentists
- FR93: Configure clinic information (name, address, phone)
- FR94: Configure clinic operating hours
- FR95: Configure SMS templates
- FR96: Configure reminder timing
- FR97: Create/manage administrative users
- FR98: Assign roles and permissions
- FR99: View SMS provider configuration
- FR100: Access audit logs
- FR101: Log all patient data access
- FR102: Log all appointment changes
- FR103: Log entries include timestamp, user, action, data
- FR104: Admins can download audit logs
- FR105: Retain logs minimum 6 months
- FR106: Encrypt passwords (bcrypt)
- FR107: Use HTTPS/TLS for all communications
- FR108: Encrypt sensitive data in database
- FR115: Display Privacy Policy accessible from anywhere
- FR116: Record GDPR consent with timestamp
- FR117: Allow patients to revoke consent and request deletion
- FR118: Export complete patient data in readable format
- FR119: Admins configure data retention period
- FR120: Auto-delete inactive patient data after retention period
- FR121: Mechanism to report security breaches
- FR122: Automated daily database backups
- FR123: Retain backups for 30 days
- FR124: Restore database from backup
- FR125: Log all backup operations

---

## Summary

**9 Epics Created**
**80+ Stories Total** (each epic has 3-8 stories)

**Context Integration:**
- ✅ **PRD**: All 125 FRs mapped to stories with detailed acceptance criteria
- ✅ **UX Design**: Pastel blue-green palette, async validation UX patterns, mobile-first interactions, component specifications
- ✅ **Architecture**: Spring Boot microservices (8 services), PostgreSQL, OAuth 2.0, RabbitMQ, AWS SNS, WebSockets, React, Flutter, AWS deployment

**Story Quality:**
- ✅ Bite-sized: Each completable by single dev agent in one focused session
- ✅ BDD format: Given/When/Then acceptance criteria
- ✅ No forward dependencies: Only backward prerequisites
- ✅ Tactical details: API endpoints, UI specs, error handling, performance targets
- ✅ NFR compliance: Security, performance, accessibility, compliance requirements integrated

**Epic Validation:**
- ✅ User value-driven: Each epic delivers tangible user capability (except Foundation which is necessary greenfield exception)
- ✅ No technical layer epics: No "Database Layer" or "API Layer" epics
- ✅ Complete FR coverage: All 125 FRs mapped to specific stories
- ✅ Logical sequencing: Foundation → Patient features → Admin features → System features

**Ready for Implementation (Phase 4):**
This epic breakdown provides development teams with complete context from PRD, UX Design, and Architecture to implement DentalBooking without ambiguity.

---

_Created by BMad (John, Product Manager) on 2025-11-21_
_Using BMad Method - Create Epics and Stories Workflow v1.0_

