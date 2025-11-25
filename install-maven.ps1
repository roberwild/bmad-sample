# Script para instalar Apache Maven en Windows
# Fecha: 2025-11-21
# Proyecto: DentalBooking

Write-Host "Instalando Apache Maven..." -ForegroundColor Cyan

# Configuracion
$mavenVersion = "3.9.6"
$downloadUrl = "https://dlcdn.apache.org/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$installPath = "C:\Program Files\Apache\Maven"
$zipPath = "$env:TEMP\apache-maven-$mavenVersion-bin.zip"

# 1. Verificar Java
Write-Host ""
Write-Host "Verificando Java..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Host "  Java encontrado: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "  ERROR: Java no encontrado. Por favor instala Java primero." -ForegroundColor Red
    exit 1
}

# 2. Crear directorio de instalacion
Write-Host ""
Write-Host "Creando directorio de instalacion..." -ForegroundColor Yellow
if (-not (Test-Path $installPath)) {
    New-Item -ItemType Directory -Path $installPath -Force | Out-Null
    Write-Host "  Directorio creado: $installPath" -ForegroundColor Green
}

# 3. Descargar Maven
Write-Host ""
Write-Host "Descargando Maven $mavenVersion..." -ForegroundColor Yellow
Write-Host "  URL: $downloadUrl" -ForegroundColor Gray
try {
    $ProgressPreference = 'SilentlyContinue'
    Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath -UseBasicParsing
    Write-Host "  Descarga completa: $zipPath" -ForegroundColor Green
} catch {
    Write-Host "  ERROR al descargar Maven: $_" -ForegroundColor Red
    exit 1
}

# 4. Extraer Maven
Write-Host ""
Write-Host "Extrayendo Maven..." -ForegroundColor Yellow
try {
    Expand-Archive -Path $zipPath -DestinationPath $installPath -Force
    $mavenHome = Join-Path $installPath "apache-maven-$mavenVersion"
    Write-Host "  Maven extraido en: $mavenHome" -ForegroundColor Green
} catch {
    Write-Host "  ERROR al extraer Maven: $_" -ForegroundColor Red
    exit 1
}

# 5. Configurar variables de entorno
Write-Host ""
Write-Host "Configurando variables de entorno..." -ForegroundColor Yellow
try {
    # MAVEN_HOME
    [System.Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, [System.EnvironmentVariableTarget]::Machine)
    Write-Host "  MAVEN_HOME = $mavenHome" -ForegroundColor Green
    
    # Agregar al PATH
    $currentPath = [System.Environment]::GetEnvironmentVariable("Path", [System.EnvironmentVariableTarget]::Machine)
    $mavenBin = Join-Path $mavenHome "bin"
    
    if ($currentPath -notlike "*$mavenBin*") {
        $newPath = "$currentPath;$mavenBin"
        [System.Environment]::SetEnvironmentVariable("Path", $newPath, [System.EnvironmentVariableTarget]::Machine)
        Write-Host "  Agregado al PATH: $mavenBin" -ForegroundColor Green
    } else {
        Write-Host "  Maven ya esta en el PATH" -ForegroundColor Yellow
    }
    
    # Actualizar PATH de la sesion actual
    $env:MAVEN_HOME = $mavenHome
    $env:Path = "$env:Path;$mavenBin"
    
} catch {
    Write-Host "  ERROR al configurar variables de entorno: $_" -ForegroundColor Red
    Write-Host "  Ejecuta este script como Administrador" -ForegroundColor Yellow
    exit 1
}

# 6. Limpiar archivos temporales
Write-Host ""
Write-Host "Limpiando archivos temporales..." -ForegroundColor Yellow
Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
Write-Host "  Limpieza completa" -ForegroundColor Green

# 7. Verificar instalacion
Write-Host ""
Write-Host "Verificando instalacion..." -ForegroundColor Yellow
try {
    # Refrescar PATH
    $env:Path = [System.Environment]::GetEnvironmentVariable("Path", [System.EnvironmentVariableTarget]::Machine)
    $mavenVersionOutput = & "$mavenBin\mvn.cmd" -version 2>&1 | Out-String
    Write-Host $mavenVersionOutput -ForegroundColor Green
    
    Write-Host ""
    Write-Host "Maven instalado exitosamente!" -ForegroundColor Green
    Write-Host ""
    Write-Host "IMPORTANTE:" -ForegroundColor Cyan
    Write-Host "   1. Cierra y reabre PowerShell/Terminal" -ForegroundColor Yellow
    Write-Host "   2. Ejecuta: mvn -version" -ForegroundColor Yellow
    Write-Host "   3. Si no funciona, reinicia tu PC" -ForegroundColor Yellow
    
} catch {
    Write-Host "  Maven instalado pero no disponible en esta sesion" -ForegroundColor Yellow
    Write-Host "  Cierra y reabre PowerShell para usar Maven" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Instalacion completa!" -ForegroundColor Green
