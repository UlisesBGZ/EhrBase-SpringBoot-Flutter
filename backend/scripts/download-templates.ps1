# Script para descargar templates de ejemplo desde EHRBase GitHub
# Estos son templates reales y validados

$templatesDir = "src\main\resources\templates"
$githubBaseUrl = "https://raw.githubusercontent.com/ehrbase/ehrbase/develop/tests/robot/_resources/knowledge"

# Lista de templates útiles
$templates = @(
    "Corona_Anamnese.opt",
    "Virologischer_Befund.opt", 
    "Kennzeichnung_Erregernachweis_SARS-CoV-2.opt"
)

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  DESCARGAR TEMPLATES DE EJEMPLO" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Crear directorio si no existe
if (-not (Test-Path $templatesDir)) {
    New-Item -ItemType Directory -Path $templatesDir -Force | Out-Null
    Write-Host "✅ Directorio creado: $templatesDir" -ForegroundColor Green
}

Write-Host "📥 Descargando templates desde GitHub..." -ForegroundColor Yellow
Write-Host ""

$successCount = 0
$failCount = 0

foreach ($template in $templates) {
    $url = "$githubBaseUrl/$template"
    $destination = Join-Path $templatesDir $template
    
    Write-Host "   Descargando: $template" -ForegroundColor White
    
    try {
        Invoke-WebRequest -Uri $url -OutFile $destination -ErrorAction Stop
        Write-Host "   ✅ Descargado: $template" -ForegroundColor Green
        $successCount++
    } catch {
        Write-Host "   ❌ Error: $template - $($_.Exception.Message)" -ForegroundColor Red
        $failCount++
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  RESUMEN" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "✅ Exitosos: $successCount" -ForegroundColor Green
Write-Host "❌ Fallidos: $failCount" -ForegroundColor Red
Write-Host ""

if ($successCount -gt 0) {
    Write-Host "📁 Templates guardados en: $templatesDir" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "💡 Próximo paso:" -ForegroundColor Yellow
    Write-Host "   Sube los templates con: .\upload-template.ps1 -TemplatePath '$templatesDir\NombreTemplate.opt'" -ForegroundColor White
}

Write-Host ""
