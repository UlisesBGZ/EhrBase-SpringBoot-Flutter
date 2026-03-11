# Iniciar Docker
cd C:\Users\Ulises\Desktop\EhrBaseProyect\backend
docker-compose up -d

Write-Host "⏳ Esperando EHRBase (15s)..." -ForegroundColor Cyan
Start-Sleep -Seconds 15

# Verificar estado
docker ps --format "{{.Names}}: {{.Status}}" | Select-String "ehrbase"

Write-Host "✅ Docker listo!" -ForegroundColor Green
Write-Host "📝 Ahora ejecuta en terminales separadas:" -ForegroundColor Yellow
Write-Host "   Terminal 2: cd backend && .\mvnw.cmd spring-boot:run" -ForegroundColor White
Write-Host "   Terminal 3: cd frontend && flutter run -d chrome" -ForegroundColor White # Script para subir template vital_signs.opt a EHRBase
# Ejecutar cuando ehrbase-server esté "healthy"

$templatePath = "..\src\main\resources\templates\vital_signs.opt"
$ehrbaseUrl = "http://localhost:8080/ehrbase/rest/openehr/v1/definition/template/adl1.4"
$credentials = "admin:admin"
$encodedCredentials = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($credentials))

Write-Host "📤 Subiendo template a EHRBase..." -ForegroundColor Cyan

$headers = @{
    "Content-Type" = "application/xml"
    "Authorization" = "Basic $encodedCredentials"
    "Accept" = "application/xml"
}

try {
    $templateContent = Get-Content -Path $templatePath -Raw -Encoding UTF8
    
    Write-Host "   Template leído: $((Get-Item $templatePath).Length) bytes" -ForegroundColor Gray
    Write-Host "   Enviando a: $ehrbaseUrl" -ForegroundColor Gray
    
    $response = Invoke-RestMethod -Uri $ehrbaseUrl -Method POST -Headers $headers -Body $templateContent -ErrorAction Stop
    
    Write-Host "✅ Template subido exitosamente!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Respuesta:" -ForegroundColor Yellow
    $response | Format-List
    
} catch {
    Write-Host "❌ Error al subir template:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    
    if ($_.Exception.Response) {
        $reader = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "Respuesta del servidor:" -ForegroundColor Yellow
        Write-Host $responseBody
    }
}

Write-Host ""
Write-Host "📋 Verificando templates disponibles..." -ForegroundColor Cyan

try {
    $listUrl = "http://localhost:8080/ehrbase/rest/openehr/v1/definition/template/adl1.4"
    $templates = Invoke-RestMethod -Uri $listUrl -Method GET -Headers @{"Authorization"="Basic $encodedCredentials"}
    
    Write-Host "Templates registrados en EHRBase:" -ForegroundColor Green
    $templates | Format-Table
    
} catch {
    Write-Host "No se pudieron listar los templates" -ForegroundColor Yellow
}
