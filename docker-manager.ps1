# ========================================
# Docker Management Script - EHRBase Hospital System
# ========================================

param(
    [Parameter(Mandatory=$false)]
    [ValidateSet("start", "stop", "restart", "status", "logs", "clean")]
    [string]$Action = "status"
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " EHRBase Hospital System - Docker Manager" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

function Start-Services {
    Write-Host "🚀 Starting all services..." -ForegroundColor Green
    docker-compose up -d
    Write-Host ""
    Write-Host "✅ Services started. Waiting for health checks..." -ForegroundColor Green
    Start-Sleep -Seconds 5
    Show-Status
}

function Stop-Services {
    Write-Host "🛑 Stopping all services..." -ForegroundColor Yellow
    docker-compose down
    Write-Host "✅ Services stopped" -ForegroundColor Green
}

function Restart-Services {
    Write-Host "🔄 Restarting all services..." -ForegroundColor Yellow
    docker-compose restart
    Write-Host ""
    Write-Host "✅ Services restarted" -ForegroundColor Green
    Show-Status
}

function Show-Status {
    Write-Host "📊 Service Status:" -ForegroundColor Cyan
    Write-Host ""
    docker-compose ps
    Write-Host ""
    
    Write-Host "🔍 Testing connections..." -ForegroundColor Cyan
    
    # Test Auth PostgreSQL
    Write-Host "  • Auth PostgreSQL (port 5433): " -NoNewline
    $authPg = Test-NetConnection -ComputerName localhost -Port 5433 -WarningAction SilentlyContinue
    if ($authPg.TcpTestSucceeded) {
        Write-Host "✅ Connected" -ForegroundColor Green
    } else {
        Write-Host "❌ Not reachable" -ForegroundColor Red
    }
    
    # Test EHRBase PostgreSQL
    Write-Host "  • EHRBase PostgreSQL (port 5432): " -NoNewline
    $ehrPg = Test-NetConnection -ComputerName localhost -Port 5432 -WarningAction SilentlyContinue
    if ($ehrPg.TcpTestSucceeded) {
        Write-Host "✅ Connected" -ForegroundColor Green
    } else {
        Write-Host "❌ Not reachable" -ForegroundColor Red
    }
    
    # Test EHRBase Server
    Write-Host "  • EHRBase Server (port 8080): " -NoNewline
    $ehrbase = Test-NetConnection -ComputerName localhost -Port 8080 -WarningAction SilentlyContinue
    if ($ehrbase.TcpTestSucceeded) {
        Write-Host "✅ Connected" -ForegroundColor Green
        Write-Host "    Base URL: http://localhost:8080/ehrbase" -ForegroundColor Gray
        Write-Host "    API Docs: http://localhost:8080/ehrbase/swagger-ui.html" -ForegroundColor Gray
    } else {
        Write-Host "❌ Not reachable" -ForegroundColor Red
    }
    
    Write-Host ""
}

function Show-Logs {
    Write-Host "📄 Recent logs (press Ctrl+C to exit):" -ForegroundColor Cyan
    Write-Host ""
    docker-compose logs -f --tail=50
}

function Clean-All {
    Write-Host "🧹 Cleaning all containers, images, and volumes..." -ForegroundColor Yellow
    Write-Host "⚠️  This will delete all data! Are you sure? (y/N): " -NoNewline -ForegroundColor Red
    $confirm = Read-Host
    
    if ($confirm -eq "y" -or $confirm -eq "Y") {
        docker-compose down -v --rmi all
        Write-Host "✅ Cleanup completed" -ForegroundColor Green
    } else {
        Write-Host "❌ Cleanup cancelled" -ForegroundColor Yellow
    }
}

# Execute action
switch ($Action) {
    "start"   { Start-Services }
    "stop"    { Stop-Services }
    "restart" { Restart-Services }
    "status"  { Show-Status }
    "logs"    { Show-Logs }
    "clean"   { Clean-All }
}

Write-Host ""
Write-Host "Usage: .\docker-manager.ps1 [-Action <start|stop|restart|status|logs|clean>]" -ForegroundColor Gray
Write-Host ""
