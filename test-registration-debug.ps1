# Script para debuggear el error 400 en registro
# Captura el cuerpo completo del error de validación

Write-Host "=== DEBUG: Test de Registro Auth Service ===" -ForegroundColor Cyan
Write-Host ""

# Test 1: Registro básico
Write-Host "Test 1: Registro con todos los campos válidos" -ForegroundColor Yellow

$testData = @{
    fullName = "Test User Debug"
    email = "debug.test.$(Get-Random)@example.com"
    phone = "+34612345678"
    password = "Password123"
    gdprConsent = $true
}

$jsonBody = $testData | ConvertTo-Json
Write-Host "JSON enviado:" -ForegroundColor Gray
Write-Host $jsonBody -ForegroundColor White
Write-Host ""

try {
    $response = Invoke-WebRequest `
        -Uri "http://localhost:8081/api/v1/auth/register" `
        -Method Post `
        -ContentType "application/json; charset=utf-8" `
        -Body $jsonBody `
        -UseBasicParsing

    Write-Host "SUCCESS!" -ForegroundColor Green
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor White
    Write-Host "Response:" -ForegroundColor White
    Write-Host $response.Content -ForegroundColor Gray
} catch {
    Write-Host "ERROR!" -ForegroundColor Red
    Write-Host "Status: $($_.Exception.Response.StatusCode.Value__)" -ForegroundColor Yellow
    Write-Host ""
    
    # Leer el cuerpo de la respuesta de error
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $errorBody = $reader.ReadToEnd()
    $reader.Close()
    
    Write-Host "Response Body (RAW):" -ForegroundColor Yellow
    Write-Host $errorBody -ForegroundColor White
    Write-Host ""
    
    try {
        $errorJson = $errorBody | ConvertFrom-Json
        Write-Host "Parsed Error:" -ForegroundColor Yellow
        Write-Host "  error: $($errorJson.error)" -ForegroundColor Red
        Write-Host "  message: $($errorJson.message)" -ForegroundColor Red
    } catch {
        Write-Host "No se pudo parsear el error como JSON" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "=== FIN DEBUG ===" -ForegroundColor Cyan

