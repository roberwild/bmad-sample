# ✅ Diagramas de Secuencia UML Generados

**Fecha:** 2025-11-24  
**Proyecto:** DentalBooking  
**Total:** 10 diagramas en formato PNG

---

## 📁 Ubicación

```
C:\Proyectos\bmad-sample\docs\diagrams\
```

El explorador de archivos se ha abierto automáticamente en esta carpeta.

---

## 📊 Archivos PNG Generados

| # | Archivo | Caso de Uso | Tamaño |
|---|---------|-------------|--------|
| 1 | `01-registro-paciente.png` | Registro completo de paciente nuevo | 103.3 KB |
| 2 | `02-login-usuario.png` | Login con rate limiting y bloqueo de cuenta | 247.4 KB |
| 3 | `03-solicitar-cita.png` | Ver disponibilidad + crear solicitud (con locks Redis) | 248.0 KB |
| 4 | `04-validacion-cita-admin.png` | Admin confirma citas + envío SMS | 194.8 KB |
| 5 | `05-recordatorio-sms.png` | Job automático recordatorios 24h antes | 195.8 KB |
| 6 | `06-verificacion-email.png` | Verificar email con código de 6 dígitos | 180.5 KB |
| 7 | `07-refresh-token.png` | Renovar access token automáticamente | 154.7 KB |
| 8 | `08-recuperacion-password.png` | Reset password en 2 pasos | 248.4 KB |
| 9 | `09-actualizar-perfil.png` | Actualizar datos personales y preferencias | 107.6 KB |
| 10 | `10-gdpr-eliminacion.png` | Eliminar cuenta (derecho GDPR) | 176.5 KB |

**Tamaño total:** ~1.86 MB  
**Formato:** PNG (1920x1080 px, fondo transparente)

---

## 🎯 Cada Diagrama Muestra

✅ **Todos los microservicios involucrados** (con puertos)  
✅ **Comunicación síncrona** (HTTP/REST entre servicios)  
✅ **Comunicación asíncrona** (Eventos RabbitMQ)  
✅ **Interacción con base de datos** (PostgreSQL)  
✅ **Uso de Redis** (cache + locks optimistas)  
✅ **Manejo de errores** (alts con casos de error)  
✅ **Auditoría** (logs de eventos importantes)  
✅ **Integraciones externas** (AWS SNS para SMS)

---

## 📚 Documentación Incluida

### 1. README Completo
**Archivo:** `docs/diagrams/README.md`

Contiene:
- Descripción detallada de cada diagrama
- Microservicios involucrados en cada caso
- Eventos RabbitMQ publicados/consumidos
- Características técnicas de cada flujo
- Resumen de comunicación entre servicios
- Uso de Redis para cache y locks
- Instrucciones para regenerar

### 2. Guía para Teams
**Archivo:** `docs/diagrams/GUIA-TEAMS.md`

Contiene:
- Cómo compartir en chats de Teams
- Cómo compartir en canales
- Cómo crear pestañas con los diagramas
- Tips para presentaciones
- Plantillas de mensajes sugeridos
- Contexto de arquitectura para acompañar

### 3. Archivos Fuente Mermaid
**Archivos:** `docs/diagrams/*.mmd`

Los 10 archivos fuente en formato Mermaid están incluidos por si necesitas:
- Editar los diagramas
- Regenerar con cambios
- Versionar en Git
- Ver la sintaxis Mermaid

---

## 🚀 Cómo Compartir en Teams

### Opción Rápida
1. Abre el chat/canal donde quieras compartir
2. Haz clic en adjuntar (📎)
3. Navega a: `C:\Proyectos\bmad-sample\docs\diagrams\`
4. Selecciona los PNG que necesites
5. Agrega el mensaje sugerido (ver GUIA-TEAMS.md)
6. Envía

### Mensaje Sugerido para Teams
```
📊 Diagramas de Secuencia - DentalBooking

Adjunto los diagramas UML que muestran la comunicación 
entre los 8 microservicios del sistema:

✓ API Gateway routing
✓ Eventos RabbitMQ
✓ Transacciones PostgreSQL
✓ Cache y locks con Redis
✓ Manejo de errores
✓ Auditoría completa

Ver README.md para descripción detallada.
```

---

## 🎨 Características Técnicas

### Formato
- **Resolución:** 1920x1080 px (Full HD)
- **Formato:** PNG
- **Fondo:** Transparente
- **Calidad:** Alta definición
- **Compatible con:** PowerPoint, Google Slides, Teams, Confluence, etc.

### Contenido
- **Actores:** Usuario, Admin, Patient
- **Servicios:** 8 microservicios + Gateway
- **Infraestructura:** PostgreSQL, RabbitMQ, Redis, AWS SNS
- **Patrones:** Event-driven, CQRS, Optimistic Locking, Saga

---

## 📋 Arquitectura del Sistema (Resumen)

### Microservicios
1. **Gateway Service (8080)** - Punto de entrada único, rate limiting
2. **Auth Service (8081)** - OAuth 2.0, JWT, verificación email
3. **User Service (8082)** - Perfiles, GDPR
4. **Appointment Service (8083)** - Solicitudes y confirmación de citas
5. **Calendar Service (8084)** - Disponibilidad en tiempo real
6. **Notification Service (8085)** - SMS (AWS SNS) + Email + Push
7. **Admin Service (8086)** - Portal administrativo
8. **Audit Service (8088)** - Logs inmutables, compliance

### Comunicación
- **Síncrona:** REST APIs entre servicios
- **Asíncrona:** RabbitMQ (13 tipos de eventos)
- **Cache:** Redis (disponibilidad, TTL: 60s)
- **Locks:** Redis (prevenir double-booking)

---

## 🔄 Regenerar Diagramas (Si Necesitas Editar)

```powershell
# Navegar a la carpeta
cd C:\Proyectos\bmad-sample\docs\diagrams

# Editar archivo Mermaid
notepad 01-registro-paciente.mmd

# Regenerar PNG
mmdc -i 01-registro-paciente.mmd -o 01-registro-paciente.png -w 1920 -H 1080 -b transparent

# O regenerar todos
Get-ChildItem -Filter "*.mmd" | ForEach-Object {
    mmdc -i $_.Name -o "$($_.BaseName).png" -w 1920 -H 1080 -b transparent
}
```

---

## ✅ Todo Listo Para Compartir

Los diagramas están optimizados para:
- ✅ Presentaciones en Teams
- ✅ PowerPoint/Google Slides
- ✅ Documentación técnica
- ✅ Onboarding de desarrolladores
- ✅ Revisiones de arquitectura
- ✅ Compartir con stakeholders

---

## 📞 Archivos de Referencia

| Archivo | Descripción |
|---------|-------------|
| `docs/diagrams/README.md` | Documentación completa de cada diagrama |
| `docs/diagrams/GUIA-TEAMS.md` | Guía paso a paso para compartir en Teams |
| `docs/diagrams/*.png` | 10 diagramas en alta calidad |
| `docs/diagrams/*.mmd` | Archivos fuente Mermaid editables |
| `docs/architecture.md` | Documentación completa de arquitectura |
| `docs/prd.md` | Product Requirements Document |

---

## 🎉 Resumen

**✅ 10 diagramas generados** en formato PNG  
**✅ Alta calidad** (1920x1080, Full HD)  
**✅ Documentación completa** incluida  
**✅ Listos para Teams** y presentaciones  
**✅ Archivos fuente** disponibles para editar  

**Explorador abierto en:** `C:\Proyectos\bmad-sample\docs\diagrams\`

---

**¡Listos para compartir con tu equipo en Teams!** 🚀


