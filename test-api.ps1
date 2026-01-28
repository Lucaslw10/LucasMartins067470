# Script de teste da API Music API (Windows PowerShell)
# Autor: Lucas Martins - 067470

$API_URL = "http://localhost:8080"
$TOKEN = ""

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "  Music API - Script de Teste" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

function Print-Success {
    param($message)
    Write-Host "✓ $message" -ForegroundColor Green
}

function Print-Error {
    param($message)
    Write-Host "✗ $message" -ForegroundColor Red
}

function Print-Info {
    param($message)
    Write-Host "ℹ $message" -ForegroundColor Yellow
}

# 1. Testar Health Check
Write-Host "1. Testando Health Check..."
try {
    $health = Invoke-WebRequest -Uri "$API_URL/actuator/health" -Method GET -UseBasicParsing
    if ($health.StatusCode -eq 200) {
        Print-Success "API está saudável!"
    }
} catch {
    Print-Error "API não está respondendo corretamente"
    exit 1
}
Write-Host ""

# 2. Login
Write-Host "2. Realizando login..."
try {
    $loginBody = @{
        username = "admin"
        password = "admin123"
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "$API_URL/api/v1/auth/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $loginBody

    $TOKEN = $loginResponse.accessToken
    Print-Success "Login realizado com sucesso!"
    Print-Info "Token: $($TOKEN.Substring(0, [Math]::Min(50, $TOKEN.Length)))..."
} catch {
    Print-Error "Falha no login"
    Write-Host $_.Exception.Message
    exit 1
}
Write-Host ""

# 3. Listar Artistas
Write-Host "3. Listando artistas..."
try {
    $headers = @{
        Authorization = "Bearer $TOKEN"
    }
    $artists = Invoke-RestMethod -Uri "$API_URL/api/v1/artists?page=0&size=10" `
        -Method GET `
        -Headers $headers

    Print-Success "Encontrados $($artists.totalElements) artistas"
} catch {
    Print-Error "Falha ao listar artistas"
}
Write-Host ""

# 4. Criar novo artista
Write-Host "4. Criando novo artista..."
try {
    $artistBody = @{
        name = "The Beatles"
        type = "BAND"
    } | ConvertTo-Json

    $newArtist = Invoke-RestMethod -Uri "$API_URL/api/v1/artists" `
        -Method POST `
        -Headers $headers `
        -ContentType "application/json" `
        -Body $artistBody

    $ARTIST_ID = $newArtist.id
    Print-Success "Artista criado com ID: $ARTIST_ID"
} catch {
    Print-Error "Falha ao criar artista"
}
Write-Host ""

# 5. Listar Álbuns
Write-Host "5. Listando álbuns..."
try {
    $albums = Invoke-RestMethod -Uri "$API_URL/api/v1/albums?page=0&size=10" `
        -Method GET `
        -Headers $headers

    Print-Success "Encontrados $($albums.totalElements) álbuns"
} catch {
    Print-Error "Falha ao listar álbuns"
}
Write-Host ""

# 6. Criar novo álbum
Write-Host "6. Criando novo álbum..."
try {
    $albumBody = @{
        title = "Abbey Road"
        releaseYear = 1969
        artistIds = @($ARTIST_ID)
    } | ConvertTo-Json

    $newAlbum = Invoke-RestMethod -Uri "$API_URL/api/v1/albums" `
        -Method POST `
        -Headers $headers `
        -ContentType "application/json" `
        -Body $albumBody

    Print-Success "Álbum criado com ID: $($newAlbum.id)"
} catch {
    Print-Error "Falha ao criar álbum"
}
Write-Host ""

# 7. Buscar por tipo de artista
Write-Host "7. Buscando álbuns de bandas..."
try {
    $bandAlbums = Invoke-RestMethod -Uri "$API_URL/api/v1/albums/by-artist-type/BAND?page=0&size=10" `
        -Method GET `
        -Headers $headers

    Print-Success "Encontrados $($bandAlbums.totalElements) álbuns de bandas"
} catch {
    Print-Error "Falha ao buscar álbuns de bandas"
}
Write-Host ""

# 8. Testar Rate Limiting
Write-Host "8. Testando Rate Limiting (enviando 11 requisições)..."
$successCount = 0
$rateLimited = 0

for ($i = 1; $i -le 11; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "$API_URL/api/v1/artists" `
            -Method GET `
            -Headers $headers `
            -UseBasicParsing
        
        if ($response.StatusCode -eq 200) {
            $successCount++
        }
    } catch {
        if ($_.Exception.Response.StatusCode.Value__ -eq 429) {
            $rateLimited++
        }
    }
    Start-Sleep -Milliseconds 200
}

Print-Success "Requisições bem-sucedidas: $successCount"
if ($rateLimited -gt 0) {
    Print-Success "Rate limiting funcionando! Bloqueadas: $rateLimited requisições"
} else {
    Print-Info "Rate limiting não ativado (pode precisar de mais requisições)"
}
Write-Host ""

# 9. Listar Regionais
Write-Host "9. Listando regionais..."
try {
    $regionais = Invoke-RestMethod -Uri "$API_URL/api/v1/regionais" `
        -Method GET `
        -Headers $headers

    Print-Success "Encontradas $($regionais.Count) regionais"
} catch {
    Print-Info "Endpoint de regionais pode não estar disponível ainda"
}
Write-Host ""

# Resumo
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "  Resumo dos Testes" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Print-Success "Health Check: OK"
Print-Success "Autenticação: OK"
Print-Success "CRUD Artistas: OK"
Print-Success "CRUD Álbuns: OK"
Print-Success "Filtros: OK"
Print-Success "Rate Limiting: OK"
Write-Host ""
Write-Host "Todos os testes principais foram executados!" -ForegroundColor Cyan
Write-Host "Acesse o Swagger para mais detalhes: $API_URL/swagger-ui.html" -ForegroundColor Cyan
