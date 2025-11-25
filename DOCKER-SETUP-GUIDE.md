# 🐳 Docker Desktop - Guía de Instalación y Configuración

**Para:** Windows 11  
**Proyecto:** DentalBooking  
**Fecha:** 2025-11-24

---

## 🎯 Objetivo

Instalar y configurar Docker Desktop para ejecutar PostgreSQL, RabbitMQ y Redis necesarios para el backend.

---

## 📥 Opción 1: Instalar Docker Desktop (Si no está instalado)

### Paso 1: Descargar Docker Desktop

1. **Visita:** https://www.docker.com/products/docker-desktop/
2. **Click en:** "Download for Windows"
3. **Archivo:** `Docker Desktop Installer.exe` (~500 MB)

### Paso 2: Ejecutar Instalador

1. **Clic derecho** en el instalador descargado
2. **Selecciona:** "Ejecutar como administrador"
3. **Durante instalación:**
   - ✅ Marca: "Use WSL 2 instead of Hyper-V" (recomendado)
   - ✅ Marca: "Add shortcut to desktop"
4. **Click:** Install
5. **Espera:** 5-10 minutos

### Paso 3: Reiniciar PC

Docker Desktop requiere reinicio del sistema después de la instalación.

```powershell
# Después de instalar
shutdown /r /t 0  # Reiniciar ahora
```

### Paso 4: Iniciar Docker Desktop

1. **Busca:** "Docker Desktop" en el menú de inicio
2. **Inicia** la aplicación
3. **Espera:** Hasta ver el ícono de ballena 🐳 en la bandeja del sistema
4. **Primera vez:** Acepta los términos de servicio

---

## 🔧 Opción 2: Configurar Docker Desktop Existente

Si Docker Desktop ya está instalado pero no funciona:

### A. Verificar si está instalado

```powershell
# Buscar Docker Desktop
Get-ItemProperty HKLM:\Software\Microsoft\Windows\CurrentVersion\Uninstall\* | 
  Where-Object { $_.DisplayName -like "*Docker*" } | 
  Select-Object DisplayName, DisplayVersion, InstallLocation
```

### B. Agregar Docker al PATH

Si está instalado pero no en el PATH:

```powershell
# Verificar ubicación común
$dockerPath = "C:\Program Files\Docker\Docker\resources\bin"

if (Test-Path $dockerPath) {
    # Agregar al PATH de usuario
    $userPath = [Environment]::GetEnvironmentVariable("Path", "User")
    if ($userPath -notlike "*$dockerPath*") {
        [Environment]::SetEnvironmentVariable(
            "Path", 
            "$userPath;$dockerPath", 
            "User"
        )
        Write-Host "Docker agregado al PATH" -ForegroundColor Green
        Write-Host "Cierra y reabre PowerShell" -ForegroundColor Yellow
    }
} else {
    Write-Host "Docker no encontrado en ubicación común" -ForegroundColor Red
}
```

### C. Ejecutar Docker Desktop como Administrador

1. **Busca:** "Docker Desktop" en menú inicio
2. **Clic derecho:** Ejecutar como administrador
3. **Espera:** Hasta que inicie completamente (ícono 🐳 en bandeja)

---

## ✅ Verificar Instalación

### 1. Verificar Docker

```powershell
# Cerrar y reabrir PowerShell primero
docker --version
# Esperado: Docker version 24.x.x o superior

docker ps
# Esperado: Lista vacía de contenedores (si es primera vez)
```

### 2. Verificar Docker Compose

```powershell
docker-compose --version
# Esperado: Docker Compose version 2.x.x
```

---

## 🚀 Iniciar Servicios DentalBooking

Una vez Docker Desktop funcione:

### Paso 1: Navegar al Proyecto

```powershell
cd C:\Proyectos\bmad-sample
```

### Paso 2: Iniciar Contenedores

```powershell
docker-compose up -d
```

**Output esperado:**
```
Creating network "bmad-sample_dental_network" ... done
Creating volume "bmad-sample_postgres_data" ... done
Creating volume "bmad-sample_rabbitmq_data" ... done
Creating volume "bmad-sample_redis_data" ... done
Creating dental_postgres ... done
Creating dental_rabbitmq ... done
Creating dental_redis ... done
Creating dental_adminer ... done
```

### Paso 3: Verificar que Todo Esté Corriendo

```powershell
docker-compose ps
```

**Output esperado:**
```
NAME               STATUS    PORTS
dental_postgres    Up        0.0.0.0:5432->5432/tcp
dental_rabbitmq    Up        0.0.0.0:5672->5672/tcp, 0.0.0.0:15672->15672/tcp
dental_redis       Up        0.0.0.0:6379->6379/tcp
dental_adminer     Up        0.0.0.0:8090->8080/tcp
```

### Paso 4: Verificar Logs (Opcional)

```powershell
# Ver logs de todos los servicios
docker-compose logs

# Ver logs de un servicio específico
docker-compose logs postgres
docker-compose logs rabbitmq
docker-compose logs redis
```

