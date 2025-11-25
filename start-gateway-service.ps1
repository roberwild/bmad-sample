# Script para iniciar Gateway Service
$env:PATH = "C:\Users\rgutierrez\Maven\apache-maven-3.9.6\bin;$env:PATH"

Write-Host "Iniciando Gateway Service..." -ForegroundColor Cyan
Set-Location backend\gateway-service
mvn spring-boot:run

