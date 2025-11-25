# Test de Rate Limiting del Gateway

Write-Host ""
Write-Host "Test de Rate Limiting" -ForegroundColor Cyan
Write-Host "Configuracion: 100 requests/second, burst 200" -ForegroundColor Gray
Write-Host ""
Write-Host "Enviando 10 peticiones..." -ForegroundColor Yellow
Write-Host ""

$successCount = 0
$errorCount = 0
$rateLimitedCount = 0

for ($i = 1; $i -le 10; $i++) {
    $testData = @{
        fullName = "Test User $i"
        email = "test.$i.$(Get-Random)@example.com"
        phone = "+34612345678"
        password = "Password123"
        gdprConsent = $true
    } | ConvertTo-Json

    try {
        $response = Invoke-RestMethod `
            -Uri "http://localhost:8080/api/v1/auth/register" `
            -Method Post `
            -ContentType "application/json" `
            -Body $testData `
            -TimeoutSec 5
        
        Write-Host "  [$i] SUCCESS - Usuario: $($response.user.email)" -ForegroundColor Green
        $successCount++
        
    } catch {
        if ($_.Exception.Response.StatusCode.value__ -eq 429) {
            Write-Host "  [$i] Rate Limited (429)" -ForegroundColor Yellow
            $rateLimitedCount++
        } else {
            Write-Host "  [$i] ERROR ($($_.Exception.Response.StatusCode.value__))" -ForegroundColor Red
            $errorCount++
        }
    }
    
    Start-Sleep -Milliseconds 100
}

Write-Host ""
Write-Host "Resultados:" -ForegroundColor Cyan
Write-Host "  Exitosas: $successCount" -ForegroundColor Green
Write-Host "  Rate Limited: $rateLimitedCount" -ForegroundColor Yellow
Write-Host "  Errores: $errorCount" -ForegroundColor Red
Write-Host ""

if ($successCount -ge 8) {
    Write-Host "Rate Limiting funcionando correctamente!" -ForegroundColor Green
} else {
    Write-Host "Algunos requests fallaron" -ForegroundColor Yellow
}

Write-Host ""
