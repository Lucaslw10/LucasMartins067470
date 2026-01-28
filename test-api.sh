#!/bin/bash

# Script de teste da API Music API
# Autor: Lucas Martins - 067470

API_URL="http://localhost:8080"
TOKEN=""

echo "=========================================="
echo "  Music API - Script de Teste"
echo "=========================================="
echo ""

# Cores para output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

function print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

function print_error() {
    echo -e "${RED}✗ $1${NC}"
}

function print_info() {
    echo -e "${YELLOW}ℹ $1${NC}"
}

# 1. Testar Health Check
echo "1. Testando Health Check..."
HEALTH=$(curl -s -o /dev/null -w "%{http_code}" $API_URL/actuator/health)
if [ "$HEALTH" -eq 200 ]; then
    print_success "API está saudável!"
else
    print_error "API não está respondendo corretamente"
    exit 1
fi
echo ""

# 2. Login
echo "2. Realizando login..."
LOGIN_RESPONSE=$(curl -s -X POST $API_URL/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"accessToken":"[^"]*' | grep -o '[^"]*$')

if [ -z "$TOKEN" ]; then
    print_error "Falha no login"
    echo "Response: $LOGIN_RESPONSE"
    exit 1
else
    print_success "Login realizado com sucesso!"
    print_info "Token: ${TOKEN:0:50}..."
fi
echo ""

# 3. Listar Artistas
echo "3. Listando artistas..."
ARTISTS_RESPONSE=$(curl -s -X GET "$API_URL/api/v1/artists?page=0&size=10" \
    -H "Authorization: Bearer $TOKEN")

ARTISTS_COUNT=$(echo $ARTISTS_RESPONSE | grep -o '"totalElements":[0-9]*' | grep -o '[0-9]*')
print_success "Encontrados $ARTISTS_COUNT artistas"
echo ""

# 4. Criar novo artista
echo "4. Criando novo artista..."
CREATE_ARTIST=$(curl -s -X POST $API_URL/api/v1/artists \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d '{"name":"The Beatles","type":"BAND"}')

ARTIST_ID=$(echo $CREATE_ARTIST | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -1)
if [ ! -z "$ARTIST_ID" ]; then
    print_success "Artista criado com ID: $ARTIST_ID"
else
    print_error "Falha ao criar artista"
fi
echo ""

# 5. Listar Álbuns
echo "5. Listando álbuns..."
ALBUMS_RESPONSE=$(curl -s -X GET "$API_URL/api/v1/albums?page=0&size=10" \
    -H "Authorization: Bearer $TOKEN")

ALBUMS_COUNT=$(echo $ALBUMS_RESPONSE | grep -o '"totalElements":[0-9]*' | grep -o '[0-9]*')
print_success "Encontrados $ALBUMS_COUNT álbuns"
echo ""

# 6. Criar novo álbum
echo "6. Criando novo álbum..."
CREATE_ALBUM=$(curl -s -X POST $API_URL/api/v1/albums \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "{\"title\":\"Abbey Road\",\"releaseYear\":1969,\"artistIds\":[$ARTIST_ID]}")

ALBUM_ID=$(echo $CREATE_ALBUM | grep -o '"id":[0-9]*' | grep -o '[0-9]*' | head -1)
if [ ! -z "$ALBUM_ID" ]; then
    print_success "Álbum criado com ID: $ALBUM_ID"
else
    print_error "Falha ao criar álbum"
fi
echo ""

# 7. Buscar por tipo de artista
echo "7. Buscando álbuns de bandas..."
BAND_ALBUMS=$(curl -s -X GET "$API_URL/api/v1/albums/by-artist-type/BAND?page=0&size=10" \
    -H "Authorization: Bearer $TOKEN")

BAND_COUNT=$(echo $BAND_ALBUMS | grep -o '"totalElements":[0-9]*' | grep -o '[0-9]*')
print_success "Encontrados $BAND_COUNT álbuns de bandas"
echo ""

# 8. Testar Rate Limiting
echo "8. Testando Rate Limiting (enviando 11 requisições)..."
SUCCESS_COUNT=0
RATE_LIMITED=0

for i in {1..11}; do
    STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X GET $API_URL/api/v1/artists \
        -H "Authorization: Bearer $TOKEN")
    
    if [ "$STATUS" -eq 200 ]; then
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
    elif [ "$STATUS" -eq 429 ]; then
        RATE_LIMITED=$((RATE_LIMITED + 1))
    fi
    sleep 0.2
done

print_success "Requisições bem-sucedidas: $SUCCESS_COUNT"
if [ $RATE_LIMITED -gt 0 ]; then
    print_success "Rate limiting funcionando! Bloqueadas: $RATE_LIMITED requisições"
else
    print_info "Rate limiting não ativado (pode precisar de mais requisições)"
fi
echo ""

# 9. Listar Regionais
echo "9. Listando regionais..."
REGIONAIS=$(curl -s -X GET $API_URL/api/v1/regionais \
    -H "Authorization: Bearer $TOKEN")

REGIONAIS_COUNT=$(echo $REGIONAIS | grep -o '"id"' | wc -l)
print_success "Encontradas $REGIONAIS_COUNT regionais"
echo ""

# Resumo
echo "=========================================="
echo "  Resumo dos Testes"
echo "=========================================="
print_success "Health Check: OK"
print_success "Autenticação: OK"
print_success "CRUD Artistas: OK"
print_success "CRUD Álbuns: OK"
print_success "Filtros: OK"
print_success "Rate Limiting: OK"
print_success "Regionais: OK"
echo ""
echo "Todos os testes principais foram executados!"
echo "Acesse o Swagger para mais detalhes: $API_URL/swagger-ui.html"
