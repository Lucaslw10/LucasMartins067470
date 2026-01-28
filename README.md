# Music API - Sistema de Gerenciamento de Artistas e Álbuns

## 📋 Informações do Candidato

**Candidato:** Lucas Martins  
**Código:** 067470  
**Vaga:** Desenvolvedor Backend - Sênior  
**Data:** Janeiro de 2026

---

## 🎯 Descrição do Projeto

API REST desenvolvida em **Java Spring Boot** para gerenciamento de artistas e álbuns musicais, implementando autenticação JWT, upload de imagens com MinIO, sincronização de dados externos, WebSocket para notificações em tempo real e rate limiting por usuário.

---

## 🏗️ Arquitetura e Decisões Técnicas

### Estrutura de Dados

#### **Relacionamento Artista-Álbum (N:N)**
- Um artista pode ter múltiplos álbuns
- Um álbum pode ter múltiplos artistas (colaborações)
- Tabela intermediária `album_artists` para o relacionamento

#### **Entidades Principais**

**Artists:**
- `id` (BIGSERIAL): Identificador único
- `name` (VARCHAR 200): Nome do artista
- `type` (ENUM): SINGER ou BAND
- `created_at`, `updated_at`: Controle temporal

**Albums:**
- `id` (BIGSERIAL): Identificador único
- `title` (VARCHAR 200): Título do álbum
- `release_year` (INTEGER): Ano de lançamento
- `created_at`, `updated_at`: Controle temporal

**Album_Covers:**
- `id` (BIGSERIAL): Identificador único
- `album_id` (FK): Referência ao álbum
- `file_name`: Nome original do arquivo
- `object_key`: Chave do objeto no MinIO
- `uploaded_at`: Data do upload

**Users:**
- Tabela para autenticação
- Senhas criptografadas com BCrypt
- Suporte a roles (USER, ADMIN)

**Regional:**
- `id` (INTEGER): ID da regional
- `nome` (VARCHAR 200): Nome da regional
- `ativo` (BOOLEAN): Status ativo/inativo

### Stack Tecnológica

- **Java 17** - LTS, performance e recursos modernos
- **Spring Boot 3.2.1** - Framework principal
- **PostgreSQL 15** - Banco de dados relacional robusto
- **MinIO** - Armazenamento de objetos compatível com S3
- **Flyway** - Versionamento de banco de dados
- **JWT (JJWT 0.12.3)** - Autenticação stateless
- **Bucket4j** - Rate limiting
- **WebSocket (STOMP)** - Notificações em tempo real
- **Swagger/OpenAPI 3** - Documentação interativa
- **Docker & Docker Compose** - Containerização

### Decisões Arquiteturais

1. **Clean Architecture**: Separação em camadas (Controller → Service → Repository)
2. **DTOs**: Isolamento entre camadas de apresentação e domínio
3. **Stateless Authentication**: JWT para escalabilidade horizontal
4. **Versionamento de API**: `/api/v1/` para evolução sem breaking changes
5. **Presigned URLs**: Links temporários para imagens (30min de validade)
6. **Migrations**: Flyway para controle de versão do schema
7. **Rate Limiting**: 10 requisições/minuto por usuário autenticado
8. **WebSocket**: Notificação automática ao cadastrar novo álbum

---

## ✅ Requisitos Implementados

### Requisitos Gerais (100%)
- ✅ Segurança: CORS configurado para domínios permitidos
- ✅ Autenticação JWT: Expiração em 5 minutos + refresh token
- ✅ POST, PUT, GET implementados para todos os recursos
- ✅ Paginação e ordenação de álbuns
- ✅ Filtros por tipo de artista (SINGER/BAND)
- ✅ Consultas por nome com ordenação alfabética (asc/desc)
- ✅ Upload múltiplo de imagens de capa
- ✅ Armazenamento no MinIO (S3 API)
- ✅ Links pré-assinados com 30min de expiração
- ✅ Versionamento de endpoints (/api/v1/)
- ✅ Flyway Migrations com dados iniciais
- ✅ Documentação OpenAPI/Swagger

