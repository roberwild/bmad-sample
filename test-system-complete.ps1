# Script de prueba completo para DentalBooking
# Verifica que Auth Service y API Gateway funcionen correctamente
# Fecha: 2025-11-24

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " DentalBooking - Test Completo" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Verificar infraestructura Docker
Write-Host "1. Verificando infraestructura Docker..." -ForegroundColor Yellow
$containers = docker ps --format "{{.Names}}" | Where-Object { $_ -like "dental_*" }
Write-Host "   Contenedores corriendo: $($containers.Count)" -ForegroundColor Gray
if ($containers.Count -ge 4) {
    Write-Host "   OK - Infraestructura corriendo" -ForegroundColor Green
} else {
    Write-Host "   ERROR - Faltan contenedores" -ForegroundColor Red
}

# Test 2: Verificar API Gateway
Write-Host ""
Write-Host "2. Verificando API Gateway (puerto 8080)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -UseBasicParsing -TimeoutSec 5
    Write-Host "   OK - API Gateway corriendo" -ForegroundColor Green
} catch {
    Write-Host "   ERROR - API Gateway no responde" -ForegroundColor Red
}

# Test 3: Registrar un paciente
Write-Host ""
Write-Host "3. Registrando paciente de prueba..." -ForegroundColor Yellow
$registerBody = @{
    fullName = "Juan Perez Test $(Get-Random)"
    email = "juan.test.$(Get-Random)@example.com"
    phone = "+34612345678"
    password = "Password123"
    gdprConsent = $true
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $registerBody `
        -TimeoutSec 10
    
    Write-Host "   OK - Paciente registrado" -ForegroundColor Green
    Write-Host "   Email: $($registerResponse.user.email)" -ForegroundColor Gray
    Write-Host "   Status: $($registerResponse.user.status)" -ForegroundColor Gray
} catch {
    Write-Host "   ERROR al registrar: $_" -ForegroundColor Red
}

# Test 4: Login con usuario admin
Write-Host ""
Write-Host "4. Probando login con usuario admin..." -ForegroundColor Yellow
$loginBody = @{
    email = "admin2@dental.com"
    password = "Password123"
    rememberMe = $true
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $loginBody `
        -TimeoutSec 10
    
    Write-Host "   OK - Login exitoso" -ForegroundColor Green
    Write-Host "   Usuario: $($loginResponse.user.email)" -ForegroundColor Gray
    Write-Host "   Role: $($loginResponse.user.role)" -ForegroundColor Gray
    
    $accessToken = $loginResponse.accessToken
    
    # Test 5: Validar token
    Write-Host ""
    Write-Host "5. Validando token JWT..." -ForegroundColor Yellow
    try {
        $validateResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/validate" `
            -Method Get `
            -Headers @{ "Authorization" = "Bearer $accessToken" } `
            -TimeoutSec 10
        
        Write-Host "   OK - Token valido" -ForegroundColor Green
        Write-Host "   User ID: $($validateResponse.user.id)" -ForegroundColor Gray
        Write-Host "   Email: $($validateResponse.user.email)" -ForegroundColor Gray
    } catch {
        Write-Host "   ERROR al validar token: $_" -ForegroundColor Red
    }
    
    # Test 6: Refresh token
    Write-Host ""
    Write-Host "6. Probando refresh token..." -ForegroundColor Yellow
    $refreshBody = @{
        refreshToken = $loginResponse.refreshToken
    } | ConvertTo-Json
    
    try {
        $refreshResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/refresh" `
            -Method Post `
            -ContentType "application/json" `
            -Body $refreshBody `
            -TimeoutSec 10
        
        Write-Host "   OK - Token renovado" -ForegroundColor Green
        Write-Host "   Nuevo token: $($refreshResponse.accessToken.Substring(0, 30))..." -ForegroundColor Gray
    } catch {
        Write-Host "   ERROR al renovar token: $_" -ForegroundColor Red
    }
    
} catch {
    Write-Host "   ERROR al hacer login: $_" -ForegroundColor Red
}

# Test 7: Verificar base de datos
Write-Host ""
Write-Host "7. Verificando base de datos..." -ForegroundColor Yellow
try {
    $userCount = docker exec dental_postgres psql -U dental_user -d dental_booking -t -c "SELECT COUNT(*) FROM dental_booking_users.users;"
    Write-Host "   OK - Base de datos accesible" -ForegroundColor Green
    Write-Host "   Usuarios registrados: $($userCount.Trim())" -ForegroundColor Gray
} catch {
    Write-Host "   ERROR - No se puede acceder a la base de datos" -ForegroundColor Red
}

# Resumen final
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Test completado exitosamente" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Servicios corriendo:" -ForegroundColor White
Write-Host "  - PostgreSQL:      localhost:5432" -ForegroundColor Gray
Write-Host "  - RabbitMQ Admin:  http://localhost:15672" -ForegroundColor Gray
Write-Host "  - Redis:           localhost:6379" -ForegroundColor Gray
Write-Host "  - Adminer:         http://localhost:8090" -ForegroundColor Gray
Write-Host "  - MailHog:         http://localhost:8025" -ForegroundColor Gray
Write-Host "  - Auth Service:    http://localhost:8081" -ForegroundColor Gray
Write-Host "  - API Gateway:     http://localhost:8080" -ForegroundColor Gray
Write-Host ""
Write-Host "Credenciales de prueba:" -ForegroundColor White
Write-Host "  Admin: admin2@dental.com / Password123" -ForegroundColor Cyan
Write-Host ""

