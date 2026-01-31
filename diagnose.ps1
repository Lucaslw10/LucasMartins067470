#!/usr/bin/env pwsh

<#
.SYNOPSIS
Script de diagnóstico para API não respondendo
.DESCRIPTION
Verifica por que localhost:8080 não está respondendo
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

Print-Header "🔍 DIAGNÓSTICO - API NÃO ESTÁ RESPONDENDO"

# 1. Verificar Docker
Print-Header "1️⃣  VERIFICANDO DOCKER"

Write-Host "Verificando status do Docker..." -ForegroundColor Yellow
try {
    $docker = docker ps 2>&1
    if ($LASTEXITCODE -ne 0) {
        Print-Error "Docker não está rodando!"
        Write-Host "SOLUÇÃO: Inicie o Docker Desktop" -ForegroundColor Cyan
        exit 1
    }
    Print-Success "Docker está rodando"
} catch {
    Print-Error "Docker não encontrado"
    exit 1
}

# 2. Verificar containers
Print-Header "2️⃣  VERIFICANDO CONTAINERS"

$containers = docker ps --format "table {{.Names}}\t{{.Status}}" 2>&1

if ($containers.Count -eq 0) {
    Print-Error "Nenhum container está rodando!"
    Write-Host ""
    Write-Host "SOLUÇÃO:" -ForegroundColor Cyan
    Write-Host "1. Entre na pasta do projeto:" -ForegroundColor White
    Write-Host "   cd C:\Users\aless\Downloads\LucasMartins067470-master" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "2. Inicie Docker Compose:" -ForegroundColor White
    Write-Host "   docker-compose up -d" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "3. Aguarde ~30 segundos" -ForegroundColor White
    Write-Host ""
    Write-Host "4. Tente novamente: http://localhost:8080" -ForegroundColor Yellow
    exit 1
}

Write-Host "Containers em execução:" -ForegroundColor Cyan
$containers | ForEach-Object {
    Write-Host "  $_" -ForegroundColor Green
}

# 3. Verificar API especificamente
Print-Header "3️⃣  VERIFICANDO CONTAINER DA API"

$apiContainer = docker ps --filter "name=music-api$" --format "{{.Names}}"

if ([string]::IsNullOrEmpty($apiContainer)) {
    Print-Error "Container 'music-api' não encontrado!"
    Write-Host ""
    Write-Host "SOLUÇÃO:" -ForegroundColor Cyan
    Write-Host "1. Verifique docker-compose.yml" -ForegroundColor White
    Write-Host "2. Se o nome for diferente, pare:" -ForegroundColor White
    Write-Host "   docker-compose down" -ForegroundColor Yellow
    Write-Host "3. Depois inicie:" -ForegroundColor White
    Write-Host "   docker-compose up -d" -ForegroundColor Yellow
    exit 1
}

Print-Success "Container 'music-api' encontrado"

# 4. Verificar logs
Print-Header "4️⃣  VERIFICANDO LOGS DA API"

Write-Host "Últimas 20 linhas de log:" -ForegroundColor Yellow
Write-Host "================================" -ForegroundColor Gray
$logs = docker logs --tail 20 music-api 2>&1
Write-Host $logs
Write-Host "================================" -ForegroundColor Gray

# Procurar por erros
if ($logs -match "ERROR" -or $logs -match "Exception") {
    Print-Error "Erros encontrados nos logs!"
} else {
    Print-Success "Nenhum erro óbvio nos logs"
}

# 5. Verificar porta 8080
Print-Header "5️⃣  VERIFICANDO PORTA 8080"

$portInUse = netstat -ano | Select-String ":8080"
if ($portInUse) {
    Print-Success "Porta 8080 está em uso"
} else {
    Print-Error "Porta 8080 NÃO está em uso"
    Write-Host ""
    Write-Host "Possíveis motivos:" -ForegroundColor Yellow
    Write-Host "1. API ainda está iniciando (aguarde 30 segundos)" -ForegroundColor White
    Write-Host "2. API crashou (verifique logs acima)" -ForegroundColor White
    Write-Host "3. Banco de dados indisponível" -ForegroundColor White
}

# 6. Tentar conexão
Print-Header "6️⃣  TENTANDO CONECTAR À API"

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" `
        -TimeoutSec 5 `
        -ErrorAction Stop
    
    Print-Success "API respondendo!"
    $health = $response.Content | ConvertFrom-Json
    Write-Host "Status: $($health.status)" -ForegroundColor Green
    
} catch {
    Print-Error "API NÃO está respondendo em http://localhost:8080"
    Write-Host "Erro: $($_.Exception.Message)" -ForegroundColor Yellow
}

# 7. Verificar PostgreSQL
Print-Header "7️⃣  VERIFICANDO POSTGRESQL"

try {
    $pgLogs = docker logs --tail 10 music-api-postgres 2>&1
    if ($pgLogs -match "ready to accept connections") {
        Print-Success "PostgreSQL está pronto"
    } else {
        Print-Error "PostgreSQL pode não estar pronto"
        Write-Host "Logs:" -ForegroundColor Yellow
        Write-Host $pgLogs
    }
} catch {
    Print-Error "Não conseguiu verificar PostgreSQL"
}

# 8. Recomendações
Print-Header "🛠️  PRÓXIMOS PASSOS"

Write-Host ""
Write-Host "Opção 1: AGUARDAR (API pode estar iniciando)" -ForegroundColor Cyan
Write-Host "  1. Aguarde 1-2 minutos" -ForegroundColor White
Write-Host "  2. Tente novamente: http://localhost:8080" -ForegroundColor Yellow
Write-Host ""

Write-Host "Opção 2: REINICIAR CONTAINERS" -ForegroundColor Cyan
Write-Host "  1. Execute no PowerShell:" -ForegroundColor White
Write-Host "     docker-compose down" -ForegroundColor Yellow
Write-Host "     docker-compose up -d" -ForegroundColor Yellow
Write-Host "  2. Aguarde 30 segundos" -ForegroundColor White
Write-Host "  3. Acesse: http://localhost:8080" -ForegroundColor Yellow
Write-Host ""

Write-Host "Opção 3: VERIFICAR ERROS" -ForegroundColor Cyan
Write-Host "  1. Veja logs em tempo real:" -ForegroundColor White
Write-Host "     docker-compose logs -f api" -ForegroundColor Yellow
Write-Host "  2. Procure por mensagens de erro" -ForegroundColor White
Write-Host ""

Write-Host "Opção 4: LIMPAR E RECONSTRUIR" -ForegroundColor Cyan
Write-Host "  1. Execute:" -ForegroundColor White
Write-Host "     docker-compose down -v" -ForegroundColor Yellow
Write-Host "     docker-compose up -d --build" -ForegroundColor Yellow
Write-Host "  2. Aguarde 1 minuto" -ForegroundColor White
Write-Host "  3. Acesse: http://localhost:8080" -ForegroundColor Yellow
Write-Host ""

Write-Host "Se problema persistir, execute:" -ForegroundColor Cyan
Write-Host "  docker-compose logs api" -ForegroundColor Yellow
Write-Host ""
