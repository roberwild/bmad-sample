# Script de prueba para DentalBooking
# Verifica que Auth Service y API Gateway funcionen correctamente

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " DentalBooking - Test del Sistema" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Verificar Auth Service
Write-Host "1. Verificando Auth Service (puerto 8081)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8081/actuator/health" -UseBasicParsing -TimeoutSec 5
    if ($response.StatusCode -eq 200) {
        Write-Host "   OK - Auth Service esta corriendo" -ForegroundColor Green
    }
} catch {
    Write-Host "   ERROR - Auth Service no responde" -ForegroundColor Red
    Write-Host "   Asegurate de que auth-service este corriendo" -ForegroundColor Yellow
}

# 2. Verificar API Gateway
Write-Host ""
Write-Host "2. Verificando API Gateway (puerto 8080)..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -UseBasicParsing -TimeoutSec 5
    if ($response.StatusCode -eq 200) {
        Write-Host "   OK - API Gateway esta corriendo" -ForegroundColor Green
    }
} catch {
    Write-Host "   ERROR - API Gateway no responde" -ForegroundColor Red
    Write-Host "   Asegurate de que gateway-service este corriendo" -ForegroundColor Yellow
}

# 3. Registrar un paciente de prueba
Write-Host ""
Write-Host "3. Registrando paciente de prueba..." -ForegroundColor Yellow
$registerBody = @{
    fullName = "Juan Perez Test"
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
    
    Write-Host "   OK - Paciente registrado exitosamente" -ForegroundColor Green
    Write-Host "   Email: $($registerResponse.user.email)" -ForegroundColor Gray
    Write-Host "   Role: $($registerResponse.user.role)" -ForegroundColor Gray
    Write-Host "   Token: $($registerResponse.accessToken.Substring(0, 20))..." -ForegroundColor Gray
    
    $accessToken = $registerResponse.accessToken
    $userEmail = $registerResponse.user.email
    
    # 4. Validar token
    Write-Host ""
    Write-Host "4. Validando token..." -ForegroundColor Yellow
    try {
        $validateResponse = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/auth/validate" `
            -Method Get `
            -Headers @{ "Authorization" = "Bearer $accessToken" } `
            -TimeoutSec 10
        
        Write-Host "   OK - Token valido" -ForegroundColor Green
        Write-Host "   User ID: $($validateResponse.user.id)" -ForegroundColor Gray
        Write-Host "   Status: $($validateResponse.user.status)" -ForegroundColor Gray
    } catch {
        Write-Host "   ERROR al validar token: $_" -ForegroundColor Red
    }
    
    # 5. Login con el usuario registrado
    Write-Host ""
    Write-Host "5. Haciendo login con el usuario registrado..." -ForegroundColor Yellow
    $loginBody = @{
        email = $userEmail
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
        Write-Host "   Nuevo access token: $($loginResponse.accessToken.Substring(0, 20))..." -ForegroundColor Gray
        Write-Host "   Refresh token: $($loginResponse.refreshToken.Substring(0, 20))..." -ForegroundColor Gray
    } catch {
        Write-Host "   ERROR al hacer login: $_" -ForegroundColor Red
    }
    
} catch {
    Write-Host "   ERROR al registrar paciente: $_" -ForegroundColor Red
    Write-Host "   Mensaje: $($_.Exception.Message)" -ForegroundColor Red
}

# Resumen final
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Prueba completada" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Servicios corriendo:" -ForegroundColor White
Write-Host "  - Auth Service: http://localhost:8081" -ForegroundColor Gray
Write-Host "  - API Gateway: http://localhost:8080" -ForegroundColor Gray
Write-Host ""
Write-Host "Endpoints disponibles:" -ForegroundColor White
Write-Host "  - POST /api/v1/auth/register" -ForegroundColor Gray
Write-Host "  - POST /api/v1/auth/login" -ForegroundColor Gray
Write-Host "  - GET  /api/v1/auth/validate" -ForegroundColor Gray
Write-Host "  - POST /api/v1/auth/refresh" -ForegroundColor Gray
Write-Host "  - POST /api/v1/auth/logout" -ForegroundColor Gray
Write-Host ""

