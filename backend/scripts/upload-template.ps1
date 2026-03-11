# Script para subir templates a EHRBase
# Uso: .\upload-template.ps1 -TemplatePath "ruta\al\template.opt"

param(
    [Parameter(Mandatory=$false)]
    [string]$TemplatePath = "src\main\resources\templates\vital_signs_simple.opt"
)

# Configuración
$ehrbaseUrl = "http://localhost:8080/ehrbase/rest/openehr/v1/definition/template/adl1.4"
$username = "admin"
$password = "admin"

# Codificar credenciales en Base64
$credentials = "$username:$password"
$encodedCredentials = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($credentials))

# Headers
$headers = @{
    "Content-Type" = "application/xml"
    "Authorization" = "Basic $encodedCredentials"
    "Accept" = "application/json"
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  SUBIR TEMPLATE A EHRBASE" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Verificar que el archivo existe
if (-not (Test-Path $TemplatePath)) {
    Write-Host "❌ Error: Template no encontrado en: $TemplatePath" -ForegroundColor Red
    exit 1
}

Write-Host "📄 Template: $TemplatePath" -ForegroundColor Yellow
Write-Host "🌐 EHRBase URL: $ehrbaseUrl" -ForegroundColor Yellow
Write-Host ""

# Leer contenido del template
try {
    $templateContent = Get-Content -Path $TemplatePath -Raw -Encoding UTF8
    Write-Host "✅ Template cargado correctamente" -ForegroundColor Green
} catch {
    Write-Host "❌ Error al leer template: $_" -ForegroundColor Red
    exit 1
}

# Verificar EHRBase está corriendo
Write-Host ""
Write-Host "🔍 Verificando conexión con EHRBase..." -ForegroundColor Yellow
try {
    $testUrl = "http://localhost:8080/ehrbase"
    $testResponse = Invoke-WebRequest -Uri $testUrl -Method Get -TimeoutSec 5 -ErrorAction Stop
    Write-Host "✅ EHRBase está corriendo" -ForegroundColor Green
} catch {
    Write-Host "❌ Error: EHRBase no está corriendo en puerto 8080" -ForegroundColor Red
    Write-Host "   Ejecuta: docker-compose up -d" -ForegroundColor Yellow
    exit 1
}

# Subir template
Write-Host ""
Write-Host "📤 Subiendo template a EHRBase..." -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri $ehrbaseUrl -Method POST -Headers $headers -Body $templateContent -ErrorAction Stop
    
    Write-Host ""
    Write-Host "================================================" -ForegroundColor Green
    Write-Host "  ✅ TEMPLATE SUBIDO EXITOSAMENTE" -ForegroundColor Green
    Write-Host "================================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Template ID: $($response.template_id)" -ForegroundColor Cyan
    Write-Host ""
    
} catch {
    Write-Host ""
    Write-Host "================================================" -ForegroundColor Red
    Write-Host "  ❌ ERROR AL SUBIR TEMPLATE" -ForegroundColor Red
    Write-Host "================================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Mensaje: $($_.Exception.Message)" -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host ""
        Write-Host "Respuesta del servidor:" -ForegroundColor Yellow
        Write-Host $responseBody -ForegroundColor Red
    }
    
    Write-Host ""
    Write-Host "💡 Posibles soluciones:" -ForegroundColor Yellow
    Write-Host "   1. Verifica que EHRBase esté corriendo: docker ps" -ForegroundColor White
    Write-Host "   2. Verifica las credenciales (admin:admin)" -ForegroundColor White
    Write-Host "   3. Verifica que el template XML sea válido" -ForegroundColor White
    Write-Host ""
    exit 1
}

# Listar todos los templates
Write-Host "📋 Templates disponibles en EHRBase:" -ForegroundColor Cyan
Write-Host ""
try {
    $listUrl = "http://localhost:8080/ehrbase/rest/openehr/v1/definition/template/adl1.4"
    $templates = Invoke-RestMethod -Uri $listUrl -Method GET -Headers @{"Authorization"="Basic $encodedCredentials"}
    
    if ($templates -is [Array] -and $templates.Count -gt 0) {
        $templates | ForEach-Object { 
            Write-Host "   • $_" -ForegroundColor White
        }
    } elseif ($templates) {
        Write-Host "   • $templates" -ForegroundColor White
    } else {
        Write-Host "   (ninguno)" -ForegroundColor Gray
    }
} catch {
    Write-Host "   ⚠️  No se pudo listar templates" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  🎉 PROCESO COMPLETADO" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
