# Check Services Status
# Script para verificar el estado de todos los servicios

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   DENTAL BOOKING - SERVICE STATUS" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Docker Services
Write-Host "DOCKER SERVICES:" -ForegroundColor Yellow
Write-Host ""
docker-compose ps
Write-Host ""

# Java Services
Write-Host "JAVA SERVICES:" -ForegroundColor Yellow
Write-Host ""
$javaProcesses = Get-Process java -ErrorAction SilentlyContinue
if ($javaProcesses) {
    Write-Host "  Running Java processes: $($javaProcesses.Count)" -ForegroundColor Green
} else {
    Write-Host "  No Java processes running" -ForegroundColor Red
}
Write-Host ""

# HTTP Health Checks
Write-Host "HEALTH CHECKS:" -ForegroundColor Yellow
Write-Host ""

# Auth Service (8081)
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/api/v1/auth/validate" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "  Auth Service (8081):       OK" -ForegroundColor Green
} catch {
    Write-Host "  Auth Service (8081):       DOWN" -ForegroundColor Red
}

# Gateway (8080)
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "  Gateway (8080):            OK" -ForegroundColor Green
} catch {
    Write-Host "  Gateway (8080):            DOWN" -ForegroundColor Red
}

# Appointment Service (8083)
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8083/api/v1/appointments/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "  Appointment Service (8083): OK" -ForegroundColor Green
} catch {
    Write-Host "  Appointment Service (8083): DOWN" -ForegroundColor Red
}

# Calendar Service (8084)
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8084/api/v1/calendar/health" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "  Calendar Service (8084):   OK" -ForegroundColor Green
} catch {
    Write-Host "  Calendar Service (8084):   DOWN" -ForegroundColor Red
}

# React App (5173)
try {
    $response = Invoke-WebRequest -Uri "http://localhost:5173" -Method GET -TimeoutSec 2 -ErrorAction Stop
    Write-Host "  React App (5173):          OK" -ForegroundColor Green
} catch {
    Write-Host "  React App (5173):          DOWN" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  React App: http://localhost:5173" -ForegroundColor White
Write-Host "  MailHog:   http://localhost:8025" -ForegroundColor White
Write-Host "  Adminer:   http://localhost:8090" -ForegroundColor White
Write-Host "========================================" -ForegroundColor Cyan

