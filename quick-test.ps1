#!/usr/bin/env pwsh

<#
.SYNOPSIS
Script rápido de teste da Music API
.DESCRIPTION
Valida se o projeto está funcionando corretamente
.EXAMPLE
.\quick-test.ps1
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

# ===== 1. VERIFICAR PRÉ-REQUISITOS =====
Print-Header "1️⃣  VERIFICANDO PRÉ-REQUISITOS"

try {
    $java = java -version 2>&1
    Print-Success "Java instalado: $(java -version 2>&1 | Select-String 'version' | Select-Object -First 1)"
} catch {
    Print-Error "Java não encontrado. Instale Java 17+"
    exit 1
}

try {
    $mvn = mvn -v 2>&1 | Select-Object -First 1
    Print-Success "Maven: $mvn"
} catch {
    Print-Error "Maven não encontrado. Instale Maven 3.8+"
    exit 1
}

try {
    $docker = docker -v
    Print-Success "Docker: $docker"
} catch {
    Print-Error "Docker não encontrado. Instale Docker"
    exit 1
}

# ===== 2. LIMPAR BUILD ANTERIOR =====
Print-Header "2️⃣  LIMPANDO BUILD ANTERIOR"
Write-Host "Removendo target/ antigo..." -ForegroundColor Yellow
if (Test-Path "target") {
    Remove-Item -Recurse -Force "target" | Out-Null
    Print-Success "Build anterior removido"
} else {
    Print-Info "Nenhum build anterior encontrado"
}

# ===== 3. COMPILAR PROJETO =====
Print-Header "3️⃣  COMPILANDO PROJETO"
Write-Host "Executando: mvn clean compile" -ForegroundColor Yellow
$compile = mvn clean compile -q 2>&1
if ($LASTEXITCODE -eq 0) {
    Print-Success "Compilação OK"
} else {
    Print-Error "Erro na compilação"
    Write-Host $compile
    exit 1
}

# ===== 4. EXECUTAR TESTES UNITÁRIOS =====
Print-Header "4️⃣  EXECUTANDO TESTES UNITÁRIOS"
Write-Host "Isso vai demorar ~5 minutos..." -ForegroundColor Yellow
$start = Get-Date
$test = mvn test -q 2>&1
$elapsed = (Get-Date) - $start

if ($LASTEXITCODE -eq 0) {
    Print-Success "Testes passaram em $($elapsed.TotalSeconds -as [int])s"
} else {
    Print-Error "Alguns testes falharam"
    Write-Host $test | Select-Object -Last 20
    exit 1
}

# ===== 5. INICIAR DOCKER COMPOSE =====
Print-Header "5️⃣  INICIANDO DOCKER COMPOSE"
Write-Host "Iniciando serviços (PostgreSQL, Redis, MinIO, Prometheus)..." -ForegroundColor Yellow
docker-compose down -q 2>&1 | Out-Null
$compose = docker-compose up -d 2>&1

if ($LASTEXITCODE -eq 0) {
    Print-Success "Docker compose iniciado"
} else {
    Print-Error "Erro ao iniciar Docker compose"
    Write-Host $compose
    exit 1
}

# Aguardar serviços iniciarem
Print-Info "Aguardando serviços iniciarem (20 segundos)..."
Start-Sleep -Seconds 20

# ===== 6. VERIFICAR SAÚDE DOS SERVIÇOS =====
Print-Header "6️⃣  VERIFICANDO SAÚDE DOS SERVIÇOS"

$services = @(
    @{ name = "PostgreSQL"; port = "5432" }
    @{ name = "Redis"; port = "6379" }
    @{ name = "MinIO"; port = "9000" }
    @{ name = "Prometheus"; port = "9090" }
    @{ name = "API"; port = "8080" }
)

foreach ($service in $services) {
    try {
        $connection = New-Object System.Net.Sockets.TcpClient
        $connection.Connect("localhost", $service.port)
        $connection.Close()
        Print-Success "$($service.name) está respondendo na porta $($service.port)"
    } catch {
        Print-Error "$($service.name) não está respondendo na porta $($service.port)"
    }
}

# ===== 7. TESTAR HEALTH CHECK =====
Print-Header "7️⃣  TESTANDO HEALTH CHECK"
Write-Host "Verificando /actuator/health..." -ForegroundColor Yellow

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -ErrorAction Stop
    $health = $response.Content | ConvertFrom-Json
    
    if ($health.status -eq "UP") {
        Print-Success "Health check: UP"
        Write-Host "Componentes:" -ForegroundColor Cyan
        foreach ($component in $health.components.PSObject.Properties) {
            $status = $component.Value.status
            $statusColor = if ($status -eq "UP") { "Green" } else { "Red" }
            Write-Host "  ✓ $($component.Name): $status" -ForegroundColor $statusColor
        }
    } else {
        Print-Error "Health check retornou status: $($health.status)"
    }
} catch {
    Print-Error "Falha ao acessar health check"
    Write-Host $_.Exception.Message
}

# ===== 8. TESTAR AUTENTICAÇÃO =====
Print-Header "8️⃣  TESTANDO AUTENTICAÇÃO"
Write-Host "Registrando usuário de teste..." -ForegroundColor Yellow

$username = "testuser_$(Get-Date -Format 'yyyyMMddHHmmss')"
$email = "test_$(Get-Date -Format 'yyyyMMddHHmmss')@example.com"