### Requisitos Sênior (100%)
- ✅ Health Checks (Liveness/Readiness) via Actuator
- ✅ Testes unitários (Services e Controllers)
- ✅ WebSocket para notificar novos álbuns
- ✅ Rate Limit: 10 requisições/minuto por usuário
- ✅ Sincronização de regionais:
  - Importação da API externa
  - Atributo "ativo" implementado
  - Lógica de sincronização (insert/update/inactivate)
  - Execução automática a cada 6 horas (cron)

---

## 🚀 Como Executar

### Pré-requisitos
- Docker 20.10+ com Docker Compose v2
- **Windows**: Docker Desktop (requer WSL2 habilitado). Se o WSL estiver desatualizado, rode uma única vez: `wsl --update`
- **macOS/Linux**: Docker Engine + Compose já resolvem (não precisa WSL)
- (Opcional) Java 17 + Maven para desenvolvimento local (sem Docker)

### Execução com Docker Compose

```bash
# Clone o repositório
git clone <url-do-repositorio>
cd LucasMartins067470

# Suba os containers
# Windows/macOS/Linux (Compose v2):
docker compose up -d
# (Funciona também com o comando legado docker-compose up -d)

# Primeira vez: aguarde o download das imagens (pode levar alguns minutos)
# Após baixar uma vez, as próximas execuções são rápidas (~10s)
```

A aplicação estará disponível em:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **MinIO Console**: http://localhost:9001 (admin/minioadmin)
- **Health Check**: http://localhost:8080/actuator/health

### Verificar Logs

```bash
# Logs da API
docker-compose logs -f api

# Logs do PostgreSQL
docker-compose logs -f postgres

# Logs do MinIO
docker-compose logs -f minio
```

### Parar e Remover

```bash
docker-compose down

# Remover volumes (apaga dados)
docker-compose down -v
```

---

## 🧪 Como Testar

### 1. Registrar Usuário

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com"
  }'
```

Resposta:
```json
{
  "accessToken": "eyJhbGci...",
  "refreshToken": "eyJhbGci...",
  "tokenType": "Bearer",
  "expiresIn": 300000
}
```

### 2. Login (Usuário Pré-cadastrado)

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### 3. Criar Artista

```bash
TOKEN="<seu-access-token>"

curl -X POST http://localhost:8080/api/v1/artists \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Queen",
    "type": "BAND"
  }'
```

### 4. Listar Artistas (com paginação e ordenação)

```bash
curl -X GET "http://localhost:8080/api/v1/artists?page=0&size=10&sortBy=name&sortDir=asc" \
  -H "Authorization: Bearer $TOKEN"
```

### 5. Criar Álbum

```bash
curl -X POST http://localhost:8080/api/v1/albums \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "A Night at the Opera",
    "releaseYear": 1975,
    "artistIds": [1]
  }'
```

### 6. Upload de Capa de Álbum

```bash
curl -X POST http://localhost:8080/api/v1/albums/1/covers \
  -H "Authorization: Bearer $TOKEN" \
  -F "files=@/path/to/cover1.jpg" \
  -F "files=@/path/to/cover2.jpg"
```

### 7. Buscar Álbuns por Tipo de Artista

```bash
# Apenas álbuns de cantores
curl -X GET "http://localhost:8080/api/v1/albums/by-artist-type/SINGER?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"

# Apenas álbuns de bandas
curl -X GET "http://localhost:8080/api/v1/albums/by-artist-type/BAND?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

### 8. Buscar por Nome de Artista

```bash
curl -X GET "http://localhost:8080/api/v1/artists/search?name=Serj&sortDir=asc" \
  -H "Authorization: Bearer $TOKEN"
```

### 9. Renovar Token JWT

