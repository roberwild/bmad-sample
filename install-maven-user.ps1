# Script para instalar Apache Maven en directorio de usuario
# No requiere permisos de administrador
# Fecha: 2025-11-21

Write-Host "Instalando Apache Maven (sin permisos admin)..." -ForegroundColor Cyan

# Configuracion
$mavenVersion = "3.9.6"
$downloadUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$installPath = "$env:USERPROFILE\Maven"
$zipPath = "$env:TEMP\apache-maven-$mavenVersion-bin.zip"

# 1. Verificar Java
Write-Host ""
Write-Host "Verificando Java..." -ForegroundColor Yellow
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    Write-Host "  Java encontrado: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "  ERROR: Java no encontrado." -ForegroundColor Red
    exit 1
}

# 2. Crear directorio de instalacion
Write-Host ""
Write-Host "Creando directorio: $installPath" -ForegroundColor Yellow
if (-not (Test-Path $installPath)) {
    New-Item -ItemType Directory -Path $installPath -Force | Out-Null
}
Write-Host "  OK" -ForegroundColor Green

# 3. Descargar Maven
Write-Host ""
Write-Host "Descargando Maven $mavenVersion..." -ForegroundColor Yellow
Write-Host "  Desde: $downloadUrl" -ForegroundColor Gray
try {
    $ProgressPreference = 'SilentlyContinue'
    Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath -UseBasicParsing
    Write-Host "  Descarga completa" -ForegroundColor Green
} catch {
    Write-Host "  ERROR al descargar: $_" -ForegroundColor Red
    Write-Host "  Probando mirror alternativo..." -ForegroundColor Yellow
    
    # Intentar con otro mirror
    $altUrl = "https://dlcdn.apache.org/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
    try {
        Invoke-WebRequest -Uri $altUrl -OutFile $zipPath -UseBasicParsing
        Write-Host "  Descarga completa desde mirror alternativo" -ForegroundColor Green
    } catch {
        Write-Host "  ERROR: No se pudo descargar Maven" -ForegroundColor Red
        exit 1
    }
}

# 4. Extraer Maven
Write-Host ""
Write-Host "Extrayendo Maven..." -ForegroundColor Yellow
try {
    Expand-Archive -Path $zipPath -DestinationPath $installPath -Force
    $mavenHome = Join-Path $installPath "apache-maven-$mavenVersion"
    Write-Host "  Extraido en: $mavenHome" -ForegroundColor Green
} catch {
    Write-Host "  ERROR al extraer: $_" -ForegroundColor Red
    exit 1
}

# 5. Configurar variables de entorno de usuario
Write-Host ""
Write-Host "Configurando variables de entorno..." -ForegroundColor Yellow
try {
    # MAVEN_HOME
    [System.Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, [System.EnvironmentVariableTarget]::User)
    Write-Host "  MAVEN_HOME = $mavenHome" -ForegroundColor Green
    
    # Agregar al PATH del usuario
    $currentPath = [System.Environment]::GetEnvironmentVariable("Path", [System.EnvironmentVariableTarget]::User)
    $mavenBin = Join-Path $mavenHome "bin"
    
    if ($currentPath -notlike "*$mavenBin*") {
        if ($currentPath) {
            $newPath = "$currentPath;$mavenBin"
        } else {
            $newPath = $mavenBin
        }
        [System.Environment]::SetEnvironmentVariable("Path", $newPath, [System.EnvironmentVariableTarget]::User)
        Write-Host "  Agregado al PATH: $mavenBin" -ForegroundColor Green
    } else {
        Write-Host "  Maven ya esta en el PATH" -ForegroundColor Yellow
    }
    
    # Actualizar PATH de la sesion actual
    $env:MAVEN_HOME = $mavenHome
    $env:Path = "$env:Path;$mavenBin"
    
} catch {
    Write-Host "  ERROR al configurar variables: $_" -ForegroundColor Red
    exit 1
}

# 6. Limpiar archivos temporales
Write-Host ""
Write-Host "Limpiando archivos temporales..." -ForegroundColor Yellow
Remove-Item $zipPath -Force -ErrorAction SilentlyContinue
Write-Host "  OK" -ForegroundColor Green

# 7. Verificar instalacion
Write-Host ""
Write-Host "Verificando instalacion..." -ForegroundColor Yellow
try {
    $mavenCmd = Join-Path $mavenBin "mvn.cmd"
    $mavenVersionOutput = & $mavenCmd -version 2>&1 | Out-String
    Write-Host $mavenVersionOutput -ForegroundColor Green
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Green
    Write-Host " Maven instalado exitosamente!" -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "SIGUIENTE PASO:" -ForegroundColor Cyan
    Write-Host "  1. Cierra esta ventana de PowerShell" -ForegroundColor Yellow
    Write-Host "  2. Abre una NUEVA ventana de PowerShell" -ForegroundColor Yellow
    Write-Host "  3. Ejecuta: mvn -version" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Ubicacion: $mavenHome" -ForegroundColor Gray
    
} catch {
    Write-Host ""
    Write-Host "Maven instalado pero requiere reiniciar PowerShell" -ForegroundColor Yellow
    Write-Host "Cierra y reabre PowerShell, luego ejecuta: mvn -version" -ForegroundColor Yellow
}

Write-Host ""

