# 📤 Guía para Compartir Diagramas en Teams

## ✅ Archivos Listos

Se han generado **10 diagramas de secuencia UML** en formato PNG de alta calidad:

- **Ubicación:** `docs/diagrams/`
- **Formato:** PNG (1920x1080 px)
- **Fondo:** Transparente
- **Tamaño promedio:** ~186 KB por archivo
- **Total:** 10 archivos

---

## 📋 Lista de Diagramas

| # | Archivo | Descripción | Tamaño |
|---|---------|-------------|--------|
| 1 | `01-registro-paciente.png` | Registro de nuevo paciente | 103 KB |
| 2 | `02-login-usuario.png` | Login con rate limiting | 247 KB |
| 3 | `03-solicitar-cita.png` | Ver disponibilidad + solicitar cita | 248 KB |
| 4 | `04-validacion-cita-admin.png` | Admin confirma citas pendientes | 195 KB |
| 5 | `05-recordatorio-sms.png` | Job automático 24h antes | 196 KB |
| 6 | `06-verificacion-email.png` | Activar cuenta con código | 181 KB |
| 7 | `07-refresh-token.png` | Renovar access token | 155 KB |
| 8 | `08-recuperacion-password.png` | Reset password (2 pasos) | 248 KB |
| 9 | `09-actualizar-perfil.png` | Editar datos personales | 108 KB |
| 10 | `10-gdpr-eliminacion.png` | Eliminar cuenta (GDPR) | 177 KB |

---

## 🚀 Cómo Compartir en Microsoft Teams

### Opción 1: Compartir en un Chat

1. **Abre el chat** donde quieres compartir
2. **Haz clic en el icono de adjuntar** (📎)
3. **Selecciona "Explorar"** o arrastra los archivos
4. **Navega a:** `C:\Proyectos\bmad-sample\docs\diagrams\`
5. **Selecciona los PNG** que quieras compartir (puedes seleccionar múltiples con Ctrl+Click)
6. **Haz clic en "Abrir"**
7. **Agrega un mensaje** descriptivo
8. **Envía**

**Mensaje sugerido:**
```
📊 Diagramas de Secuencia - DentalBooking

Aquí están los diagramas UML que muestran cómo se comunican 
los 8 microservicios para cada caso de uso:

1️⃣ Registro de Paciente
2️⃣ Login de Usuario
3️⃣ Solicitar Cita (con locks optimistas Redis)
4️⃣ Validación Admin + SMS
5️⃣ Recordatorio Automático 24h
6️⃣ Verificación Email
7️⃣ Refresh Token
8️⃣ Recuperación Password
9️⃣ Actualizar Perfil
🔟 GDPR Eliminación

Cada diagrama muestra:
✓ API Gateway routing
✓ Comunicación entre microservicios
✓ Eventos RabbitMQ
✓ Transacciones de base de datos
✓ Manejo de errores

Ver README.md para descripción detallada de cada uno.
```

---

### Opción 2: Compartir en un Canal

1. **Abre el canal** del equipo
2. **Haz clic en "Nuevo mensaje"**
3. **Haz clic en el icono de adjuntar** (📎)
4. **Selecciona "Cargar desde mi computadora"**
5. **Navega a:** `C:\Proyectos\bmad-sample\docs\diagrams\`
6. **Selecciona todos los PNG** (Ctrl+A)
7. **Haz clic en "Abrir"**
8. **Escribe el título:** "📊 Diagramas de Arquitectura - DentalBooking"
9. **Publica**

---

### Opción 3: Crear una Pestaña en Teams

1. **En un canal, haz clic en "+"** (Agregar una pestaña)
2. **Selecciona "Archivos"**
3. **Sube todos los PNG** a la pestaña
4. **Nombra la pestaña:** "📊 Diagramas Arquitectura"
5. Los miembros del equipo podrán acceder siempre

---

### Opción 4: OneDrive/SharePoint

1. **Sube los PNG a OneDrive** o carpeta de SharePoint del equipo
2. **Comparte el link** en Teams
3. **Ventaja:** Versión única actualizable
4. **Formato del mensaje:**

```
📊 Diagramas de Arquitectura

He subido los 10 diagramas de secuencia UML a OneDrive:
🔗 [Ver Diagramas](LINK_ONEDRIVE_AQUI)

