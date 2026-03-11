# Script para listar templates disponibles en EHRBase

$ehrbaseUrl = "http://localhost:8080/ehrbase/rest/openehr/v1/definition/template/adl1.4"
$username = "admin"
$password = "admin"

# Codificar credenciales en Base64
$credentials = "$username:$password"
$encodedCredentials = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($credentials))

$headers = @{
    "Authorization" = "Basic $encodedCredentials"
    "Accept" = "application/json"
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  TEMPLATES EN EHRBASE" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Verificar EHRBase está corriendo
try {
    $testUrl = "http://localhost:8080/ehrbase"
    Invoke-WebRequest -Uri $testUrl -Method Get -TimeoutSec 5 -ErrorAction Stop | Out-Null
    Write-Host "✅ EHRBase está corriendo" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "❌ Error: EHRBase no está corriendo en puerto 8080" -ForegroundColor Red
    Write-Host "   Ejecuta: docker-compose up -d" -ForegroundColor Yellow
    Write-Host ""
    exit 1
}

# Listar templates
try {
    $templates = Invoke-RestMethod -Uri $ehrbaseUrl -Method GET -Headers $headers
    
    if ($templates -is [Array] -and $templates.Count -gt 0) {
        Write-Host "📋 Templates disponibles ($($templates.Count)):" -ForegroundColor Cyan
        Write-Host ""
        
        $counter = 1
        $templates | ForEach-Object {
            Write-Host "   $counter. $_" -ForegroundColor White
            $counter++
        }
    } elseif ($templates) {
        Write-Host "📋 Templates disponibles (1):" -ForegroundColor Cyan
        Write-Host ""
        Write-Host "   1. $templates" -ForegroundColor White
    } else {
        Write-Host "📋 No hay templates disponibles" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "💡 Sube un template con:" -ForegroundColor Yellow
        Write-Host "   .\upload-template.ps1" -ForegroundColor White
    }
    
    Write-Host ""
    
} catch {
    Write-Host "❌ Error al listar templates" -ForegroundColor Red
    Write-Host ""
    Write-Host "Mensaje: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    exit 1
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
