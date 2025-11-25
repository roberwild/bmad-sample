# Start Calendar Service
# Story 3.1: Real-Time Availability Calendar API

Write-Host "Iniciando Calendar Service (Puerto 8084)" -ForegroundColor Cyan
Write-Host ""

# Ensure Maven is in PATH
$env:PATH += ";C:\Users\rgutierrez\Maven\apache-maven-3.9.6\bin"

# Navigate to calendar-service directory
cd backend\calendar-service

# Build and run
Write-Host "Compilando Calendar Service..." -ForegroundColor Yellow
mvn clean install -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilacion exitosa" -ForegroundColor Green
    Write-Host ""
    Write-Host "Iniciando servicio..." -ForegroundColor Yellow
    
    mvn spring-boot:run
} else {
    Write-Host "Error en la compilacion" -ForegroundColor Red
    exit 1
}