Incluye todos los casos de uso con comunicación entre microservicios.
```

---

## 💡 Tips para Presentaciones

### En una Reunión de Teams

1. **Comparte pantalla**
2. **Abre el explorador de Windows** en la carpeta de diagramas
3. **Abre los PNG con el Visor de fotos de Windows**
4. **Navega entre diagramas** con las flechas del teclado
5. **Haz zoom** si necesitas mostrar detalles

### En PowerPoint

1. **Crea una presentación**
2. **Inserta → Imágenes**
3. **Selecciona los PNG**
4. **Un diagrama por slide**
5. **Agrega título y notas** de cada diagrama (usa README.md como referencia)

**Plantilla sugerida:**
```
Slide 1: Portada - "Arquitectura DentalBooking"
Slide 2: Diagrama 01 - Registro de Paciente
  - Bullet: Auth Service genera JWT
  - Bullet: Notificación por email
  - Bullet: Auditoría completa
Slide 3: Diagrama 02 - Login
  ...
```

---

## 📝 Contexto Adicional (para acompañar los diagramas)

### Arquitectura del Sistema

**8 Microservicios:**
- Auth Service (8081) - OAuth 2.0 + JWT
- User Service (8082) - Gestión usuarios
- Appointment Service (8083) - Citas
- Calendar Service (8084) - Disponibilidad
- Notification Service (8085) - SMS/Email/Push
- Admin Service (8086) - Portal admin
- Audit Service (8088) - Auditoría
- Gateway Service (8080) - API Gateway

**Infraestructura:**
- PostgreSQL 15 (Base de datos)
- RabbitMQ 3 (Event-driven messaging)
- Redis 7 (Cache + Locks optimistas)
- AWS SNS (SMS)
- Firebase (Push notifications)

### Patrones de Diseño Aplicados

✓ **API Gateway Pattern** - Punto de entrada único  
✓ **Event-Driven Architecture** - RabbitMQ para desacoplamiento  
✓ **CQRS Lite** - Separación de comandos y queries  
✓ **Optimistic Locking** - Redis locks para prevenir double-booking  
✓ **Circuit Breaker** - Resilience4j (no mostrado en diagramas)  
✓ **Saga Pattern** - Para transacciones distribuidas (ej: GDPR deletion)  
✓ **Audit Log Pattern** - Inmutable append-only logs  
✓ **Cache-Aside** - Redis para disponibilidad  

---

## 🎨 Personalización (Si Necesitas Editar)

Los archivos fuente Mermaid (`.mmd`) están disponibles en la misma carpeta.

**Para regenerar con cambios:**

```powershell
cd docs/diagrams

# Edita el archivo .mmd con tu editor favorito
notepad 01-registro-paciente.mmd

# Regenera el PNG
mmdc -i 01-registro-paciente.mmd -o 01-registro-paciente.png -w 1920 -H 1080 -b transparent
```

---

## 📊 Métricas de los Diagramas

| Métrica | Valor |
|---------|-------|
| **Total diagramas** | 10 |
| **Tamaño total** | ~1.86 MB |
| **Formato** | PNG |
| **Resolución** | 1920x1080 (Full HD) |
| **Fondo** | Transparente |
| **Microservicios cubiertos** | 8 servicios |
| **Casos de uso** | 10 flujos completos |
| **Eventos RabbitMQ** | 13 tipos documentados |

---

## ✅ Checklist Antes de Compartir

- [x] Todos los diagramas generados (10/10)
- [x] Calidad de imagen verificada (Full HD)
- [x] README.md con descripciones detalladas
- [ ] Revisar que los diagramas sean actuales con el código
- [ ] Preparar contexto adicional si es necesario
- [ ] Decidir canal/chat donde compartir
- [ ] Escribir mensaje descriptivo

---

## 🔗 Enlaces Útiles

- **README completo:** `docs/diagrams/README.md`
- **Archivos fuente:** `docs/diagrams/*.mmd`
- **Documentación arquitectura:** `docs/architecture.md`
- **PRD completo:** `docs/prd.md`

---

**¡Listos para compartir!** 🚀

Los diagramas están optimizados para Teams, presentaciones y documentación técnica.


