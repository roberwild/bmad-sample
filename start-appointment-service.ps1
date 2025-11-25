# Start Appointment Service
# Story 4.1: Appointment Request Form

Write-Host "Iniciando Appointment Service (Puerto 8083)" -ForegroundColor Cyan
Write-Host ""

# Ensure Maven is in PATH
$env:PATH += ";C:\Users\rgutierrez\Maven\apache-maven-3.9.6\bin"

# Navigate to appointment-service directory
cd backend\appointment-service

# Build and run
Write-Host "Compilando Appointment Service..." -ForegroundColor Yellow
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

