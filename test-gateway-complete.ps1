# Script para probar Gateway completo con Rate Limiting

Write-Host ""
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  🧪 Test Completo: Gateway + Rate Limiting" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

# 1. Verificar Redis
Write-Host "1️⃣  Verificando Redis..." -ForegroundColor Yellow
try {
    $redisResponse = docker exec dental_redis redis-cli ping 2>&1
    if ($redisResponse -eq "PONG") {
        Write-Host "   ✅ Redis OK" -ForegroundColor Green
    } else {
        Write-Host "   ❌ Redis no responde" -ForegroundColor Red
    }
} catch {
    Write-Host "   ❌ Error verificando Redis" -ForegroundColor Red
}

Write-Host ""

# 2. Verificar Auth Service (directo)
Write-Host "2️⃣  Verificando Auth Service (puerto 8081)..." -ForegroundColor Yellow
$testDataDirect = @{
    fullName = "Test Direct Service"
    email = "direct.test.$(Get-Random)@example.com"
    phone = "+34612345678"
    password = "Password123"
    gdprConsent = $true
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod `
        -Uri "http://localhost:8081/api/v1/auth/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $testDataDirect `
        -TimeoutSec 5
    
    Write-Host "   ✅ Auth Service funcionando" -ForegroundColor Green
    Write-Host "   Usuario: $($response.user.email)" -ForegroundColor Gray
} catch {
    Write-Host "   ❌ Auth Service ERROR: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""

# 3. Verificar Gateway
Write-Host "3️⃣  Verificando Gateway (puerto 8080)..." -ForegroundColor Yellow
$testDataGateway = @{
    fullName = "Test Via Gateway"
    email = "gateway.test.$(Get-Random)@example.com"
    phone = "+34612345678"
    password = "Password123"
    gdprConsent = $true
} | ConvertTo-Json

try {
    $response = Invoke-RestMethod `
        -Uri "http://localhost:8080/api/v1/auth/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $testDataGateway `
        -TimeoutSec 5
    
    Write-Host ""
    Write-Host "   🎉 ¡¡GATEWAY FUNCIONANDO!!" -ForegroundColor Green
    Write-Host "   ═══════════════════════════" -ForegroundColor Green
    Write-Host "   Usuario: $($response.user.email)" -ForegroundColor White
    Write-Host "   Role: $($response.user.role)" -ForegroundColor White
    Write-Host "   Status: $($response.user.status)" -ForegroundColor White
    Write-Host "   Token generado: $($response.accessToken.Substring(0, 30))..." -ForegroundColor Gray
    Write-Host ""
    
} catch {
    Write-Host "   ❌ Gateway ERROR" -ForegroundColor Red
    Write-Host "   Mensaje: $($_.Exception.Message)" -ForegroundColor Yellow
    
    if ($_.Exception.Response) {
        Write-Host "   Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Yellow
        
        # Leer el cuerpo del error
        try {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $errorBody = $reader.ReadToEnd()
            $reader.Close()
            Write-Host "   Response: $errorBody" -ForegroundColor Yellow
        } catch {
            Write-Host "   (No se pudo leer el cuerpo de la respuesta)" -ForegroundColor Gray
        }
    }
}

Write-Host ""
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  Test completado" -ForegroundColor Cyan
Write-Host "═══════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

