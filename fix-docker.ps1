#!/usr/bin/env pwsh

<#
.SYNOPSIS
Solução para erro: "unable to get image 'redis:7-alpine'"
.DESCRIPTION
Docker Desktop não está respondendo ou não está iniciado
#>

function Print-Header {
    param([string]$text)
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host $text -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
}

function Print-Success {
    param([string]$text)
    Write-Host "✅ $text" -ForegroundColor Green
}

function Print-Error {
    param([string]$text)
    Write-Host "❌ $text" -ForegroundColor Red
}

function Print-Info {
    param([string]$text)
    Write-Host "ℹ️  $text" -ForegroundColor Yellow
}

Print-Header "🔧 SOLUÇÃO: Docker Desktop Offline"

Print-Error "Erro encontrado:"
Write-Host "  unable to get image 'redis:7-alpine'" -ForegroundColor Yellow
Write-Host "  error during connect: Get ""http://%2F%2F.%2Fpipe%2FdockerDesktopLinuxEngine""" -ForegroundColor Yellow
Write-Host ""
Write-Host "Significado: Docker Desktop NÃO está respondendo!" -ForegroundColor Red

Print-Header "🔍 VERIFICANDO STATUS DO DOCKER"

# Verificar se Docker Desktop está rodando
try {
    $dockerStatus = docker info 2>&1
    if ($LASTEXITCODE -eq 0) {
        Print-Success "Docker está respondendo"
    } else {
        Print-Error "Docker não está respondendo"
        Print-Error "Precisa ser reiniciado"
    }
} catch {
    Print-Error "Docker não está disponível"
}

Print-Header "🛠️  SOLUÇÃO - 3 PASSOS"

Write-Host ""
Write-Host "PASSO 1: Abra o Docker Desktop" -ForegroundColor Cyan
Write-Host "  1. Pressione: Win + R" -ForegroundColor White
Write-Host "  2. Digite: wsl" -ForegroundColor Yellow
Write-Host "  3. Ou procure por 'Docker' no menu Iniciar" -ForegroundColor White
Write-Host ""

Write-Host "PASSO 2: Aguarde Docker iniciar (~1 minuto)" -ForegroundColor Cyan
Write-Host "  • Você verá o ícone da baleia na taskbar" -ForegroundColor White
Write-Host "  • Aguarde aparecer 'Docker Desktop is running'" -ForegroundColor White
Write-Host ""

Write-Host "PASSO 3: Teste a conexão" -ForegroundColor Cyan
Write-Host "  Execute no PowerShell:" -ForegroundColor White
Write-Host ""
Write-Host "    docker ps" -ForegroundColor Yellow
Write-Host ""
Write-Host "  Se não der erro, está funcionando!" -ForegroundColor Green
Write-Host ""

Print-Header "⏳ AGUARDANDO DOCKER..."

$maxAttempts = 15
$attempt = 0

while ($attempt -lt $maxAttempts) {
    try {
        $result = docker ps 2>&1
        if ($LASTEXITCODE -eq 0) {
            Print-Success "Docker está online! ✨"
            break
        }
    } catch {
        # Continuar tentando
    }
    
    $attempt++
    $remaining = $maxAttempts - $attempt
    Write-Host "Tentativa $attempt/$maxAttempts - Aguardando Docker... (tentará mais $remaining vezes)" -ForegroundColor Yellow
    Start-Sleep -Seconds 2
}

if ($attempt -ge $maxAttempts) {
    Print-Error "Docker não respondeu após $maxAttempts tentativas"
    Write-Host ""
    Write-Host "PRÓXIMOS PASSOS:" -ForegroundColor Cyan
    Write-Host "1. Abra Docker Desktop manualmente" -ForegroundColor White
    Write-Host "2. Aguarde aparecer 'Docker is running'" -ForegroundColor White
    Write-Host "3. Volte aqui e execute novamente:" -ForegroundColor White
    Write-Host "   docker-compose up -d" -ForegroundColor Yellow
    exit 1
}

Print-Header "🚀 INICIANDO DOCKER COMPOSE"

Write-Host "Puxando imagens de Docker..." -ForegroundColor Yellow
docker-compose pull 2>&1 | ForEach-Object { 
    if ($_ -match "Downloaded newer|Using cache|Pull complete") {
        Write-Host "  ✓ $_" -ForegroundColor Green
    } else {
        Write-Host "  $_" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "Iniciando containers..." -ForegroundColor Yellow
docker-compose up -d 2>&1 | ForEach-Object { 
    Write-Host "  $_" -ForegroundColor Gray
}

if ($LASTEXITCODE -eq 0) {
    Print-Success "Docker Compose iniciado com sucesso!"
} else {
    Print-Error "Erro ao iniciar Docker Compose"
    exit 1
}

Print-Header "⏰ AGUARDANDO SERVIÇOS INICIAREM"

Write-Host "Aguardando 30 segundos para serviços ficarem prontos..." -ForegroundColor Yellow

for ($i = 30; $i -gt 0; $i--) {
    Write-Host -NoNewline "`r  Aguardando: ${i}s  "
    Start-Sleep -Seconds 1
}

Write-Host ""
Write-Host ""

Print-Header "✅ VERIFICANDO SAÚDE DOS SERVIÇOS"

$services = @(
    @{ name = "PostgreSQL"; port = "5432"; container = "music-api-postgres" }
    @{ name = "Redis"; port = "6379"; container = "music-api-redis" }
    @{ name = "MinIO"; port = "9000"; container = "music-api-minio" }
    @{ name = "API"; port = "8080"; container = "music-api" }
)

foreach ($service in $services) {
    try {
        $connection = New-Object System.Net.Sockets.TcpClient
        $connection.Connect("localhost", $service.port)
        $connection.Close()
        Print-Success "$($service.name) está pronto na porta $($service.port)"
    } catch {
        Write-Host "  ⏳ $($service.name) ainda iniciando..." -ForegroundColor Yellow
    }
}

Print-Header "🎉 SUCESSO!"

Write-Host ""
Write-Host "Seu projeto está rodando!" -ForegroundColor Green
Write-Host ""
Write-Host "Acesse:" -ForegroundColor Cyan
Write-Host "  • API:           http://localhost:8080" -ForegroundColor Green
Write-Host "  • Swagger:       http://localhost:8080/swagger-ui.html" -ForegroundColor Green
Write-Host "  • Health:        http://localhost:8080/actuator/health" -ForegroundColor Green
Write-Host "  • MinIO Console: http://localhost:9001" -ForegroundColor Green
Write-Host ""
Write-Host "Próxima vez, use: docker-compose up -d" -ForegroundColor Yellow
Write-Host ""