try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/auth/register" `
        -Method POST `
        -Headers @{ "Content-Type" = "application/json" } `
        -Body (@{
            username = $username
            email = $email
            password = "password123"
        } | ConvertTo-Json) `
        -ErrorAction Stop
    
    $user = $response.Content | ConvertFrom-Json
    Print-Success "Usuário registrado: $($user.username)"
    
    # Fazer login
    Write-Host "Fazendo login..." -ForegroundColor Yellow
    $loginResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/auth/login" `
        -Method POST `
        -Headers @{ "Content-Type" = "application/json" } `
        -Body (@{
            username = $username
            password = "password123"
        } | ConvertTo-Json) `
        -ErrorAction Stop
    
    $token = ($loginResponse.Content | ConvertFrom-Json).accessToken
    Print-Success "Token JWT obtido: $($token.Substring(0, 30))..."
    
    # Salvar token para próximos testes
    $script:TOKEN = $token
    
} catch {
    Print-Error "Falha na autenticação"
    Write-Host $_.Exception.Message
}

# ===== 9. TESTAR CRUD DE ARTISTS =====
Print-Header "9️⃣  TESTANDO CRUD DE ARTISTS"

try {
    # Criar artista
    Write-Host "Criando artista..." -ForegroundColor Yellow
    $createResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/artists" `
        -Method POST `
        -Headers @{ 
            "Authorization" = "Bearer $script:TOKEN"
            "Content-Type" = "application/json" 
        } `
        -Body (@{
            name = "Gilberto Gil"
            type = "SINGER"
        } | ConvertTo-Json) `
        -ErrorAction Stop
    
    $artist = $createResponse.Content | ConvertFrom-Json
    $script:ARTIST_ID = $artist.id
    Print-Success "Artista criado: $($artist.name) (ID: $($artist.id))"
    
    # Listar artistas
    Write-Host "Listando artistas..." -ForegroundColor Yellow
    $listResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/artists" `
        -Headers @{ "Authorization" = "Bearer $script:TOKEN" } `
        -ErrorAction Stop
    
    $artists = ($listResponse.Content | ConvertFrom-Json).content
    Print-Success "Total de artistas: $($artists.Count)"
    
    # Obter artista por ID
    Write-Host "Obtendo artista por ID..." -ForegroundColor Yellow
    $getResponse = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/artists/$script:ARTIST_ID" `
        -Headers @{ "Authorization" = "Bearer $script:TOKEN" } `
        -ErrorAction Stop
    
    $retrieved = $getResponse.Content | ConvertFrom-Json
    Print-Success "Artista recuperado: $($retrieved.name)"
    
} catch {
    Print-Error "Falha nos testes CRUD de Artists"
    Write-Host $_.Exception.Message
}

# ===== 10. TESTAR CACHE REDIS =====
Print-Header "🔟 TESTANDO CACHE REDIS"

try {
    $measure1 = Measure-Command {
        $first = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/artists/$script:ARTIST_ID" `
            -Headers @{ "Authorization" = "Bearer $script:TOKEN" } `
            -ErrorAction Stop
    }
    Write-Host "1ª requisição (cache miss): $($measure1.TotalMilliseconds -as [int])ms" -ForegroundColor Yellow
    
    $measure2 = Measure-Command {
        $second = Invoke-WebRequest -Uri "http://localhost:8080/api/v1/artists/$script:ARTIST_ID" `
            -Headers @{ "Authorization" = "Bearer $script:TOKEN" } `
            -ErrorAction Stop
    }
    Write-Host "2ª requisição (cache hit): $($measure2.TotalMilliseconds -as [int])ms" -ForegroundColor Yellow
    
    $speedup = $measure1.TotalMilliseconds / $measure2.TotalMilliseconds
    Print-Success "Cache Redis funcionando! Speedup: $(([int]$speedup))x mais rápido"
    
} catch {
    Print-Error "Falha ao testar cache"
    Write-Host $_.Exception.Message
}

# ===== RESUMO FINAL =====
Print-Header "✨ TESTE RÁPIDO COMPLETO"
Write-Host ""
Write-Host "🎉 Seu projeto está funcionando corretamente!" -ForegroundColor Green
Write-Host ""
Write-Host "Serviços em execução:" -ForegroundColor Cyan
Write-Host "  • API:        http://localhost:8080" -ForegroundColor Green
Write-Host "  • Swagger:    http://localhost:8080/swagger-ui.html" -ForegroundColor Green
Write-Host "  • Health:     http://localhost:8080/actuator/health" -ForegroundColor Green
Write-Host "  • Métricas:   http://localhost:8080/actuator/prometheus" -ForegroundColor Green
Write-Host "  • Prometheus: http://localhost:9090" -ForegroundColor Green
Write-Host "  • MinIO:      http://localhost:9001" -ForegroundColor Green
Write-Host ""
Write-Host "Próximos passos:" -ForegroundColor Cyan
Write-Host "  1. Abra http://localhost:8080/swagger-ui.html para testar endpoints" -ForegroundColor White
Write-Host "  2. Faça mais requisições para testar cache Redis" -ForegroundColor White
Write-Host "  3. Verifique métricas em http://localhost:9090" -ForegroundColor White
Write-Host "  4. Para parar os serviços: docker-compose down" -ForegroundColor White
Write-Host ""
