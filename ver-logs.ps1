# Script para mostrar información de logs de servicios DentalBooking
# Uso: .\ver-logs.ps1

Write-Host "`n==================================================" -ForegroundColor Cyan
Write-Host "   🔍 GUÍA DE LOGS - DENTALBOOKING SERVICES" -ForegroundColor Cyan
Write-Host "==================================================`n" -ForegroundColor Cyan

Write-Host "📋 SERVICIOS CORRIENDO:`n" -ForegroundColor Green

$services = @{
    8081 = "Auth Service"
    8080 = "Gateway Service" 
    8084 = "Calendar Service"
    8083 = "Appointment Service"
}

foreach ($port in $services.Keys | Sort-Object) {
    $listening = netstat -ano | Select-String ":$port.*LISTENING"
    if ($listening) {
        $pid = ($listening -split '\s+')[-1]
        Write-Host "  ✅ $($services[$port])" -ForegroundColor Green
        Write-Host "     Puerto: $port | PID: $pid" -ForegroundColor Gray
    } else {
        Write-Host "  ❌ $($services[$port]) - NO DISPONIBLE" -ForegroundColor Red
    }
}

Write-Host "`n--------------------------------------------------" -ForegroundColor Yellow
Write-Host "💡 CÓMO VER LOS LOGS:" -ForegroundColor Yellow
Write-Host "--------------------------------------------------`n" -ForegroundColor Yellow

Write-Host "Opción 1: Ventanas de PowerShell (RECOMENDADO)" -ForegroundColor Cyan
Write-Host "  1. Abre la barra de tareas de Windows" -ForegroundColor White
Write-Host "  2. Busca iconos de PowerShell" -ForegroundColor White
Write-Host "  3. Haz clic derecho > Restaurar ventana" -ForegroundColor White
Write-Host "  4. Verás los logs en tiempo real`n" -ForegroundColor White

Write-Host "Opción 2: Logs con 'tail -f' (desde Git Bash)" -ForegroundColor Cyan
Write-Host "  Si tienes Git Bash instalado:" -ForegroundColor White
Write-Host "  cd backend/auth-service && mvn spring-boot:run > logs.txt 2>&1 &" -ForegroundColor Gray
Write-Host "  tail -f logs.txt`n" -ForegroundColor Gray

Write-Host "Opción 3: Habilitar logs a archivo" -ForegroundColor Cyan
Write-Host "  Agrega esto a application.yml:" -ForegroundColor White
Write-Host "  logging:" -ForegroundColor Gray
Write-Host "    file:" -ForegroundColor Gray
Write-Host "      name: logs/app.log`n" -ForegroundColor Gray

Write-Host "Opción 4: Ver logs del Frontend (React)" -ForegroundColor Cyan
Write-Host "  - Abre Chrome DevTools (F12)" -ForegroundColor White
Write-Host "  - Ve a la pestaña 'Console'" -ForegroundColor White
Write-Host "  - Filtra por 'API' para ver llamadas HTTP`n" -ForegroundColor White

Write-Host "==================================================`n" -ForegroundColor Cyan

Write-Host "¿Quieres que abra las ventanas minimizadas? (s/n): " -ForegroundColor Yellow -NoNewline
$respuesta = Read-Host

if ($respuesta -eq 's' -or $respuesta -eq 'S') {
    Write-Host "`n🔄 Intentando restaurar ventanas de PowerShell...`n" -ForegroundColor Green
    
    # Restaurar ventanas de PowerShell
    $shells = Get-Process powershell | Where-Object { $_.MainWindowHandle -ne 0 }
    
    if ($shells) {
        foreach ($shell in $shells) {
            Add-Type @"
                using System;
                using System.Runtime.InteropServices;
                public class Win32 {
                    [DllImport("user32.dll")]
                    public static extern bool ShowWindow(IntPtr hWnd, int nCmdShow);
                    public const int SW_RESTORE = 9;
                }
"@
            [Win32]::ShowWindow($shell.MainWindowHandle, 9)
            Write-Host "  ✅ Ventana restaurada: PID $($shell.Id)" -ForegroundColor Green
        }
    } else {
        Write-Host "  ⚠️  No se encontraron ventanas minimizadas" -ForegroundColor Yellow
    }
}

Write-Host "`n✅ Listo! Presiona cualquier tecla para salir..." -ForegroundColor Green
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")


