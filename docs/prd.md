# bmad-sample - Product Requirements Document

**Author:** BMad
**Date:** 2025-11-20
**Version:** 1.0

---

## Executive Summary

DentalBooking es una aplicación web y móvil diseñada para transformar la gestión de citas de una clínica dental de 3 dentistas en España, reemplazando el proceso manual actual basado en llamadas telefónicas, WhatsApp y anotaciones en papel. La solución permite a los pacientes solicitar citas consultando disponibilidad en tiempo real a través de un calendario intuitivo 24/7, mientras que el personal de la clínica valida estas solicitudes antes de confirmarlas. El sistema automatiza las notificaciones SMS al paciente el día previo a su cita, reduciendo significativamente los "no-shows" y liberando al personal de recepción de la carga de gestionar constantemente llamadas y mensajes.

Este PRD establece los requisitos funcionales y no funcionales para el MVP de DentalBooking, con enfoque en cumplimiento de GDPR (España), simplicidad operativa y experiencia de usuario excepcional.

### What Makes This Special

**El Factor Diferenciador de DentalBooking:**

DentalBooking no es simplemente un "sistema de citas digitales". Lo que lo hace especial es el **equilibrio perfecto entre autonomía del paciente y control de la clínica**:

- **Para Pacientes:** Libertad total para solicitar citas cuando quieran (madrugada, domingo, vacaciones) con visibilidad inmediata de disponibilidad. La experiencia es tan fluida que agendar una cita toma menos tiempo que enviar un WhatsApp.

- **Para la Clínica:** Control total sobre qué citas se confirman (validación manual) mientras se elimina el 80% de las interrupciones por llamadas. El personal trabaja en modo "batch" (revisa solicitudes cuando tiene tiempo) en lugar de modo "reactivo" (interrumpir constantemente).

- **El Momento Mágico:** Cuando un paciente, a las 11pm un domingo, abre la app, ve disponibilidad del martes a las 10am, solicita la cita, y al día siguiente recibe confirmación - sin haber molestado a nadie. ESO genera engagement y lealtad.

Esta combinación de **conveniencia + control + automatización inteligente** es lo que hace que tanto pacientes como personal AMEN el sistema, y que trabajar con esta clínica se perciba como más moderno y profesional que la competencia.

---

## Project Classification

**Technical Type:** Web Application (con app móvil complementaria)
**Domain:** Healthcare (Dental Clinic Management)
**Complexity:** Medio-Alto
**Geographic Scope:** España (cumplimiento GDPR/LOPD-GDD)
**Field Type:** Greenfield (nueva aplicación desde cero)

### Clasificación Técnica

**Web App Multi-Plataforma:**
- Aplicación web responsive (navegadores modernos)
- Aplicación móvil nativa o híbrida (iOS + Android)
- Requisitos de disponibilidad 24/7 (pacientes acceden en cualquier momento)
- Panel administrativo web para personal de clínica

**Características Técnicas Clave:**
- Sistema de notificaciones SMS automatizadas (proveedor externo)
- Gestión de disponibilidad en tiempo real (3 agendas sincronizadas)
- Autenticación segura para pacientes y personal
- Base de datos con cumplimiento GDPR

### Domain Context

**Healthcare en España - Consideraciones Regulatorias:**

Aunque DentalBooking NO gestiona historiales clínicos ni información médica sensible, SÍ maneja datos personales de pacientes en contexto de salud, lo cual requiere:

**GDPR (Reglamento General de Protección de Datos):**
- Consentimiento explícito para almacenar datos personales (nombre, email, teléfono)
- Derecho de acceso: Pacientes pueden solicitar copia de sus datos
- Derecho al olvido: Pacientes pueden solicitar eliminación de sus datos
- Derecho a la portabilidad: Pacientes pueden exportar sus datos
- Obligación de notificar brechas de seguridad en 72 horas
- Designación de Responsable de Tratamiento de Datos

**LOPD-GDD (Ley Orgánica de Protección de Datos española):**
- Adaptación española del GDPR
- Requisitos adicionales sobre consentimiento de menores (<14 años requiere autorización parental)

**Nivel de Riesgo: MEDIO**
- NO es dispositivo médico (no diagnostica ni trata)
- NO almacena información clínica sensible
- SÍ gestiona datos personales en contexto sanitario
- SÍ tiene impacto operativo en atención al paciente (cita perdida = paciente desatendido)

**Implicaciones para el Diseño del Sistema:**
- Seguridad de datos es PRIORITARIA (cifrado, acceso controlado)
- Auditoría de accesos y cambios
- Política de privacidad clara y accesible
- Mecanismos para ejercer derechos GDPR integrados en el sistema
- Retención de datos debe ser configurable (no almacenar indefinidamente)

---

## Success Criteria

### Definición de Éxito

DentalBooking será considerado exitoso cuando se logre el siguiente efecto en cadena:

**1. Pacientes Adoptan el Sistema (Requisito Crítico)**
→ Mínimo 60% de pacientes activos registrados y usando DentalBooking regularmente
→ Esto requiere que el sistema sea **genuinamente más atractivo** que llamar/WhatsApp
→ Significa UX excepcional, proceso ultra-rápido, valor percibido inmediato

**2. Carga del Personal se Reduce Significativamente (KPI #1)**
→ Reducción medible del 60%+ en llamadas/mensajes de agendamiento
→ Personal puede procesar solicitudes en "modo batch" vs "modo reactivo"
→ Personal reporta menos estrés y más tiempo para atención presencial de calidad

**3. Más Citas Completadas (Resultado)**
→ Reducción de no-shows gracias a recordatorios automáticos
→ Mejor utilización de las 3 agendas de dentistas
→ Citas solicitadas fuera de horario de oficina (captura de demanda perdida)

**4. Experiencia Superior para Pacientes (Diferenciador Competitivo)**
→ Pacientes comentan positivamente sobre la conveniencia
→ Percepción de clínica moderna y profesional
→ Mayor engagement y lealtad de pacientes

### Métricas de Éxito por Fase

**Primeros 3 Meses (Adopción Crítica):**
- **Línea Roja:** 60% de pacientes activos registrados en el sistema
  - Si no se alcanza: el sistema no es suficientemente atractivo, requiere rediseño UX
- **Adopción repetida:** 80%+ de pacientes que usaron el sistema una vez lo vuelven a usar
- **Velocidad de adopción:** Proceso de registro y primera cita en menos de 3 minutos
- **Satisfacción:** 85%+ de pacientes califican experiencia como "excelente" o "muy buena"

**3-6 Meses (Impacto Operativo):**
- **Reducción de interrupciones:** 60%+ menos llamadas telefónicas para agendamiento
- **Eficiencia del personal:** Personal procesa solicitudes en menos de 2 minutos promedio
- **Recuperación de tiempo:** 5+ horas/semana del personal liberadas para otras tareas
- **Cero conflictos:** 0% de doble reservas o conflictos de horario

**6-12 Meses (Resultados de Negocio):**
- **Reducción de no-shows:** De tasa actual (~15%) a menos de 10%
- **Utilización de agenda:** 10%+ incremento en citas completadas por semana
- **Captura de demanda:** 20%+ de solicitudes ocurren fuera de horario de oficina
- **Engagement:** Pacientes activos solicitan 2+ citas a través del sistema

### Criterios de Fracaso (Red Flags)

Si cualquiera de estos ocurre, se requiere corrección de curso inmediata:

❌ **Adopción menor al 60% en 3 meses** → Sistema no es suficientemente atractivo
❌ **Personal sigue recibiendo 50+ llamadas de citas diarias** → Pacientes no confían o no entienden el sistema
❌ **Tasa de abandono >30% en proceso de registro** → Proceso demasiado complejo o lento
❌ **Quejas recurrentes sobre disponibilidad desactualizada** → Sincronización de agendas fallando
❌ **SMS no se entregan confiablemente** → Recordatorios automáticos no funcionan

### Indicadores Cualitativos de Éxito

**Lo que escucharás si está funcionando:**
- Personal: "Ya casi no me llaman para agendar, puedo enfocarme en los pacientes que están aquí"
- Pacientes: "Qué fácil agendar, lo hice en 2 minutos desde mi casa"
- Dentistas: "Mi agenda está mejor optimizada, menos huecos inesperados"
- Administración: "Esto nos hace ver más profesionales que la competencia"

**El ciclo virtuoso del éxito:**
Pacientes felices (conveniencia) → Adoptan sistema → Menos llamadas → Personal menos estresado → Mejor atención presencial → Pacientes más felices → Mayor lealtad → Más recomendaciones

---

## Product Scope

### MVP - Minimum Viable Product

El MVP de DentalBooking debe cumplir un objetivo claro: **ser tan atractivo que 60%+ de pacientes elijan usarlo sobre llamar por teléfono**. Esto requiere funcionalidad completa, no un "prototipo mínimo".

**Portal de Pacientes (Web + Móvil Nativo/Híbrido):**

**Onboarding y Acceso:**
- Registro de paciente con datos mínimos (nombre completo, email, teléfono móvil)
- Proceso de registro ultra-rápido (objetivo: menos de 60 segundos)
- Login seguro con email/contraseña
- Recuperación de contraseña vía email
- Soporte para inicio de sesión persistente (recordar dispositivo)

**Visualización de Disponibilidad en Tiempo Real:**
- Calendario interactivo mostrando próximas 4 semanas
- Vista consolidada de los 3 dentistas con identificación clara
- Filtrado por dentista específico si paciente tiene preferencia
- Indicadores visuales claros: disponible (verde), ocupado (gris), bloqueado (rojo)
- Actualización automática de disponibilidad (sincronización en tiempo real)
- Vista de día, semana para facilitar exploración

**Solicitud de Citas:**
- Selección simple: fecha + hora + dentista en máximo 3 clicks
- Campo opcional para especificar motivo de consulta (texto libre, 200 caracteres)
- Confirmación inmediata de solicitud enviada con mensaje claro de próximos pasos
- Indicador visual de estado: "Pendiente de validación"

**Gestión de Citas del Paciente:**
- Vista de "Mis Citas" con historial completo
- Diferenciación clara: citas confirmadas, pendientes, pasadas, canceladas
- Detalles de cada cita: fecha, hora, dentista, motivo, estado
- Historial de últimas 6 meses visible

**Notificaciones para Pacientes:**
- Notificación push/SMS cuando solicitud es confirmada o rechazada
- SMS de recordatorio automático 24 horas antes de cita confirmada
- Notificación si cita es cancelada por la clínica
- Preferencias de notificación configurables

**Cumplimiento GDPR (Integrado):**
- Aceptación explícita de Política de Privacidad en registro
- Opción para descargar datos personales (exportar como PDF)
- Opción para solicitar eliminación de cuenta y datos
- Información clara sobre qué datos se almacenan y por qué

---

**Panel Administrativo Web (Personal de Clínica):**

**Gestión de Solicitudes:**
- Dashboard con lista de solicitudes pendientes (orden cronológico)
- Contador de solicitudes pendientes (badge visible)
- Vista detallada de cada solicitud: paciente, fecha/hora solicitada, dentista, motivo
- Acceso rápido a historial del paciente (citas previas)
- Acción de aprobar solicitud (1 click + confirmación)
- Acción de rechazar con opción de agregar nota al paciente
- Notificación automática al paciente tras validación

**Gestión de Calendario de los 3 Dentistas:**
- Vista consolidada (grid): 3 columnas (dentistas) x días/horas
- Vista individual por dentista
- Navegación por semana/mes
- Bloqueo manual de slots específicos (ej: "dentista en capacitación")
- Creación manual de citas (para pacientes que llaman o walk-ins)
- Cancelación/reprogramación de citas existentes
- Indicadores de citas: confirmadas (verde), pendientes (amarillo), bloqueadas (rojo)

**Configuración de Disponibilidad:**
- Horario semanal por dentista (lunes-viernes 9am-6pm con excepciones)
- Duración estándar de cita configurable (default: 30 minutos)
- Marcado de días festivos y vacaciones por dentista
- Bloqueos temporales (ej: "dentista enfermo hoy")
- Buffer entre citas configurable (ej: 5 minutos)

**Gestión de Pacientes:**
- Lista de todos los pacientes registrados (búsqueda por nombre/email/teléfono)
- Perfil de paciente: información de contacto, historial de citas, estado de cuenta
- Edición de datos de paciente (en caso de error)
- Indicador de pacientes "VIP" o notas especiales (opcional)

**Configuración del Sistema:**
- Gestión de perfiles de los 3 dentistas (nombre, especialidad, foto opcional)
- Configuración de horarios de operación de la clínica
- Configuración de plantilla de SMS (recordatorios y confirmaciones)
- Gestión de usuarios administrativos (roles: admin, recepcionista)

---

**Sistema de Notificaciones Automáticas (Backend):**

**Integración con Proveedor de SMS:**
- Integración con Twilio, AWS SNS u otro proveedor confiable (España)
- Envío automático de SMS 24h antes de cita confirmada
- SMS de confirmación cuando personal aprueba solicitud
- SMS de cancelación si clínica cancela cita
- Log de todos los SMS enviados (auditoría)
- Reintentos automáticos si envío falla

**Sistema de Notificaciones Push (Móvil):**
- Notificaciones push para app móvil
- Estados: solicitud confirmada, rechazada, recordatorio, cancelación
- Configuración de preferencias (paciente puede desactivar push, mantener SMS)

---

**Exclusiones Explícitas del MVP:**

Para mantener el enfoque en el 60% de adopción y reducción de carga del personal, el MVP **NO incluye**:

❌ Reprogramación/cancelación por parte del paciente (solo puede solicitar nueva cita)
❌ Pagos online o depósitos
❌ Historial clínico o notas médicas
❌ Recordatorios por email (solo SMS)
❌ Múltiples tipos de citas (todo es cita estándar de 30min)
❌ Lista de espera automática
❌ Integración con sistemas externos
❌ Reportes y analytics avanzados
❌ Facturación o gestión financiera
❌ Telemedicina o videollamadas
❌ Programa de fidelización

**Justificación:**
El MVP debe ser **atractivo**, no **completo**. Estas funcionalidades se agregarán post-MVP basado en feedback y adopción real.

---

### Growth Features (Post-MVP)

Una vez alcanzado el 60% de adopción y validado el impacto en reducción de carga del personal, estas funcionalidades ampliarán el valor:

**Fase 2 - Autonomía del Paciente (3-6 meses post-lanzamiento):**
- Reprogramación de citas por el paciente (con ventana de tiempo límite)
- Cancelación de citas por el paciente (con penalización por cancelación tardía)
- Lista de espera: paciente se suscribe a alertas de slots que se liberan
- Notificaciones multi-canal: email + SMS + push
- Preferencias de dentista guardadas
- Recordatorios configurables (24h, 48h, 1 semana)

**Fase 3 - Optimización Operativa (6-12 meses):**
- Múltiples tipos de citas: limpieza (30min), revisión (45min), tratamiento (60min+)
- Gestión de tratamientos multi-sesión (ej: ortodoncia)
- Notas clínicas básicas por cita (no expediente completo)
- Reportes para administración: citas por dentista, tasa de no-shows, horarios pico
- Analytics: horarios más solicitados, tendencias de demanda
- Integración con Google Calendar para dentistas

**Fase 4 - Experiencia Premium (12+ meses):**
- Historial clínico básico integrado
- Recordatorios proactivos de revisiones periódicas (cada 6 meses)
- Programa de fidelización (puntos por asistencia)
- Pagos online y depósitos para citas especializadas
- Facturación automática integrada
- Marketing automation: campañas de email para servicios específicos

---

### Vision (Future)

**Visión a Largo Plazo: Plataforma Multi-Clínica**

DentalBooking puede evolucionar de una solución para una clínica a una plataforma white-label para múltiples clínicas dentales en España/Europa:

**Escalabilidad:**
- Soporte para múltiples ubicaciones de la misma clínica
- Modelo multi-tenant: cada clínica tiene su instancia aislada
- Marketplace de clínicas: pacientes buscan y comparan clínicas cercanas
- Sistema de referidos entre clínicas (especialistas)

**Integraciones Avanzadas:**
- Integración con software dental existente (gestión de pacientes, facturación)
- Integración con seguros dentales para validación de cobertura
- API pública para integraciones con terceros
- Sincronización bidireccional con Google Calendar, Outlook

**Funcionalidades Avanzadas:**
- Telemedicina: consultas de seguimiento por videollamada
- IA para optimización de agendas (predecir cancelaciones, sugerir slots)
- Chatbot para preguntas frecuentes y soporte
- Sistema de reputación: pacientes califican experiencia

**Monetización:**
- Modelo SaaS con suscripción mensual por clínica
- Tiers: Básico (1-3 dentistas), Pro (4-10), Enterprise (10+)
- Revenue share con proveedores de SMS
- Servicios premium: análisis predictivo, marketing automation

---

## Domain-Specific Requirements

### Healthcare & GDPR Compliance (España)

DentalBooking opera en la intersección de **healthcare** (contexto clínico) y **protección de datos personales** (GDPR/LOPD-GDD). Aunque NO gestiona información clínica sensible, SÍ maneja datos personales en contexto sanitario, lo cual impone requisitos específicos:

---

#### 1. Cumplimiento GDPR (Reglamento General de Protección de Datos)

**Base Legal para Tratamiento de Datos:**
- **Consentimiento explícito**: Paciente debe aceptar Política de Privacidad antes de registro
- **Finalidad legítima**: Gestión de citas para prestación de servicios de salud
- **Minimización de datos**: Solo recopilar datos estrictamente necesarios (nombre, email, teléfono, fecha/hora cita)

**Derechos del Interesado (Pacientes):**
El sistema DEBE permitir a pacientes ejercer estos derechos GDPR:

- **Derecho de Acceso**: Ver qué datos personales almacena el sistema
  - Implementación: Opción "Descargar mis datos" en perfil de usuario
  - Formato: PDF legible con todos los datos del paciente

- **Derecho de Rectificación**: Corregir datos incorrectos
  - Implementación: Paciente puede editar su perfil (nombre, email, teléfono)
  - Validación: Cambios registrados en log de auditoría

- **Derecho al Olvido**: Eliminar datos personales
  - Implementación: Opción "Eliminar mi cuenta" en ajustes
  - Proceso: Confirmación de dos pasos + notificación a clínica
  - Excepción: Datos de citas pasadas pueden retenerse para contabilidad (6 años legales)

- **Derecho a la Portabilidad**: Exportar datos en formato estructurado
  - Implementación: Exportar como JSON o CSV además de PDF
  - Contenido: Datos de perfil + historial de citas

- **Derecho de Oposición**: Oponerse a procesamiento de datos
  - Implementación: Desactivar cuenta sin eliminar (suspender uso)

**Obligaciones del Responsable del Tratamiento (Clínica):**

- **Designar Responsable de Protección de Datos** (DPO) si procesa datos sensibles a gran escala
- **Registro de Actividades de Tratamiento**: Documentar qué datos se procesan, para qué, durante cuánto tiempo
- **Notificación de Brechas**: Si hay fuga de datos, notificar a Agencia Española de Protección de Datos (AEPD) en 72 horas
- **Evaluación de Impacto**: Realizar EIPD (Evaluación de Impacto en Protección de Datos) si riesgo alto

**Requisitos Técnicos para Cumplimiento:**

- **Consentimiento documentado**: Log de cuándo y cómo paciente aceptó Política de Privacidad
- **Auditoría de accesos**: Log de quién accedió a datos de qué paciente y cuándo
- **Retención limitada**: Eliminar datos automáticamente después de período de retención (configurable, sugerido: 3 años inactividad)
- **Anonimización**: Para analytics, usar datos anonimizados (sin identificación de paciente)

---

#### 2. LOPD-GDD (Ley Orgánica de Protección de Datos española)

Adaptación española del GDPR con requisitos adicionales:

**Consentimiento de Menores:**
- Menores de 14 años: Requiere consentimiento de padres/tutores
- Implementación: Campo "Fecha de nacimiento" en registro
- Validación: Si <14 años, requerir email de padre/tutor + confirmación

**Derecho al Olvido en Internet:**
- Paciente puede solicitar que datos no aparezcan en búsquedas online
- Implementación: URLs de perfil de paciente con noindex meta tag

**Videovigilancia (si aplica):**
- Si clínica tiene cámaras, informar en Política de Privacidad
- DentalBooking NO gestiona videovigilancia (fuera de alcance)

---

#### 3. Seguridad y Protección de Datos

**Cifrado:**
- **En tránsito**: Todas las comunicaciones vía HTTPS/TLS 1.3
- **En reposo**: Datos sensibles (contraseñas, información personal) cifrados en base de datos
- **Backup**: Respaldos cifrados con acceso restringido

**Control de Acceso:**
- **Autenticación**: Contraseñas con requisitos de complejidad (min. 8 caracteres, mayúsculas, números)
- **Roles y permisos**: Personal administrativo con niveles de acceso (admin, recepcionista)
- **Sesiones**: Timeout automático después de 30 minutos inactividad
- **2FA (Post-MVP)**: Autenticación de dos factores para personal administrativo

**Auditoría:**
- Log de todos los accesos a datos de pacientes (quién, cuándo, qué acción)
- Log de cambios en citas (creación, modificación, cancelación)
- Logs almacenados mínimo 6 meses
- Acceso a logs restringido a administradores

**Respaldo y Recuperación:**
- Backups automáticos diarios de base de datos
- Retención de backups: 30 días
- Plan de recuperación ante desastres (RTO: 4 horas, RPO: 24 horas)

---

#### 4. Consideraciones de Responsabilidad Clínica

Aunque DentalBooking NO es un dispositivo médico, errores en el sistema pueden impactar la salud del paciente:

**Riesgo: Cita Perdida o Error de Agenda**
- Paciente pierde tratamiento necesario
- Condición dental empeora por demora
- Mitigación: Validación humana (personal aprueba), confirmaciones múltiples, recordatorios

**Riesgo: Información Incorrecta**
- Paciente acude a hora incorrecta o con dentista equivocado
- Mitigación: Confirmación visual clara, SMS con detalles completos, UI sin ambigüedades

**Riesgo: Fallo del Sistema de Recordatorios**
- SMS no se envía, paciente olvida cita
- Mitigación: SLA con proveedor SMS, logs de envío, alertas si fallo

**Exención de Responsabilidad:**
- Política de Términos de Servicio debe aclarar que DentalBooking es herramienta de gestión de agendas, NO de diagnóstico o tratamiento
- Responsabilidad final de atención al paciente permanece con la clínica y dentistas

---

#### 5. Transparencia y Confianza

**Política de Privacidad Clara:**
- Lenguaje simple, no jerga legal
- Explicar qué datos se recopilan y POR QUÉ
- Explicar con quién se comparten (ej: proveedor de SMS)
- Accesible desde cualquier pantalla (footer)

**Consentimiento Informado:**
- Durante registro, checkbox explícito: "Acepto que mis datos sean usados para gestión de citas"
- Link a Política de Privacidad al lado del checkbox
- No permitir registro sin aceptación

**Comunicación de Seguridad:**
- Indicador de "Conexión Segura" (candado HTTPS) visible
- Mensaje tranquilizador: "Tus datos están protegidos según GDPR"
- En caso de brecha, notificar a pacientes afectados de forma transparente

---

### Impacto en Requisitos Funcionales y No Funcionales

Estos requisitos del dominio se traducen en:

**Funcionales:**
- FR de gestión de consentimiento GDPR
- FR de exportación/eliminación de datos
- FR de auditoría de accesos
- FR de gestión de permisos por roles

**No Funcionales:**
- NFR de seguridad (cifrado, autenticación)
- NFR de disponibilidad (backups, recuperación)
- NFR de cumplimiento regulatorio (logs, retención)
- NFR de transparencia (UI clara, políticas accesibles)

Todos los FRs y NFRs subsecuentes están moldeados por estos requisitos del dominio.

This section shapes all functional and non-functional requirements below.

---

## Innovation & Novel Patterns

### Modelo Híbrido de Validación

Aunque DentalBooking usa tecnología estándar (web app, móvil, SMS), su **innovación está en el modelo de interacción**:

**El Patrón Innovador:**
La mayoría de sistemas de citas siguen uno de dos modelos extremos:
- **Confirmación instantánea**: Paciente agenda, cita confirmada automáticamente (ej: peluquerías, restaurantes)
- **Solicitud por teléfono**: Paciente llama, espera, habla con humano, se confirma

DentalBooking introduce un **tercer modelo híbrido**:
- Paciente **solicita** con autonomía total (como confirmación instantánea)
- Personal **valida** antes de confirmar (como modelo telefónico)
- Ambos trabajan en modo **asíncrono** (sin interrupciones)

**Por qué es mejor:**
- Paciente no espera en línea telefónica
- Paciente no está limitado a horario de oficina
- Clínica mantiene control sobre su agenda
- Personal procesa en batch (eficiencia)

**Riesgo del Modelo:**
- ¿Pacientes se frustrarán esperando validación?
- ¿Personal será demasiado lento en validar?
- ¿Expectativa de confirmación instantánea?

### Validation Approach

**Cómo validaremos que este modelo híbrido funciona:**

**Experimento 1: Expectativa de Tiempo de Validación**
- **Hipótesis**: Pacientes tolerarán esperar hasta 2 horas para validación si la UX es clara
- **Métrica**: Medir satisfacción vs tiempo de validación (1h, 2h, 4h, 24h)
- **Validación MVP**: Encuesta post-confirmación: "¿El tiempo de espera fue aceptable?"
- **Línea roja**: Si >30% de pacientes califican tiempo como "inaceptable", necesitamos auto-confirmación para slots no críticos

**Experimento 2: Velocidad del Personal**
- **Hipótesis**: Personal puede validar solicitud en <2 minutos promedio
- **Métrica**: Medir tiempo desde solicitud recibida hasta validada/rechazada
- **Validación MVP**: Analytics de panel administrativo
- **Línea roja**: Si promedio >5 minutos, UX del panel necesita simplificación

**Experimento 3: Tasa de Rechazo**
- **Hipótesis**: <10% de solicitudes serán rechazadas (disponibilidad real reflejada correctamente)
- **Métrica**: % solicitudes rechazadas vs total
- **Validación MVP**: Dashboard de métricas
- **Línea roja**: Si >20% rechazos, calendario en tiempo real tiene problemas de sincronización

**Plan de Contingencia:**
Si el modelo híbrido no funciona (pacientes se frustran, personal es lento), podemos migrar a:
- **Auto-confirmación con ventana de cancelación**: Cita confirmada instantáneamente, clínica puede cancelar dentro de 2 horas si hay conflicto
- **Confirmación instantánea + validación posterior**: Cita se marca como "confirmada provisionalmente", personal valida después sin cambiar estado visible al paciente

El MVP nos permite probar el modelo híbrido con riesgo controlado y pivotear si es necesario.

---

## Web Application Specific Requirements

### Aplicaciones Web y Móvil - Requisitos Técnicos

DentalBooking es una **aplicación web multi-plataforma** con componente móvil nativo/híbrido. Requisitos específicos para garantizar experiencia excepcional en todos los dispositivos:

---

### Platform Requirements

**Aplicación Web (Navegador):**

**Compatibilidad de Navegadores:**
- Chrome/Edge: últimas 2 versiones (prioridad alta - 70% de usuarios)
- Safari: últimas 2 versiones (prioridad alta - 20% de usuarios)
- Firefox: últimas 2 versiones (prioridad media - 10% de usuarios)
- NO soportar IE11 (obsoleto, sin soporte de Microsoft)

**Diseño Responsive:**
- Mobile-first design (mayoría de pacientes usarán smartphone)
- Breakpoints: Mobile (<768px), Tablet (768-1024px), Desktop (>1024px)
- Layout se adapta fluidamente sin scroll horizontal
- Botones y áreas clickables mínimo 44x44px (accesibilidad táctil)

**Progressive Web App (PWA) - Recomendado:**
- Service Worker para funcionalidad offline básica
- Manifest.json para "Agregar a Pantalla de Inicio"
- Ventaja: Pacientes pueden instalar sin App Store
- Funcionalidad offline: Ver citas confirmadas sin conexión

**Rendimiento Web:**
- First Contentful Paint (FCP): <1.5 segundos
- Time to Interactive (TTI): <3 segundos
- Lighthouse Performance Score: >90
- Optimización: Code splitting, lazy loading, CDN para assets

---

**Aplicación Móvil Nativa/Híbrida:**

**Plataformas:**
- iOS: iPhone/iPad con iOS 14+ (últimas 3 versiones)
- Android: Smartphones con Android 8.0+ (últimas 4 versiones)

**Tecnología Recomendada:**
- **Opción 1: Híbrida (React Native / Flutter)**
  - Ventajas: Código compartido, desarrollo más rápido, mantenimiento unificado
  - Desventajas: Rendimiento ligeramente inferior en animaciones complejas
  - Recomendación: **Preferida para MVP** por velocidad de desarrollo

- **Opción 2: Nativa (Swift para iOS, Kotlin para Android)**
  - Ventajas: Rendimiento máximo, acceso completo a APIs nativas
  - Desventajas: Desarrollo doble, mantenimiento complejo
  - Recomendación: Solo si requisitos de rendimiento son extremos (no es el caso)

**Características Nativas Requeridas:**
- Notificaciones Push (Firebase Cloud Messaging para Android, APNs para iOS)
- Almacenamiento local seguro (Keychain iOS, Keystore Android) para tokens
- Deep linking (abrir app desde SMS con link a cita específica)
- Biometría (Touch ID / Face ID / Fingerprint) para login rápido (post-MVP)

---

### Authentication & Authorization

**Modelo de Autenticación:**

**Para Pacientes:**
- **Registro**: Email + Contraseña
  - Validación de email (enviar código de verificación)
  - Requisitos de contraseña: Min. 8 caracteres, 1 mayúscula, 1 número
  - CAPTCHA para prevenir registros automatizados (Google reCAPTCHA)

- **Login**: Email + Contraseña
  - Opción "Recordar sesión" (token persistente, expiración 30 días)
  - Máximo 5 intentos fallidos → bloqueo temporal 15 minutos

- **Recuperación de Contraseña**:
  - Link de recuperación enviado a email
  - Token de recuperación válido por 1 hora
  - Forzar cambio de contraseña después de recuperación

- **Sesiones**:
  - Token JWT con expiración 24 horas (renovación automática en uso activo)
  - Logout cierra sesión en dispositivo actual (no en otros)
  - Opción "Cerrar sesión en todos los dispositivos" (post-MVP)

**Para Personal Administrativo:**
- **Login**: Email corporativo + Contraseña
  - Requisitos más estrictos: Min. 10 caracteres, 1 símbolo especial
  - 2FA obligatorio (post-MVP): Código por SMS o app autenticadora

- **Roles y Permisos**:
  - **Admin**: Acceso total (configuración, usuarios, pacientes, citas, reportes)
  - **Recepcionista**: Gestión de citas, pacientes, calendario (sin acceso a configuración)
  - **Dentista (Solo Lectura)**: Ver su propia agenda (post-MVP)

- **Auditoría de Accesos**:
  - Log de todos los logins (éxito y fallos)
  - Log de acciones sensibles (eliminar paciente, cancelar cita, cambiar configuración)
  - Retención de logs: 6 meses mínimo (GDPR)

---

### Device Features & Capabilities

**Notificaciones Push (Móvil):**
- Permiso solicitado después del primer login exitoso (no antes para no abrumar)
- Tipos de notificaciones:
  - Solicitud confirmada/rechazada
  - Recordatorio de cita 24h antes
  - Cita cancelada por clínica
- Configuración granular: Paciente puede desactivar push, mantener SMS

**Cámara (Post-MVP):**
- Escanear código QR para check-in en clínica (post-MVP)

**Geolocalización (Futuro):**
- Mostrar ruta a clínica en mapa (Google Maps / Apple Maps)
- Notificación "Recuerda tu cita en 1 hora" basada en proximidad

**Calendario del Dispositivo:**
- Opción "Agregar a mi calendario" después de confirmación
- Genera evento .ics con detalles de cita

---

### Browser & Device Requirements

**Requisitos Mínimos para Pacientes:**
- Smartphone con navegador moderno o app instalada
- Conexión a internet (WiFi o datos móviles)
- Número de teléfono móvil para recibir SMS

**Requisitos para Personal Administrativo:**
- Computadora con navegador moderno (Chrome/Edge recomendado)
- Pantalla mínima 1280x720px (para ver panel de gestión cómodamente)
- Conexión a internet estable

**Accesibilidad:**
- Compatible con lectores de pantalla (ARIA labels)
- Navegación completa por teclado (sin mouse)
- Contraste mínimo WCAG AA (4.5:1 para texto)
- Textos con tamaño mínimo 16px en móvil

---

### Data Synchronization & Real-Time Updates

**Sincronización de Disponibilidad:**
- Calendario se actualiza en tiempo real cuando:
  - Personal bloquea/desbloquea slots
  - Otra solicitud es confirmada
  - Cita es cancelada
- Tecnología: WebSockets o Server-Sent Events (SSE)
- Fallback: Polling cada 30 segundos si WebSocket falla

**Manejo de Conflictos:**
- Si 2 pacientes solicitan mismo slot simultáneamente:
  - Primera solicitud se registra
  - Segunda solicitud recibe error "Este horario ya fue solicitado, por favor elige otro"
- Lock optimista: Slot se marca "en proceso" durante 60 segundos al seleccionar

**Offline Handling:**
- App detecta pérdida de conexión
- Mostrar banner: "Sin conexión - Reconectando..."
- Citas ya confirmadas visibles sin conexión (cached)
- Nuevas solicitudes se encolan y envían al reconectar

---

## User Experience Principles

### Filosofía de Diseño: "Más Rápido que un WhatsApp"

Para alcanzar el 60% de adopción, DentalBooking debe ser **irresistiblemente conveniente**. El principio rector:

> **"Agendar una cita debe tomar menos tiempo y esfuerzo que enviar un WhatsApp o hacer una llamada"**

Objetivo: **Menos de 90 segundos desde abrir app hasta solicitud enviada** (usuario registrado)

---

### Principios de UX

**1. Claridad Radical**
- Cero ambigüedad en fechas, horas, dentistas
- Estados visuales inconfundibles (disponible, ocupado, confirmado, pendiente)
- Lenguaje natural: "Mañana 10:00 AM" en lugar de "2025-11-21 10:00"
- Confirmaciones explícitas: "Tu cita con Dr. García el martes 21 a las 10:00 AM está pendiente de confirmación"

**2. Velocidad y Eficiencia**
- Mínimo de clicks/taps posible (objetivo: 3 clicks para solicitar cita)
- Carga instantánea (skeleton screens mientras carga)
- Formularios minimalistas (solo campos esenciales)
- Autocompletado y sugerencias inteligentes

**3. Feedback Inmediato**
- Cada acción tiene respuesta visual instantánea
- Loaders/spinners para acciones que toman >0.5 segundos
- Confirmaciones positivas: "✓ Solicitud enviada exitosamente"
- Errores constructivos: "Este horario ya no está disponible. Te sugerimos..."

**4. Tranquilidad y Confianza**
- Seguridad visible: indicadores de conexión segura, logos de confianza
- Transparencia total: siempre mostrar estado actual de solicitud/cita
- Sin sorpresas: expectativas claras sobre tiempos de validación
- Comunicación proactiva: notificaciones en momentos clave

**5. Diseño Empático**
- Entender contexto: paciente puede estar en dolor, con prisa, o nervioso
- Lenguaje amigable y cercano (pero profesional)
- Accesibilidad para todas las edades (UI intuitiva para 25-65 años)
- Soporte visual: iconos + texto, colores con significado

---

### Key Interactions

#### Interacción 1: Registro de Paciente (Primera Vez)

**Objetivo**: Registro completado en <2 minutos sin frustración

**Flujo:**
1. **Landing**: "Bienvenido a DentalBooking - Agenda tu cita en 2 minutos"
2. **Formulario mínimo**:
   - Nombre completo (1 campo)
   - Email (validación en tiempo real)
   - Teléfono móvil (formato automático: +34 XXX XXX XXX)
   - Contraseña (medidor de fortaleza visual)
   - Checkbox GDPR con link a privacidad
3. **Verificación email**: Código de 6 dígitos enviado a email
4. **Onboarding rápido**: 2 pantallas máximo con beneficios clave
5. **Listo**: Directo a calendario de disponibilidad

**Principios aplicados**:
- Campos mínimos (no pedir datos innecesarios en registro)
- Validación en línea (errores antes de submit)
- Progreso visible (3/5 pasos)
- Opción de "Registrarse con Google" (post-MVP para aún más velocidad)

---

#### Interacción 2: Solicitar Cita (Paciente Registrado)

**Objetivo**: De login a solicitud enviada en <90 segundos

**Flujo:**
1. **Login**: Recordar sesión activado por defecto
2. **Dashboard**: "Hola [Nombre], ¿cuándo quieres tu próxima cita?"
3. **Calendario visual**:
   - Vista de semana por defecto (más natural que mes)
   - Slots disponibles destacados en verde
   - Click en slot → Modal con detalles
4. **Confirmación de slot**:
   - Fecha, hora, dentista claramente visible
   - Campo opcional: "Motivo de consulta" (ej: "Limpieza", "Dolor muela")
   - Estimación: "Personal validará en menos de 2 horas"
5. **Solicitud enviada**:
   - Pantalla de éxito con confetti animation
   - "✓ Solicitud enviada - Te notificaremos cuando se confirme"
   - Botón: "Ver mis citas" o "Solicitar otra cita"

**Principios aplicados**:
- Camino feliz ultra-rápido (3 clicks si no necesita motivo)
- Defaults inteligentes (siguiente semana pre-seleccionada)
- Visualización intuitiva (calendario, no formularios)
- Gratificación instantánea (animación de éxito)

**Variaciones**:
- Si paciente tiene dentista preferido: mostrar solo su calendario
- Si es urgencia: opción de "Buscar primer slot disponible de cualquier dentista"

---

#### Interacción 3: Recibir y Ver Confirmación

**Objetivo**: Paciente tiene confianza total de que su cita está confirmada

**Flujo:**
1. **Notificación Push + SMS**: "✓ Tu cita fue confirmada"
2. **Abrir app**: Badge en "Mis Citas" (1 nueva actualización)
3. **Vista de cita confirmada**:
   - Card destacado con todos los detalles
   - Fecha y hora grande y clara
   - Dentista con foto (si disponible)
   - Mapa/dirección de clínica
   - Botones de acción:
     - "Agregar a mi calendario"
     - "Obtener indicaciones" (Google Maps)
     - "Cancelar cita" (redirige a llamar a clínica en MVP)

**Principios aplicados**:
- Multi-canal (push + SMS = no se pierde)
- Información completa en un vistazo
- Acciones útiles (calendario, mapa) integradas

---

#### Interacción 4: Validar Solicitud (Personal Administrativo)

**Objetivo**: Validación en <2 minutos por solicitud

**Flujo Panel Administrativo:**
1. **Dashboard**: "3 solicitudes pendientes" (badge rojo)
2. **Lista de pendientes**: Orden cronológico (más antigua primero)
3. **Click en solicitud**: Modal con detalles expandidos
   - Nombre paciente + teléfono (click-to-call)
   - Fecha/hora solicitada claramente visible
   - Dentista solicitado
   - Motivo de consulta si proporcionado
   - Historial del paciente (últimas 3 citas si existe)
4. **Acción de validación**:
   - Botón verde grande: "✓ Confirmar Cita"
   - Botón rojo: "✗ Rechazar" (requiere seleccionar razón)
5. **Confirmación**:
   - "Cita confirmada - Paciente notificado automáticamente"
   - Solicitud desaparece de lista de pendientes
   - Move to calendar view (cita visible en agenda)

**Principios aplicados**:
- Información relevante al frente (no buscar)
- Decisión binaria simple (aprobar/rechazar)
- Contexto del paciente visible (para decisiones informadas)
- Feedback automático (no olvidar notificar paciente)

**Optimizaciones**:
- Validación por lotes: Seleccionar múltiples solicitudes → "Aprobar todas"
- Teclas rápidas: Enter = aprobar, Esc = cerrar, R = rechazar
- Auto-aprobación inteligente (post-MVP): Si paciente regular sin historial de no-shows

---

### Visual Design Direction

**Paleta de Colores:**
- **Primary (Confianza)**: Azul (#0066CC) - Profesional, clínico, confiable
- **Success (Confirmado)**: Verde (#00AA44) - Disponible, confirmado
- **Warning (Pendiente)**: Amarillo/Naranja (#FF9900) - Pendiente validación
- **Error (Rechazado/Ocupado)**: Rojo (#DD0000) - No disponible, error
- **Neutral**: Grises (#F5F5F5, #333333) - Backgrounds, texto

**Tipografía:**
- Sans-serif moderna y legible (Inter, Roboto, San Francisco system fonts)
- Jerarquía clara: H1 (28px), H2 (22px), Body (16px), Small (14px)
- Line-height generoso (1.5) para legibilidad en móvil

**Iconografía:**
- Iconos outlined (no filled) para estilo ligero y moderno
- Tamaño consistente (24x24px estándar)
- Siempre acompañados de labels (no solo iconos)

**Animaciones:**
- Micro-interacciones suaves (200-300ms)
- Transiciones naturales (ease-in-out)
- Feedback táctil en botones (scale 0.95 on press)
- Skeleton screens mientras carga (no spinners vacíos)

**Mood:**
- **Profesional pero cercano**: Clínica moderna, no intimidante
- **Eficiente pero humano**: Rápido, pero con calidez
- **Confiable pero accesible**: Seguro, pero fácil de usar

---

### Accessibility & Inclusivity

- Contraste WCAG AA mínimo (4.5:1)
- Tamaño de fuente mínimo 16px en móvil
- Áreas clickables mínimo 44x44px
- Navegación completa por teclado
- Labels ARIA para lectores de pantalla
- Mensajes de error claros y constructivos
- Lenguaje simple (nivel lectura 8vo grado)

---

## Functional Requirements

Los siguientes Functional Requirements (FRs) definen TODAS las capacidades que DentalBooking debe proporcionar en el MVP. Cada FR es una capacidad testeable, independiente de implementación, organizada por área funcional.

**Notación**: FR{número}: {Actor} puede/debe {capacidad} [{contexto/constraint si aplica}]

---

### Gestión de Cuentas y Autenticación de Pacientes

**FR1**: Pacientes pueden crear una cuenta proporcionando nombre completo, email, teléfono móvil y contraseña

**FR2**: El sistema debe validar que el email es único (no permitir duplicados) y tiene formato válido

**FR3**: El sistema debe enviar código de verificación de 6 dígitos al email para confirmar registro

**FR4**: Pacientes deben aceptar explícitamente la Política de Privacidad antes de completar registro (cumplimiento GDPR)

**FR5**: Pacientes pueden iniciar sesión con email y contraseña

**FR6**: El sistema debe bloquear cuenta temporalmente después de 5 intentos de login fallidos consecutivos

**FR7**: Pacientes pueden solicitar recuperación de contraseña vía email

**FR8**: El sistema debe enviar link de recuperación válido por 1 hora al email del paciente

**FR9**: Pacientes pueden mantener sesión activa eligiendo "Recordar sesión" (token persistente 30 días)

**FR10**: Pacientes pueden cerrar sesión manualmente

**FR11**: El sistema debe cerrar sesión automáticamente después de 30 minutos de inactividad

---

### Gestión de Perfil de Paciente

**FR12**: Pacientes pueden ver sus datos personales (nombre, email, teléfono)

**FR13**: Pacientes pueden editar su información personal (nombre, teléfono)

**FR14**: Pacientes pueden cambiar su contraseña proporcionando contraseña actual y nueva contraseña

**FR15**: Pacientes pueden exportar todos sus datos personales en formato PDF (derecho de acceso GDPR)

**FR16**: Pacientes pueden solicitar eliminación de su cuenta y datos personales (derecho al olvido GDPR)

**FR17**: El sistema debe solicitar confirmación explícita antes de eliminar cuenta de paciente

**FR18**: Pacientes pueden configurar preferencias de notificaciones (activar/desactivar push, SMS)

---

### Visualización de Disponibilidad de Citas

**FR19**: Pacientes pueden ver calendario de disponibilidad de los próximos 30 días

**FR20**: El calendario debe mostrar disponibilidad en tiempo real de los 3 dentistas

**FR21**: Pacientes pueden filtrar calendario por dentista específico

**FR22**: El sistema debe mostrar slots disponibles claramente diferenciados de slots ocupados/bloqueados

**FR23**: Pacientes pueden navegar por semanas o meses en el calendario

**FR24**: El sistema debe mostrar información de cada dentista (nombre, especialidad si aplica)

**FR25**: El calendario debe actualizarse automáticamente cuando disponibilidad cambia (otra solicitud confirmada, slot bloqueado)

**FR26**: El sistema debe indicar visualmente el día y hora actual para orientación temporal

---

### Solicitud de Citas por Pacientes

**FR27**: Pacientes pueden seleccionar un slot disponible del calendario

**FR28**: Pacientes pueden especificar motivo de consulta opcionalmente (texto libre, máximo 200 caracteres)

**FR29**: El sistema debe mostrar confirmación visual del slot seleccionado (fecha, hora, dentista) antes de enviar solicitud

**FR30**: Pacientes pueden enviar solicitud de cita después de confirmar detalles

**FR31**: El sistema debe registrar solicitud con timestamp y asignarle estado "Pendiente de Validación"

**FR32**: El sistema debe marcar temporalmente el slot como "en proceso" durante 60 segundos para evitar solicitudes duplicadas

**FR33**: El sistema debe notificar al paciente inmediatamente que solicitud fue recibida y está pendiente de validación

**FR34**: El sistema debe informar tiempo estimado de validación (ej: "menos de 2 horas")

---

### Gestión de Citas del Paciente

**FR35**: Pacientes pueden ver lista de todas sus citas (confirmadas, pendientes, pasadas, canceladas)

**FR36**: El sistema debe diferenciar visualmente entre estados de citas (confirmada=verde, pendiente=amarillo, cancelada=gris)

**FR37**: Pacientes pueden ver detalles completos de cada cita (fecha, hora, dentista, motivo, estado)

**FR38**: Pacientes pueden ver historial de citas pasadas de los últimos 6 meses

**FR39**: Pacientes pueden agregar cita confirmada a su calendario personal (exportar como .ics)

**FR40**: El sistema debe mostrar dirección de la clínica y opción para abrir en Google Maps/Apple Maps

---

### Notificaciones a Pacientes

**FR41**: El sistema debe enviar notificación push y SMS cuando solicitud de cita es confirmada por personal

**FR42**: El sistema debe enviar notificación push y SMS cuando solicitud de cita es rechazada por personal

**FR43**: El sistema debe enviar SMS de recordatorio automático 24 horas antes de cita confirmada

**FR44**: El SMS de recordatorio debe incluir: fecha, hora, dentista, dirección de clínica

**FR45**: El sistema debe enviar notificación push y SMS si personal cancela una cita confirmada

**FR46**: El sistema debe registrar log de todas las notificaciones enviadas (tipo, timestamp, estado de entrega)

**FR47**: El sistema debe reintentar envío de SMS si primer intento falla

**FR48**: Pacientes pueden recibir notificaciones push en app móvil (si permisos otorgados)

---

### Autenticación y Acceso del Personal Administrativo

**FR49**: Personal administrativo puede iniciar sesión con email corporativo y contraseña

**FR50**: El sistema debe soportar roles diferenciados: Administrador y Recepcionista

**FR51**: El sistema debe bloquear cuenta de personal después de 5 intentos de login fallidos

**FR52**: Administradores pueden crear, editar y desactivar cuentas de otros usuarios administrativos

**FR53**: Personal puede recuperar contraseña vía email corporativo

**FR54**: El sistema debe cerrar sesión de personal automáticamente después de 30 minutos de inactividad

---

### Gestión de Solicitudes de Citas (Personal)

**FR55**: Personal puede ver dashboard con lista de todas las solicitudes pendientes de validación

**FR56**: El sistema debe mostrar contador de solicitudes pendientes (badge numérico)

**FR57**: Solicitudes pendientes deben ordenarse cronológicamente (más antigua primero)

**FR58**: Personal puede ver detalles completos de solicitud (paciente, fecha/hora, dentista, motivo)

**FR59**: Personal puede ver historial de citas previas del paciente al revisar solicitud

**FR60**: Personal puede aprobar solicitud de cita con un click

**FR61**: Personal puede rechazar solicitud proporcionando razón (lista predefinida o texto libre)

**FR62**: El sistema debe cambiar estado de cita a "Confirmada" automáticamente al aprobar

**FR63**: El sistema debe enviar notificación automática al paciente al validar (aprobar o rechazar) solicitud

**FR64**: El sistema debe agregar cita confirmada al calendario del dentista correspondiente

**FR65**: Personal puede agregar notas internas a una solicitud (visibles solo para personal)

---

### Gestión de Calendario y Disponibilidad (Personal)

**FR66**: Personal puede ver calendario consolidado de los 3 dentistas simultáneamente

**FR67**: Personal puede alternar entre vista consolidada y vista individual por dentista

**FR68**: Personal puede navegar calendario por día, semana o mes

**FR69**: Personal puede ver todas las citas confirmadas en el calendario (color verde)

**FR70**: Personal puede bloquear manualmente slots específicos (ej: "Dentista en capacitación")

**FR71**: Personal puede desbloquear slots previamente bloqueados

**FR72**: Personal puede crear citas manualmente para pacientes que llaman o walk-ins

**FR73**: Personal puede cancelar citas confirmadas proporcionando razón

**FR74**: Personal puede reprogramar citas existentes arrastrando a nuevo slot o editando

**FR75**: El sistema debe prevenir conflictos de horario (no permitir doble reserva en mismo slot)

**FR76**: El sistema debe actualizar disponibilidad en tiempo real cuando se realizan cambios

---

### Configuración de Disponibilidad de Dentistas (Personal)

**FR77**: Administradores pueden definir horario semanal de cada dentista (días y horas de trabajo)

**FR78**: Administradores pueden configurar duración estándar de citas (ej: 30 minutos)

**FR79**: Administradores pueden configurar buffer entre citas (ej: 5 minutos)

**FR80**: Administradores pueden marcar días festivos (no laborables para ningún dentista)

**FR81**: Administradores pueden marcar vacaciones o ausencias por dentista específico

**FR82**: El sistema debe aplicar automáticamente configuración de horarios al generar slots disponibles

**FR83**: Cambios en configuración deben reflejarse inmediatamente en calendario de disponibilidad

---

### Gestión de Pacientes (Personal)

**FR84**: Personal puede buscar pacientes por nombre, email o teléfono

**FR85**: Personal puede ver lista de todos los pacientes registrados

**FR86**: Personal puede ver perfil completo de paciente (información de contacto, historial de citas)

**FR87**: Personal puede editar información de contacto de paciente (en caso de error o solicitud)

**FR88**: Personal puede agregar notas internas al perfil de paciente (ej: "Paciente VIP", "Requiere atención especial")

**FR89**: Personal puede ver estadísticas básicas de paciente (total de citas, no-shows, última visita)

**FR90**: Personal puede desactivar cuenta de paciente si se solicita eliminación (GDPR)

---

### Configuración del Sistema (Administradores)

**FR91**: Administradores pueden gestionar perfiles de los 3 dentistas (nombre, especialidad, email, foto)

**FR92**: Administradores pueden agregar o remover dentistas del sistema

**FR93**: Administradores pueden configurar información de la clínica (nombre, dirección, teléfono)

**FR94**: Administradores pueden configurar horario general de operación de la clínica

**FR95**: Administradores pueden editar plantillas de SMS (recordatorios, confirmaciones)

**FR96**: Administradores pueden configurar tiempo de anticipación para recordatorios SMS (default: 24h)

**FR97**: Administradores pueden crear y gestionar usuarios administrativos (admin, recepcionista)

**FR98**: Administradores pueden asignar roles y permisos a usuarios administrativos

**FR99**: Administradores pueden ver configuración de integración con proveedor de SMS

**FR100**: Administradores pueden acceder a logs de auditoría del sistema

---

### Auditoría y Seguridad

**FR101**: El sistema debe registrar log de todos los accesos a datos de pacientes (quién, cuándo, qué acción)

**FR102**: El sistema debe registrar log de todos los cambios en citas (creación, modificación, cancelación)

**FR103**: Logs deben incluir: timestamp, usuario, acción realizada, datos afectados

**FR104**: Administradores pueden acceder y descargar logs de auditoría

**FR105**: El sistema debe retener logs mínimo 6 meses (cumplimiento GDPR)

**FR106**: El sistema debe cifrar contraseñas usando algoritmo seguro (bcrypt o similar)

**FR107**: El sistema debe usar conexiones HTTPS/TLS para todas las comunicaciones

**FR108**: El sistema debe cifrar datos sensibles en base de datos (información personal de pacientes)

---

### Notificaciones y Comunicaciones del Sistema

**FR109**: El sistema debe integrar con proveedor de SMS confiable (Twilio, AWS SNS u otro)

**FR110**: El sistema debe registrar estado de entrega de cada SMS enviado

**FR111**: El sistema debe notificar a administradores si envío de SMS falla críticamente

**FR112**: El sistema debe soportar notificaciones push para aplicación móvil

**FR113**: El sistema debe enviar notificaciones internas al personal cuando hay nueva solicitud pendiente

**FR114**: Personal debe recibir contador actualizado en tiempo real de solicitudes pendientes

---

### Cumplimiento GDPR y Privacidad

**FR115**: El sistema debe presentar Política de Privacidad accesible desde cualquier pantalla

**FR116**: El sistema debe registrar consentimiento explícito del paciente con timestamp

**FR117**: Pacientes deben poder revocar consentimiento y solicitar eliminación de datos

**FR118**: El sistema debe permitir exportación completa de datos del paciente en formato legible

**FR119**: Administradores deben poder configurar período de retención de datos

**FR120**: El sistema debe eliminar automáticamente datos de pacientes inactivos después del período de retención

**FR121**: El sistema debe proporcionar mecanismo para notificar brechas de seguridad a autoridades si ocurren

---

### Respaldo y Recuperación

**FR122**: El sistema debe realizar backups automáticos diarios de la base de datos

**FR123**: Backups deben retenerse mínimo 30 días

**FR124**: Administradores pueden restaurar base de datos desde backup en caso de fallo

**FR125**: El sistema debe registrar log de todos los backups realizados (timestamp, tamaño, estado)

---

### Total: 125 Functional Requirements para MVP

Estos FRs cubren exhaustivamente:
- ✅ Gestión de cuentas pacientes (18 FRs)
- ✅ Disponibilidad y solicitud de citas (16 FRs)
- ✅ Notificaciones a pacientes (8 FRs)
- ✅ Panel administrativo (26 FRs)
- ✅ Gestión de calendario (11 FRs)
- ✅ Configuración de disponibilidad (7 FRs)
- ✅ Gestión de pacientes (7 FRs)
- ✅ Configuración del sistema (10 FRs)
- ✅ Auditoría y seguridad (8 FRs)
- ✅ Notificaciones del sistema (6 FRs)
- ✅ Cumplimiento GDPR (7 FRs)
- ✅ Respaldo y recuperación (4 FRs)

**Validación de Completitud:**
¿Podría un UX Designer leer SOLO estos FRs y diseñar todas las pantallas necesarias? **SÍ**
¿Podría un Arquitecto leer SOLO estos FRs y diseñar la arquitectura completa? **SÍ**
¿Podría un PM crear épics e historias SOLO de estos FRs? **SÍ**

Estos FRs son el **contrato completo de capacidades** para DentalBooking MVP.

---

## Non-Functional Requirements

Los Non-Functional Requirements (NFRs) definen los atributos de calidad que DentalBooking debe cumplir. Estos son requisitos transversales que afectan a todas las funcionalidades.

---

### Performance

**NFR-P1: Tiempo de Respuesta de UI**
- Objetivo: Interacciones del usuario deben tener feedback visual en <300ms
- Operaciones que toman >500ms deben mostrar indicador de carga
- Justificación: Para alcanzar 60% adopción, sistema debe sentirse instantáneo

**NFR-P2: Carga Inicial de Aplicación Web**
- First Contentful Paint (FCP): <1.5 segundos en conexión 4G
- Time to Interactive (TTI): <3 segundos en conexión 4G
- Lighthouse Performance Score: >90
- Justificación: Primera impresión crítica para adopción

**NFR-P3: Carga de Calendario de Disponibilidad**
- Renderizado de calendario (30 días, 3 dentistas): <1 segundo
- Actualización en tiempo real de slot: <500ms
- Justificación: Interacción más frecuente, debe ser fluida

**NFR-P4: Procesamiento de Solicitud de Cita**
- Desde click "Enviar Solicitud" hasta confirmación visual: <2 segundos
- Registro en base de datos: <1 segundo
- Justificación: Momento crítico de conversión

**NFR-P5: Tiempos de Respuesta del Panel Administrativo**
- Carga de lista de solicitudes pendientes: <1 segundo
- Aprobación/Rechazo de solicitud: <1 segundo (incluye actualización de UI)
- Carga de calendario consolidado: <2 segundos
- Justificación: Eficiencia del personal (objetivo: validar en <2 min)

**NFR-P6: Performance de App Móvil**
- Inicio de app (cold start): <3 segundos
- Navegación entre pantallas: <200ms (animaciones fluidas a 60 FPS)
- Justificación: Experiencia móvil debe igualar o superar web

**NFR-P7: Entrega de SMS**
- SMS de recordatorio enviado dentro de ventana de 24h ±15 minutos
- SMS de confirmación enviado en <5 minutos después de validación
- Tasa de entrega exitosa: >98%
- Justificación: Recordatorios son funcionalidad crítica para reducir no-shows

---

### Security

**NFR-S1: Autenticación y Contraseñas**
- Contraseñas hasheadas con bcrypt (cost factor ≥12)
- Forzar requisitos de complejidad: min 8 caracteres, 1 mayúscula, 1 número
- Bloqueo de cuenta después de 5 intentos fallidos consecutivos
- Tokens de sesión con expiración (24h para pacientes, 8h para personal)

**NFR-S2: Cifrado de Datos**
- Todas las comunicaciones vía HTTPS/TLS 1.3 o superior
- Datos sensibles en base de datos cifrados en reposo (AES-256)
- Datos sensibles: contraseñas, información personal identificable (PII)

**NFR-S3: Control de Acceso Basado en Roles (RBAC)**
- Roles claramente definidos: Paciente, Recepcionista, Administrador
- Permisos granulares por rol (no acceso total por defecto)
- Validación de permisos en backend (no confiar en frontend)

**NFR-S4: Protección contra Ataques Comunes**
- Protección CSRF (Cross-Site Request Forgery) en todos los formularios
- Sanitización de inputs para prevenir SQL Injection y XSS
- Rate limiting en APIs: máximo 100 requests/minuto por IP
- CAPTCHA en registro de pacientes para prevenir bots

**NFR-S5: Auditoría de Seguridad**
- Log de todos los accesos a datos de pacientes (cumplimiento GDPR)
- Log de cambios sensibles (eliminación de pacientes, cambios de configuración)
- Logs inmutables (append-only, no editables)
- Retención de logs: mínimo 6 meses

**NFR-S6: Gestión de Secretos**
- API keys, tokens y credenciales NO hardcoded en código
- Variables de entorno o secrets manager (AWS Secrets Manager, Azure Key Vault)
- Rotación periódica de credenciales sensibles (cada 90 días)

**NFR-S7: Privacidad de Datos (GDPR)**
- Datos personales accesibles solo por usuarios autorizados
- Mecanismo de anonimización para analytics y reporting
- Eliminación completa de datos cuando paciente ejerce derecho al olvido

---

### Scalability

**NFR-SC1: Carga Concurrente de Usuarios**
- Soportar mínimo 100 pacientes navegando simultáneamente sin degradación
- Soportar mínimo 20 solicitudes de citas concurrentes
- Soportar 5 usuarios administrativos trabajando simultáneamente
- Justificación: Clínica de 3 dentistas = aprox. 60-90 citas/día

**NFR-SC2: Crecimiento de Datos**
- Base de datos debe manejar eficientemente ≥10,000 pacientes registrados
- Historial de citas de ≥50,000 registros sin impacto en performance
- Justificación: 3 años de operación con 60% adopción

**NFR-SC3: Escalabilidad Horizontal**
- Arquitectura debe permitir agregar servidores de aplicación sin downtime
- Base de datos debe soportar replicación read-replicas para queries
- Justificación: Preparación para expansión multi-clínica futura

**NFR-SC4: Manejo de Picos de Tráfico**
- Sistema debe manejar 3x tráfico normal durante horarios pico sin caídas
- Horarios pico identificados: lunes 9am-11am (vuelta de fin de semana)
- Auto-scaling configurado para añadir recursos automáticamente

---

### Availability & Reliability

**NFR-A1: Uptime del Sistema**
- Disponibilidad objetivo: 99.5% mensual (permite ~3.6 horas downtime/mes)
- Mantenimientos programados fuera de horario pico (madrugada)
- Justificación: Pacientes acceden 24/7, pero tolerancia a downtime nocturno

**NFR-A2: Recuperación ante Fallos**
- Recovery Time Objective (RTO): 4 horas (tiempo máximo para restaurar)
- Recovery Point Objective (RPO): 24 horas (pérdida de datos máxima aceptable)
- Justificación: Citas son importantes pero no emergencia médica

**NFR-A3: Backups Automáticos**
- Backups diarios automáticos de base de datos (ejecutados a las 2am)
- Backups incrementales cada 6 horas durante día
- Retención: 30 días de backups
- Backups almacenados en región geográfica diferente

**NFR-A4: Monitoreo y Alertas**
- Monitoreo 24/7 de disponibilidad del sistema
- Alertas automáticas si:
  - Tiempo de respuesta >5 segundos
  - Tasa de error >5%
  - CPU >80% por >10 minutos
  - Fallo en envío de SMS
- Administradores reciben alertas vía email/SMS

**NFR-A5: Manejo de Errores Graceful**
- Errores deben mostrar mensajes claros al usuario (no stack traces técnicos)
- Sistema debe degradarse gracefully (ej: si SMS falla, mostrar advertencia pero permitir continuar)
- Validaciones tanto en frontend como backend (no confiar solo en cliente)

---

### Accessibility

**NFR-AC1: Cumplimiento WCAG**
- Nivel de conformidad: WCAG 2.1 AA mínimo
- Contraste de color: mínimo 4.5:1 para texto normal, 3:1 para texto grande
- Todos los elementos interactivos accesibles por teclado (tab navigation)

**NFR-AC2: Compatibilidad con Tecnologías Asistivas**
- Compatible con lectores de pantalla (JAWS, NVDA, VoiceOver)
- Todos los elementos tienen labels ARIA apropiados
- Imágenes con texto alternativo descriptivo

**NFR-AC3: Diseño Inclusivo**
- Tamaño de fuente mínimo: 16px en móvil, 14px en desktop
- Áreas clickables mínimo 44x44px (WCAG 2.5.5)
- Formularios con labels claros y mensajes de error descriptivos
- Soporte para zoom hasta 200% sin pérdida de funcionalidad

**NFR-AC4: Internacionalización (i18n) - Preparación**
- Arquitectura preparada para múltiples idiomas (aunque MVP solo español)
- Formato de fechas adaptable a locale
- Formato de teléfonos flexible (España: +34)

---

### Usability

**NFR-U1: Tiempo de Aprendizaje**
- Pacientes nuevos deben poder completar primera solicitud de cita en <5 minutos sin ayuda
- Personal administrativo debe poder usar panel completo después de 1 hora de capacitación
- Justificación: Objetivo de 60% adopción requiere curva de aprendizaje mínima

**NFR-U2: Tasa de Error del Usuario**
- Tasa de abandono en registro de pacientes: <15%
- Tasa de error en selección de citas (slot incorrecto): <5%
- Medición: Analytics de embudo de conversión

**NFR-U3: Claridad de Comunicación**
- Todos los mensajes del sistema en lenguaje claro (nivel lectura 8vo grado)
- Errores deben ser constructivos (qué salió mal + cómo corregir)
- Estados del sistema siempre visibles (ej: "Solicitud pendiente", "Conectando...")

---

### Compatibility

**NFR-C1: Navegadores Web Soportados**
- Chrome/Edge: últimas 2 versiones (prioridad alta)
- Safari: últimas 2 versiones (prioridad alta)
- Firefox: últimas 2 versiones (prioridad media)
- NO soportar IE11 (obsoleto)

**NFR-C2: Plataformas Móviles Soportadas**
- iOS: 14.0 o superior (últimas 3 major versions)
- Android: 8.0 Oreo o superior (últimas 4 major versions)
- Cobertura objetivo: >95% de dispositivos activos en España

**NFR-C3: Resoluciones de Pantalla**
- Diseño responsive optimizado para:
  - Móvil: 360x640 hasta 414x896 (iPhones, Android)
  - Tablet: 768x1024 hasta 1024x1366 (iPads)
  - Desktop: 1280x720 hasta 1920x1080+

---

### Integration

**NFR-I1: Integración con Proveedor de SMS**
- API de proveedor de SMS (Twilio, AWS SNS, o similar)
- SLA del proveedor: >99% uptime, <5 segundos latencia de entrega
- Soporte para números móviles españoles (+34)
- Logs de entrega para auditoría

**NFR-I2: Notificaciones Push Móvil**
- Firebase Cloud Messaging (FCM) para Android
- Apple Push Notification Service (APNs) para iOS
- Tasa de entrega: >95%

**NFR-I3: Mapas y Geolocalización**
- Integración con Google Maps API (o Apple Maps) para mostrar ubicación de clínica
- Deep linking a apps de mapas nativas

**NFR-I4: Calendario del Dispositivo**
- Generación de archivos .ics estándar para importar citas a Google Calendar, Apple Calendar, Outlook

---

### Maintainability

**NFR-M1: Código Documentado**
- Funciones críticas con comentarios explicativos
- README con instrucciones de setup del entorno de desarrollo
- Documentación de API (endpoints, parámetros, respuestas)

**NFR-M2: Testing**
- Cobertura de tests unitarios: >80% para lógica de negocio crítica
- Tests de integración para flujos principales (registro, solicitud de cita, validación)
- Tests end-to-end automatizados para user journeys críticos

**NFR-M3: Logging y Debugging**
- Logs estructurados con niveles (ERROR, WARN, INFO, DEBUG)
- Logs de errores incluyen contexto suficiente para reproducir
- Environment-specific logging (verbose en dev, conciso en prod)

**NFR-M4: Versionado y Deploy**
- Control de versiones con Git
- Branching strategy clara (ej: Git Flow)
- Proceso de deployment automatizado (CI/CD)
- Rollback capability en caso de deploy fallido

---

### Compliance

**NFR-CO1: GDPR (Reglamento General de Protección de Datos)**
- Cumplimiento completo con GDPR para operación en España
- Política de Privacidad visible y accesible
- Consentimiento explícito registrado
- Mecanismos para ejercer derechos del interesado (acceso, rectificación, eliminación)

**NFR-CO2: LOPD-GDD (Ley Orgánica española)**
- Cumplimiento con requisitos adicionales españoles
- Gestión de consentimiento de menores (<14 años requiere autorización parental)

**NFR-CO3: Retención de Datos**
- Datos de pacientes inactivos eliminados después de período configurable (sugerido: 3 años)
- Datos de citas pasadas retenidos mínimo 6 años (requisito contable español)
- Logs de auditoría retenidos mínimo 6 meses

**NFR-CO4: Notificación de Brechas**
- Proceso documentado para notificar a Agencia Española de Protección de Datos (AEPD) en <72 horas si ocurre brecha
- Proceso para notificar a pacientes afectados

---

### Total: 45 Non-Functional Requirements

Estos NFRs garantizan que DentalBooking no solo FUNCIONA, sino que es:
- ⚡ **Rápido**: Performance optimizado para adopción
- 🔒 **Seguro**: Protección de datos de pacientes (GDPR)
- 📈 **Escalable**: Preparado para crecimiento
- 🌐 **Accesible**: Usable por todos los pacientes
- 🛡️ **Confiable**: Disponibilidad 99.5%, backups automáticos
- 📱 **Compatible**: Funciona en todos los dispositivos modernos
- 🔧 **Mantenible**: Código documentado, testeable, deployable

---

## PRD Summary

Este Product Requirements Document define exhaustivamente DentalBooking, una aplicación web y móvil para gestión de citas de una clínica dental en España.

**Lo que hace especial a DentalBooking:**
El modelo híbrido de validación asíncrona que equilibra autonomía del paciente con control de la clínica, creando una experiencia conveniente sin sacrificar supervisión profesional.

**Números Clave:**
- **125 Functional Requirements** cubriendo todas las capacidades del MVP
- **45 Non-Functional Requirements** garantizando calidad, seguridad y performance
- **Objetivo de Adopción:** 60% de pacientes usando el sistema regularmente
- **KPI #1:** Reducción del 60%+ en carga del personal dedicada a gestión de citas
- **Cumplimiento:** GDPR/LOPD-GDD para operación en España

**Scope del MVP:**
- Portal de pacientes (web + móvil) con solicitud de citas 24/7
- Panel administrativo para validación y gestión de calendario (3 dentistas)
- Sistema de notificaciones SMS automáticas (recordatorios, confirmaciones)
- Cumplimiento GDPR integrado (consentimiento, exportación, eliminación)

**Arquitectura Técnica:**
- Web App responsive + App móvil nativa/híbrida (iOS + Android)
- Autenticación segura con roles (Paciente, Recepcionista, Admin)
- Disponibilidad en tiempo real con sincronización de calendarios
- Integración con proveedor de SMS (Twilio o similar)
- Hosting cloud con disponibilidad 99.5%, backups automáticos

**Este PRD es el contrato completo** para que UX Designers, Architects y Developers creen DentalBooking sin ambigüedades.

---

_Este PRD captura la esencia de DentalBooking: **Conveniencia total para pacientes + Control completo para la clínica + Automatización inteligente** = Sistema que ambos aman usar._

_Creado mediante descubrimiento colaborativo entre BMad y Product Manager AI._
_Fecha: 2025-11-20_

