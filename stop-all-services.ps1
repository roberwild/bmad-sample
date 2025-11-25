# Script para detener todos los servicios de DentalBooking
# Fecha: 2025-11-24

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Deteniendo DentalBooking Services" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Detener infraestructura Docker
Write-Host "1. Deteniendo contenedores Docker..." -ForegroundColor Yellow
docker-compose down

Write-Host "   ✓ Contenedores detenidos" -ForegroundColor Green
Write-Host ""

# 2. Instrucciones para servicios backend
Write-Host "NOTA: Para detener los servicios backend:" -ForegroundColor Yellow
Write-Host "  - Presiona Ctrl+C en cada terminal donde estén corriendo" -ForegroundColor White
Write-Host "  - O cierra las ventanas de terminal" -ForegroundColor White
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " ✓ Infraestructura detenida" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan

