# Ejecutar desde la raiz del repositorio con PowerShell 5.1.
# No modifica bases de datos ni ejecuta git commit.
$ErrorActionPreference = "Stop"
$raiz = $PSScriptRoot
$mvn = "C:\Maven\apache-maven-3.10.1\bin\mvn.cmd"
$servicios = @("backend", "microservices/usuarios-service", "microservices/contenido-service", "microservices/fotografias-service", "microservices/puntajes-service", "microservices/notificaciones-service")
foreach ($servicio in $servicios) {
    Write-Host "`n=== PRUEBAS MAVEN: $servicio ===" -ForegroundColor Cyan
    Push-Location (Join-Path $raiz $servicio)
    try { & $mvn test; if ($LASTEXITCODE -ne 0) { throw "Fallo Maven en $servicio" } }
    finally { Pop-Location }
}
Write-Host "`n=== PRUEBAS UNITARIAS ANDROID ===" -ForegroundColor Cyan
Push-Location $raiz
try {
    & .\gradlew.bat testDebugUnitTest
    if ($LASTEXITCODE -ne 0) { throw "Fallaron las pruebas unitarias Android" }
    Write-Host "`nPara ejecutar las pruebas en el Motorola: .\gradlew.bat connectedDebugAndroidTest"
} finally { Pop-Location }
