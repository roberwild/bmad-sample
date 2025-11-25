# Script para iniciar Auth Service
$env:PATH = "C:\Users\rgutierrez\Maven\apache-maven-3.9.6\bin;$env:PATH"

Write-Host "Iniciando Auth Service..." -ForegroundColor Cyan
Set-Location backend\auth-service
mvn spring-boot:run

