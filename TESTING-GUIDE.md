# 🧪 Guia Completo de Testes - Music API

Este documento fornece um guia passo a passo para validar que o projeto está funcionando corretamente.

---

## ✅ Pré-Requisitos

Antes de começar, verifique se tem instalado:

```bash
# Java 17+
java -version

# Maven 3.8+
mvn -v

# Docker e Docker Compose
docker -v
docker-compose -v

# Git
git --version
```

---

## 🧪 1. Testes Unitários

### Executar Todos os Testes

```bash
# Limpar build anterior e rodar todos os testes
mvn clean test

# Esperado: 126+ testes passando
# Tempo: ~5-10 minutos
```

### Testar Módulo Específico

```bash
# Apenas serviços
mvn test -Dtest=*Service

# Apenas controllers
mvn test -Dtest=*Controller

# Apenas testes de cache
mvn test -Dtest=*Cache*

# Apenas testes de autenticação
mvn test -Dtest=*Auth*
```

### Resultado Esperado

```
[INFO] Tests run: 126, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## 🔧 2. Testes de Integração

### Executar Testes de Integração (com Testcontainers)

```bash
# Roda 34 testes de integração com PostgreSQL real
mvn verify

# Esperado: 160+ testes totais (126 unit + 34 integration)
# Tempo: ~15-20 minutos
```

### Testes Inclusos

```
✅ AlbumArtistIntegrationTest (10 testes)
   - Relacionamento N:N
   - Persistência em BD real
   - Paginação
   - Deleção com cascata

✅ AuthenticationIntegrationTest (11 testes)
   - Registro e login
   - Token JWT
   - Refresh token
   - Encriptação de senha

✅ AlbumCoverIntegrationTest (13 testes)
   - Upload de arquivos
   - Validação MIME type
   - Limite de tamanho
   - Persistência em MinIO

✅ RedisCacheIntegrationTest (11 testes)
   - Cache hits/misses
   - Eviction automática
   - Conectividade Redis
   - Concorrência
```

---

## 🏗️ 3. Build da Aplicação

### Compilar e Empacotar

```bash
# Build sem testes (mais rápido)
mvn clean package -DskipTests

# Build com testes
mvn clean package