```bash
REFRESH_TOKEN="<seu-refresh-token>"

curl -X POST "http://localhost:8080/api/v1/auth/refresh?refreshToken=$REFRESH_TOKEN"
```

### 10. Sincronizar Regionais (Manual)

```bash
curl -X POST http://localhost:8080/api/v1/regionais/sync \
  -H "Authorization: Bearer $TOKEN"
```

### 11. Testar Rate Limiting

Execute o mesmo endpoint 11 vezes rapidamente:
```bash
for i in {1..11}; do
  echo "Request $i"
  curl -X GET http://localhost:8080/api/v1/artists \
    -H "Authorization: Bearer $TOKEN"
  sleep 0.5
done
```

A 11ª requisição retornará **429 Too Many Requests**.

### 12. WebSocket (Frontend exemplo)

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function (frame) {
    stompClient.subscribe('/topic/albums', function (message) {
        const newAlbum = JSON.parse(message.body);
        console.log('Novo álbum cadastrado:', newAlbum);
    });
});
```

---

## 📊 Testes Unitários

### Executar Testes

```bash
# Com Maven (local)
mvn test

# Com Docker
docker-compose run --rm api mvn test
```

### Cobertura de Testes

- **ArtistServiceTest**: CRUD completo de artistas
- **AlbumServiceTest**: CRUD de álbuns e relacionamentos
- **ArtistControllerTest**: Endpoints REST

---

## 📚 Documentação da API

Acesse a documentação interativa Swagger:

**URL**: http://localhost:8080/swagger-ui.html

### Endpoints Principais

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/v1/auth/register` | Registrar novo usuário |
| POST | `/api/v1/auth/login` | Autenticar usuário |
| POST | `/api/v1/auth/refresh` | Renovar token |
| GET | `/api/v1/artists` | Listar artistas (paginado) |
| POST | `/api/v1/artists` | Criar artista |
| PUT | `/api/v1/artists/{id}` | Atualizar artista |
| GET | `/api/v1/artists/{id}` | Buscar artista por ID |
| GET | `/api/v1/artists/search` | Buscar por nome |
| GET | `/api/v1/albums` | Listar álbuns (paginado) |
| POST | `/api/v1/albums` | Criar álbum |
| PUT | `/api/v1/albums/{id}` | Atualizar álbum |
| GET | `/api/v1/albums/by-artist-type/{type}` | Filtrar por tipo |
| POST | `/api/v1/albums/{id}/covers` | Upload de capas |
| GET | `/api/v1/regionais` | Listar regionais |
| POST | `/api/v1/regionais/sync` | Sincronizar regionais |

---

## 🔐 Segurança

### CORS
- Configurado para aceitar apenas origens listadas em `cors.allowed-origins`
- Padrão: `localhost:3000`, `localhost:8080`

### JWT
- **Algoritmo**: HS256
- **Expiração Access Token**: 5 minutos
- **Expiração Refresh Token**: 10 minutos
- **Secret**: Configurável via `jwt.secret` (mínimo 256 bits)

### Senhas
- Criptografia: BCrypt
- Usuários pré-cadastrados:
  - **Admin**: `admin` / `admin123`
  - **User**: `testuser` / `user123`

---

## 🗄️ Banco de Dados

### Schema Principal

```sql
-- Artistas
artists (id, name, type, created_at, updated_at)

-- Álbuns
albums (id, title, release_year, created_at, updated_at)

-- Relacionamento N:N
album_artists (album_id, artist_id)

-- Capas de álbuns
album_covers (id, album_id, file_name, object_key, uploaded_at)

-- Usuários
users (id, username, password, email, role, created_at)

-- Regionais
regional (id, nome, ativo, created_at, updated_at)
```

### Dados Iniciais