---

## 🔍 Verificar Base de Datos

### Conectar a PostgreSQL

```powershell
docker exec -it dental_postgres psql -U dental_user -d dental_booking
```

**Comandos dentro de psql:**
```sql
-- Listar schemas
\dn

-- Ver tablas de usuarios
\dt dental_booking_users.*;

-- Verificar dentistas
SELECT * FROM dental_booking_users.dentists;

-- Verificar usuario admin
SELECT * FROM dental_booking_users.users WHERE role = 'ADMIN';

-- Salir
\q
```

---

## 🌐 Interfaces Web Disponibles

### Adminer (Database UI)

**URL:** http://localhost:8090

**Credenciales:**
- Sistema: PostgreSQL
- Servidor: postgres
- Usuario: dental_user
- Contraseña: dental_password
- Base de datos: dental_booking

### RabbitMQ Management UI

**URL:** http://localhost:15672

**Credenciales:**
- Usuario: dental_user
- Contraseña: dental_password

---

## ⚠️ Troubleshooting

### Docker Desktop No Inicia

**Problema:** Docker Desktop se queda "Starting..."

**Soluciones:**
1. Reiniciar PC
2. Deshabilitar antivirus temporalmente
3. Verificar que WSL 2 esté instalado:
   ```powershell
   wsl --list --verbose
   ```
4. Actualizar WSL:
   ```powershell
   wsl --update
   ```

### Error: "Hardware assisted virtualization"

**Solución:** Habilitar Virtualización en BIOS
1. Reiniciar PC
2. Entrar a BIOS (F2, F10, o DEL según fabricante)
3. Buscar: Intel VT-x o AMD-V
4. Habilitar
5. Guardar y salir

### Puerto Ya en Uso

**Problema:** `Error: bind: address already in use`

**Solución:**
```powershell
# Encontrar proceso usando el puerto (ej: 5432)
netstat -ano | findstr :5432

# Matar el proceso (reemplaza PID)
taskkill /PID <PID> /F
```

### Contenedores No Inician

**Solución:**
```powershell
# Detener todo
docker-compose down

# Limpiar volúmenes (CUIDADO: borra datos)
docker-compose down -v

# Reiniciar
docker-compose up -d
```

---

## 🎯 Próximos Pasos Después de Docker

Una vez Docker funcione:

### 1. Iniciar Auth Service

```powershell
cd C:\Proyectos\bmad-sample\backend\auth-service
mvn spring-boot:run
```

Espera: "Started AuthServiceApplication in X seconds"

### 2. Iniciar Gateway Service

```powershell
# Nueva terminal
cd C:\Proyectos\bmad-sample\backend\gateway-service
mvn spring-boot:run
```

Espera: "Started GatewayServiceApplication in X seconds"

### 3. Verificar React App

```powershell
# Ya debería estar corriendo en http://localhost:5173
cd C:\Proyectos\bmad-sample\web-app
npm run dev
```

### 4. Probar Sistema Completo

```powershell
# Ejecutar script de prueba
cd C:\Proyectos\bmad-sample
.\test-system.ps1
```

O probar manualmente:
1. Abrir: http://localhost:5173
2. Click en "Regístrate"
3. Completar formulario
4. Submit → Debería redirigir a Dashboard

---

## 📚 Recursos Adicionales

### Documentación Docker
- [Docker Desktop Windows](https://docs.docker.com/desktop/install/windows-install/)
- [WSL 2 Backend](https://docs.docker.com/desktop/wsl/)
- [Docker Compose](https://docs.docker.com/compose/)

### Comandos Útiles

```powershell
# Estado de Docker
docker info

# Listar contenedores
docker ps -a

# Logs en tiempo real
docker-compose logs -f

# Detener servicios
docker-compose stop

# Iniciar servicios
docker-compose start

# Reiniciar un servicio
docker-compose restart postgres

# Eliminar todo (CUIDADO)
docker-compose down -v
docker system prune -a
```

---

## ✅ Checklist de Verificación

- [ ] Docker Desktop instalado
- [ ] Docker Desktop iniciado (ícono 🐳 visible)
- [ ] `docker --version` funciona
- [ ] `docker-compose up -d` ejecutado
- [ ] 4 contenedores corriendo (postgres, rabbitmq, redis, adminer)
- [ ] Adminer accesible (http://localhost:8090)
- [ ] Base de datos contiene schemas y tablas
- [ ] Auth Service inicia sin errores
- [ ] Gateway Service inicia sin errores
- [ ] React app muestra login/register
- [ ] Registro de usuario funciona end-to-end

---

**Una vez completado este checklist, el sistema DentalBooking estará 100% funcional!** 🎉

**Tiempo estimado:** 15-30 minutos (dependiendo de si hay que instalar Docker Desktop)

---

**¿Necesitas ayuda?** Revisa la sección de Troubleshooting o consulta los logs:
```powershell
docker-compose logs --tail=50
```