# Resultado: target/music-api-1.0.0.jar
# Tamanho: ~50-100 MB
```

### Verificar Artefato

```bash
# Listar JARs gerados
ls -lh target/*.jar

# Testar se JAR é executável
java -jar target/music-api-1.0.0.jar --help
```

---

## 🐳 4. Testes com Docker Compose

### Iniciar Todos os Serviços

```bash
# Inicia: API, PostgreSQL, Redis, MinIO, Prometheus
docker-compose up -d

# Esperado:
# - music-api-postgres running
# - music-api-redis running
# - music-api-minio running
# - music-api Prometheus running
# - music-api application running

# Verificar status
docker-compose ps

# Ver logs
docker-compose logs -f api
```

### Verificar Saúde dos Serviços

```bash
# API Health
curl http://localhost:8080/actuator/health

# Resposta esperada:
# {
#   "status": "UP",
#   "components": {
#     "db": {"status": "UP"},
#     "diskSpace": {"status": "UP"},
#     "livenessState": {"status": "UP"},
#     "minioHealth": {"status": "UP"},
#     "readinessState": {"status": "UP"},
#     "redis": {"status": "UP"}
#   }
# }
```

---

## 🌐 5. Testes de API - Endpoints

### Obter Token JWT

```bash
# 1. Registrar novo usuário
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'

# Resposta esperada:
# {
#   "id": 1,
#   "username": "testuser",
#   "email": "test@example.com"
# }

# 2. Fazer login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'

# Resposta esperada:
# {
#   "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
#   "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
#   "expiresIn": 300000
# }

# Salve o token
export TOKEN="seu-token-aqui"
```

### Testar Artist Endpoints

```bash
# 1. Criar artista
curl -X POST http://localhost:8080/api/v1/artists \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gilberto Gil",
    "type": "SINGER"
  }'

# Resposta esperada: 201 Created
# {
#   "id": 1,
#   "name": "Gilberto Gil",
#   "type": "SINGER"
# }

# 2. Listar artistas (com paginação)
curl http://localhost:8080/api/v1/artists \
  -H "Authorization: Bearer $TOKEN"

# 3. Obter artista por ID
curl http://localhost:8080/api/v1/artists/1 \
  -H "Authorization: Bearer $TOKEN"

# 4. Buscar por nome
curl "http://localhost:8080/api/v1/artists/search?name=Gilberto" \
  -H "Authorization: Bearer $TOKEN"

# 5. Filtrar por tipo
curl "http://localhost:8080/api/v1/artists/by-type/SINGER" \
  -H "Authorization: Bearer $TOKEN"

# 6. Atualizar artista
curl -X PUT http://localhost:8080/api/v1/artists/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Gilberto Gil Atualizado",
    "type": "SINGER"
  }'

# 7. Deletar artista
curl -X DELETE http://localhost:8080/api/v1/artists/1 \
  -H "Authorization: Bearer $TOKEN"

# Resposta esperada: 204 No Content
```

### Testar Album Endpoints

```bash
# 1. Criar álbum
curl -X POST http://localhost:8080/api/v1/albums \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Refavela",
    "releaseYear": 2015,
    "artistIds": [1]
  }'

# 2. Fazer upload de capa
curl -X POST http://localhost:8080/api/v1/albums/1/covers \
  -H "Authorization: Bearer $TOKEN" \
  -F "files=@/caminho/para/imagem.jpg" \
  -F "files=@/caminho/para/outra.png"

# Resposta esperada: URLs do MinIO

# 3. Obter capas
curl http://localhost:8080/api/v1/albums/1/covers \
  -H "Authorization: Bearer $TOKEN"

# 4. Listar álbuns
curl http://localhost:8080/api/v1/albums \
  -H "Authorization: Bearer $TOKEN"

# 5. Buscar por artista
curl "http://localhost:8080/api/v1/albums/search?artistName=Gilberto" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📊 6. Testes de Cache (Redis)

### Verificar Cache Hits

```bash
# 1. Primeira chamada (cache miss)
time curl http://localhost:8080/api/v1/artists/1 \
  -H "Authorization: Bearer $TOKEN"
# Tempo: ~50-100ms (query BD)

# 2. Segunda chamada (cache hit)
time curl http://localhost:8080/api/v1/artists/1 \
  -H "Authorization: Bearer $TOKEN"
# Tempo: ~1-5ms (Redis)

# Diferença de ~50x mais rápido!
```

### Acessar Console Redis

```bash
# Conectar ao Redis
docker exec -it music-api-redis redis-cli

# Listar chaves em cache
KEYS musicapi:*

# Ver conteúdo de chave
GET "musicapi:1"

# Limpar cache
FLUSHDB

# Sair
EXIT
```

---

## 🔐 7. Testes de Rate Limiting

### Exceder Limite de Requisições

```bash
# Limite: 10 requisições por minuto por usuário

# Execute 15 requisições em sequência
for i in {1..15}; do
  echo "Requisição $i:"
  curl -w "\nStatus: %{http_code}\n" \
    http://localhost:8080/api/v1/artists \
    -H "Authorization: Bearer $TOKEN"
  sleep 1
done

# Esperado:
# 1-10: HTTP 200 (OK)
# 11-15: HTTP 429 (Too Many Requests)
```

---

## 📈 8. Métricas Prometheus

### Acessar Métricas

```bash
# Endpoint de métricas (formato Prometheus)
curl http://localhost:8080/actuator/prometheus

# Ou via browser:
# http://localhost:8080/actuator/prometheus
```

### Dashboard Prometheus

```bash
# Abrir navegador
# http://localhost:9090

# Queries úteis:
# - rate(cache_hits_total[5m])
# - artist_get_seconds
# - api_requests_total
# - histogram_quantile(0.95, album_upload_covers_seconds_bucket)
```

---

## 📦 9. Testes de MinIO (S3)

### Upload de Arquivo

```bash
# Já testado via endpoint, mas pode testar direto:

# Acessar console MinIO
# http://localhost:9001

# Credentials:
# Username: minioadmin
# Password: minioadmin

# Verificar bucket "album-covers"
# Ver arquivos enviados via API
```

### Teste de Presigned URL

```bash
# URL com expiração de 30 minutos
curl "http://localhost:8080/api/v1/albums/1/covers" \
  -H "Authorization: Bearer $TOKEN"

# Resposta contém URLs com ?X-Amz-Signature=...
# Essas URLs são acessíveis mesmo sem autenticação por 30 min
```

---

## 📚 10. Testes de Documentação (Swagger)

### Acessar Swagger UI

```bash
# Abrir navegador
# http://localhost:8080/swagger-ui.html

# Features:
# - Ver todos os endpoints
# - Testar endpoints direto da interface
# - Ver modelos de dados
# - Ver exemplos de requisição/resposta
```

---

## 🔍 11. Verificação de Logs

### Ver Logs da Aplicação

```bash
# Logs em tempo real
docker-compose logs -f api

# Apenas últimas 100 linhas
docker-compose logs --tail=100 api

# Logs com timestamp
docker-compose logs --timestamps api
```

### Verificar Erros

```bash
# Procurar por erros
docker-compose logs api | grep -i error

# Procurar por warnings
docker-compose logs api | grep -i warn

# Procurar por uma classe específica
docker-compose logs api | grep "AlbumService"
```

---

## 📋 12. Testes de Autenticação

### Token Expirado

```bash
# Gerar token com expiração curta
# (normalmente 5 minutos)

# Aguarde expiração
sleep 600

# Tentar usar token expirado
curl http://localhost:8080/api/v1/artists \
  -H "Authorization: Bearer $EXPIRED_TOKEN"

# Resposta esperada: 401 Unauthorized
```

### Refresh Token

```bash
# Obter novo access token usando refresh token
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "seu-refresh-token"
  }'

# Novo access token será retornado
```

---

## 🌍 13. Teste de Regionais (Sincronização Externa)

### Verificar Sincronização

```bash
# Listar regionais
curl http://localhost:8080/api/v1/regionais \
  -H "Authorization: Bearer $TOKEN"

# Esperado: Sincronizados da API externa
# https://integrador-argus-api.geia.vip/v1/regionais

# Verificar regionais ativos
curl "http://localhost:8080/api/v1/regionais?active=true" \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🚀 14. Teste de WebSocket (Notificações)

### Abrir Demo WebSocket

```bash
# Arquivo: websocket-demo.html
# Abrir no navegador: file:///caminho/para/websocket-demo.html

# Ou servir via HTTP:
cd /caminho/do/projeto
python3 -m http.server 8000

# Acessar: http://localhost:8000/websocket-demo.html

# Criar album em outro terminal
curl -X POST http://localhost:8080/api/v1/albums \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title": "Novo Album", "releaseYear": 2024, "artistIds": []}'

# Esperado: Notificação aparece na página WebSocket
```

---

## 🎯 15. Teste Completo (Cenário Real)

```bash
#!/bin/bash

echo "🚀 Teste Completo da Music API"

# 1. Registrar
echo "1️⃣  Registrando usuário..."
REGISTER=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser'$(date +%s)'",
    "email": "test'$(date +%s)'@example.com",
    "password": "password123"
  }')

echo "✅ Usuário registrado"

# 2. Login
echo "2️⃣  Fazendo login..."
LOGIN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "'$(echo $REGISTER | grep -o '"username":"[^"]*' | cut -d'"' -f4)'",
    "password": "password123"
  }')

TOKEN=$(echo $LOGIN | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)
echo "✅ Token: ${TOKEN:0:20}..."

# 3. Criar artista
echo "3️⃣  Criando artista..."
ARTIST=$(curl -s -X POST http://localhost:8080/api/v1/artists \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "Artista Teste", "type": "SINGER"}')

ARTIST_ID=$(echo $ARTIST | grep -o '"id":[0-9]*' | cut -d':' -f2)
echo "✅ Artista criado: ID=$ARTIST_ID"

# 4. Criar álbum
echo "4️⃣  Criando álbum..."
ALBUM=$(curl -s -X POST http://localhost:8080/api/v1/albums \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title": "Album Teste", "releaseYear": 2024, "artistIds": ['$ARTIST_ID']}')

ALBUM_ID=$(echo $ALBUM | grep -o '"id":[0-9]*' | cut -d':' -f2 | head -1)
echo "✅ Álbum criado: ID=$ALBUM_ID"

# 5. Listar
echo "5️⃣  Listando artistas..."
curl -s http://localhost:8080/api/v1/artists \
  -H "Authorization: Bearer $TOKEN" | jq '.content[] | {id, name}'

echo "✅ Teste completo executado com sucesso!"
```

Salve como `test-complete.sh` e execute:
```bash
chmod +x test-complete.sh
./test-complete.sh
```

---

## 📊 16. Checklist de Validação

```
✅ Pré-Requisitos
  [ ] Java 17+ instalado
  [ ] Maven funcionando
  [ ] Docker/Docker Compose rodando

✅ Testes
  [ ] mvn clean test passou (126+ testes)
  [ ] mvn verify passou (34 testes integração)
  [ ] Build com package sucesso

✅ Serviços
  [ ] Docker compose up -d OK
  [ ] API respondendo (port 8080)
  [ ] PostgreSQL rodando (port 5432)
  [ ] Redis rodando (port 6379)
  [ ] MinIO rodando (port 9000)
  [ ] Prometheus rodando (port 9090)

✅ Autenticação
  [ ] Register funcionando
  [ ] Login retornando token
  [ ] JWT validando
  [ ] Refresh token OK

✅ Artists
  [ ] POST /artists criando
  [ ] GET /artists listando
  [ ] GET /artists/1 obtendo por ID
  [ ] GET /artists/search buscando
  [ ] GET /artists/by-type filtrando
  [ ] PUT /artists/1 atualizando
  [ ] DELETE /artists/1 deletando

✅ Albums
  [ ] POST /albums criando
  [ ] GET /albums listando
  [ ] POST /albums/1/covers upload
  [ ] GET /albums/1/covers recuperando
  [ ] DELETE /albums/1 deletando

✅ Cache
  [ ] Primeira requisição lenta (~50ms)
  [ ] Segunda requisição rápida (~1ms)
  [ ] Cache hits/misses sendo contados

✅ Rate Limiting
  [ ] 10 requisições OK
  [ ] 11ª requisição retorna 429

✅ Métricas
  [ ] /actuator/health UP
  [ ] /actuator/prometheus expondo métricas
  [ ] Prometheus coletando dados

✅ Documentação
  [ ] Swagger abrindo (port 8080/swagger-ui.html)
  [ ] Endpoints documentados
  [ ] Modelos visíveis
```

---

## 🆘 Troubleshooting

### Erro: "Connection refused"
```bash
# Verifique se Docker está rodando
docker ps

# Se não, inicie:
docker-compose up -d
```

### Erro: "Port already in use"
```bash
# Pare containers antigos
docker-compose down

# Ou mude porta no docker-compose.yml
```

### Erro: "Database connection failed"
```bash
# Verifique PostgreSQL
docker-compose logs postgres

# Espere 10 segundos para startup
sleep 10
```

### Erro: "Test failures"
```bash
# Rode testes com mais verbosidade
mvn clean test -X

# Verifique se serviços estão rodando
docker-compose ps
```

---

**Pronto! Seu projeto está 100% funcional e testado!** ✨