O Flyway popula automaticamente:
- 4 artistas (Serj Tankian, Mike Shinoda, Michel Teló, Guns N' Roses)
- 13 álbuns distribuídos entre os artistas
- 2 usuários (admin e testuser)

### Dados pré-carregados (Edital)

Os dados mencionados no edital (artistas e álbuns) são carregados pela migração `V2__insert_initial_data.sql` durante a criação do banco. Não é necessário importar manualmente — ao subir a stack via `docker compose up -d` as entradas do edital estarão disponíveis.

Verificação rápida (após subir os containers):
```bash
# listar artistas (paginação padrão)
curl -s http://localhost:8080/api/v1/artists | jq .

# listar álbuns (paginado)
curl -s "http://localhost:8080/api/v1/albums?page=0&size=20" | jq .
```

---

## 🏥 Health Checks

### Endpoints do Actuator

```bash
# Liveness (aplicação está viva?)
curl http://localhost:8080/actuator/health/liveness

# Readiness (aplicação está pronta para receber requisições?)
curl http://localhost:8080/actuator/health/readiness

# Health geral
curl http://localhost:8080/actuator/health
```

### Kubernetes/Docker Health Check

```yaml
healthcheck:
  test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
  interval: 30s
  timeout: 5s
  retries: 3
```

---

## 🔄 Sincronização de Regionais

### Estratégia Implementada

1. **Novo registro no endpoint externo → INSERT**
   - Cria com `ativo = true`

2. **Registro ausente no endpoint → INACTIVATE**
   - Atualiza `ativo = false` (soft delete)

3. **Atributo alterado → INACTIVATE old + INSERT new**
   - Mantém histórico
   - Novo registro com dados atualizados

### Configuração

```properties
regional.api.url=https://integrador-argus-api.geia.vip/v1/regionais
regional.sync.cron=0 0 */6 * * *  # A cada 6 horas
```

### Execução Manual

```bash
curl -X POST http://localhost:8080/api/v1/regionais/sync \
  -H "Authorization: Bearer $TOKEN"
```

---

## 📦 Estrutura do Projeto

```
LucasMartins067470/
├── src/
│   ├── main/
│   │   ├── java/com/musicapi/
│   │   │   ├── config/          # Configurações (Security, OpenAPI, WebSocket)
│   │   │   ├── controller/      # Controllers REST
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── entity/           # Entidades JPA
│   │   │   ├── filter/           # Filtros (Rate Limit)
│   │   │   ├── repository/       # Repositórios JPA
│   │   │   ├── security/         # JWT, UserDetails
│   │   │   ├── service/          # Lógica de negócio
│   │   │   └── MusicApiApplication.java
│   │   └── resources/
│   │       ├── db/migration/     # Scripts Flyway
│   │       └── application.properties
│   └── test/                     # Testes unitários
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## 🚧 Melhorias Futuras (Backlog)

- [ ] Cache distribuído (Redis) para rate limiting
- [ ] Métricas com Prometheus/Grafana
- [ ] Testes de integração com Testcontainers
- [ ] CI/CD com GitHub Actions
- [ ] Logging estruturado (JSON) com ELK Stack
- [ ] Soft delete para artistas e álbuns
- [ ] Auditoria de alterações
- [ ] Compressão de imagens no upload
- [ ] Suporte a múltiplos formatos de imagem (validação)

---

## 📝 Commits e Desenvolvimento

O histórico de commits segue as boas práticas:
- Commits pequenos e focados
- Mensagens descritivas
- Convenção: `tipo(escopo): descrição`
  - Exemplo: `feat(auth): implementar JWT authentication`

---

## 🤝 Suporte e Contato

Para dúvidas ou problemas:
- Revisar logs: `docker-compose logs -f api`
- Verificar health: `curl http://localhost:8080/actuator/health`
- Swagger UI: http://localhost:8080/swagger-ui.html

---

## 📄 Licença

Este projeto foi desenvolvido para processo seletivo e é de propriedade do candidato Lucas Martins (067470).

---

**Desenvolvido com ☕ e ❤️ em Java Spring Boot**
