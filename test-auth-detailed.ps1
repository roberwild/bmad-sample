# Script de prueba detallado para Auth Service
# Incluye debugging y manejo de errores

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Test Auth Service - Debugging" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Verificar que el servicio responde
Write-Host "1. Verificando que Auth Service responde..." -ForegroundColor Yellow
try {
    $health = Invoke-WebRequest -Uri "http://localhost:8081/actuator/health" -UseBasicParsing -TimeoutSec 5
    Write-Host "   OK - Status: $($health.StatusCode)" -ForegroundColor Green
} catch {
    Write-Host "   ERROR - Auth Service no responde" -ForegroundColor Red
    Write-Host "   Asegurate de que mvn spring-boot:run este corriendo" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# Test 2: Registro con datos validos
Write-Host "2. Probando registro con datos validos..." -ForegroundColor Yellow

$registerData = @{
    fullName = "Juan Perez Garcia"
    email = "juan.test.$(Get-Random -Minimum 1000 -Maximum 9999)@example.com"
    phone = "+34612345678"
    password = "Password123"
    gdprConsent = $true
}

$jsonBody = $registerData | ConvertTo-Json
Write-Host "   JSON enviado:" -ForegroundColor Gray
Write-Host $jsonBody -ForegroundColor DarkGray
Write-Host ""

try {
    $response = Invoke-RestMethod `
        -Uri "http://localhost:8081/api/v1/auth/register" `
        -Method Post `
        -ContentType "application/json; charset=utf-8" `
        -Body $jsonBody `
        -TimeoutSec 10 `
        -ErrorAction Stop

    Write-Host "   SUCCESS!" -ForegroundColor Green
    Write-Host "   Email: $($response.user.email)" -ForegroundColor White
    Write-Host "   Name: $($response.user.fullName)" -ForegroundColor White
    Write-Host "   Role: $($response.user.role)" -ForegroundColor White
    Write-Host "   Status: $($response.user.status)" -ForegroundColor White
    Write-Host "   Token: $($response.accessToken.Substring(0, 30))..." -ForegroundColor Gray
    
    # Guardar para pruebas posteriores
    $global:testEmail = $response.user.email
    $global:testToken = $response.accessToken

} catch {
    Write-Host "   ERROR" -ForegroundColor Red
    Write-Host "   Status: $($_.Exception.Response.StatusCode.Value__)" -ForegroundColor Red
    Write-Host "   Message: $($_.Exception.Message)" -ForegroundColor Red
    
    # Intentar leer el cuerpo de la respuesta de error
    if ($_.ErrorDetails) {
        Write-Host "   Details:" -ForegroundColor Yellow
        Write-Host $_.ErrorDetails.Message -ForegroundColor Yellow
    }
    
    if ($_.Exception.Response) {
        try {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $reader.BaseStream.Position = 0
            $reader.DiscardBufferedData()
            $responseBody = $reader.ReadToEnd()
            Write-Host "   Response Body:" -ForegroundColor Yellow
            Write-Host $responseBody -ForegroundColor Yellow
        } catch {
            # Silently fail if we can't read the response
        }
    }
    
    Write-Host ""
    Write-Host "Verificar logs de Auth Service para mas detalles" -ForegroundColor Cyan
    exit 1
}

Write-Host ""

# Test 3: Login con usuario registrado
if ($global:testEmail) {
    Write-Host "3. Probando login con usuario registrado..." -ForegroundColor Yellow
    
    $loginData = @{
        email = $global:testEmail
        password = "Password123"
        rememberMe = $true
    }
    
    $loginJson = $loginData | ConvertTo-Json
    
    try {
        $loginResponse = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/v1/auth/login" `
            -Method Post `
            -ContentType "application/json; charset=utf-8" `
            -Body $loginJson `
            -TimeoutSec 10
        
        Write-Host "   SUCCESS!" -ForegroundColor Green
        Write-Host "   Access Token: $($loginResponse.accessToken.Substring(0, 30))..." -ForegroundColor Gray
        Write-Host "   Refresh Token: $($loginResponse.refreshToken.Substring(0, 30))..." -ForegroundColor Gray
        
    } catch {
        Write-Host "   ERROR al hacer login" -ForegroundColor Red
        Write-Host "   Message: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""

# Test 4: Validar token
if ($global:testToken) {
    Write-Host "4. Validando token..." -ForegroundColor Yellow
    
    try {
        $validateResponse = Invoke-RestMethod `
            -Uri "http://localhost:8081/api/v1/auth/validate" `
            -Method Get `
            -Headers @{ "Authorization" = "Bearer $global:testToken" } `
            -TimeoutSec 10
        
        Write-Host "   SUCCESS!" -ForegroundColor Green
        Write-Host "   Valid: $($validateResponse.valid)" -ForegroundColor Gray
        Write-Host "   User ID: $($validateResponse.user.id)" -ForegroundColor Gray
        
    } catch {
        Write-Host "   ERROR al validar token" -ForegroundColor Red
        Write-Host "   Message: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Tests Completados" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
