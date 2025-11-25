# Script para iniciar todos los servicios de DentalBooking
# Fecha: 2025-11-24

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Iniciando DentalBooking Services" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Verificar Docker
Write-Host "1. Verificando Docker..." -ForegroundColor Yellow
try {
    docker --version | Out-Null
    Write-Host "   ✓ Docker disponible" -ForegroundColor Green
} catch {
    Write-Host "   ✗ Docker no está disponible" -ForegroundColor Red
    Write-Host "   Ejecuta Docker Desktop primero" -ForegroundColor Red
    exit 1
}

# 2. Iniciar infraestructura
Write-Host ""
Write-Host "2. Iniciando infraestructura Docker..." -ForegroundColor Yellow
docker-compose up -d

Start-Sleep -Seconds 3

$containers = docker-compose ps --format json | ConvertFrom-Json
$runningCount = ($containers | Where-Object { $_.State -eq "running" }).Count
Write-Host "   ✓ $runningCount contenedores corriendo" -ForegroundColor Green

# 3. Esperar a que PostgreSQL esté listo
Write-Host ""
Write-Host "3. Esperando a que PostgreSQL esté listo..." -ForegroundColor Yellow
$maxAttempts = 30
$attempt = 0
$pgReady = $false

while ($attempt -lt $maxAttempts -and !$pgReady) {
    try {
        $result = docker exec dental_postgres pg_isready -U dental_user -d dental_booking 2>&1
        if ($result -match "accepting connections") {
            $pgReady = $true
            Write-Host "   ✓ PostgreSQL está listo" -ForegroundColor Green
        } else {
            Write-Host "   Esperando PostgreSQL... ($attempt/$maxAttempts)" -ForegroundColor Gray
            Start-Sleep -Seconds 2
            $attempt++
        }
    } catch {
        Write-Host "   Esperando PostgreSQL... ($attempt/$maxAttempts)" -ForegroundColor Gray
        Start-Sleep -Seconds 2
        $attempt++
    }
}

if (!$pgReady) {
    Write-Host "   ✗ PostgreSQL no está listo después de esperar" -ForegroundColor Red
    Write-Host "   Los servicios pueden fallar al iniciar" -ForegroundColor Yellow
}

# 4. Instrucciones para iniciar servicios backend
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Servicios Backend" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Infraestructura lista. Ahora inicia los servicios backend:" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 1 - Auth Service:" -ForegroundColor Yellow
Write-Host "  .\start-auth-service.ps1" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 2 - Gateway Service:" -ForegroundColor Yellow
Write-Host "  .\start-gateway-service.ps1" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 3 - Web App (opcional):" -ForegroundColor Yellow
Write-Host "  cd web-app" -ForegroundColor White
Write-Host "  npm run dev" -ForegroundColor White
Write-Host ""

# 5. URLs de acceso
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " URLs de Acceso" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Infraestructura:" -ForegroundColor Yellow
Write-Host "  - PostgreSQL:      localhost:5432" -ForegroundColor White
Write-Host "  - RabbitMQ Admin:  http://localhost:15672 (guest/guest)" -ForegroundColor White
Write-Host "  - Redis:           localhost:6379" -ForegroundColor White
Write-Host "  - Adminer (DB UI): http://localhost:8090" -ForegroundColor White
Write-Host "  - MailHog (Email): http://localhost:8025" -ForegroundColor White
Write-Host ""
Write-Host "Servicios (después de iniciar):" -ForegroundColor Yellow
Write-Host "  - Auth Service:    http://localhost:8081" -ForegroundColor White
Write-Host "  - API Gateway:     http://localhost:8080" -ForegroundColor White
Write-Host "  - React Web App:   http://localhost:5173" -ForegroundColor White
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " ✓ Infraestructura lista" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan

