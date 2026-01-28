# 📁 Estrutura Completa do Projeto Music API

```
LucasMartins067470/
│
├── 📄 README.md                              # Documentação principal
├── 📄 pom.xml                                # Dependências Maven
├── 📄 Dockerfile                             # Imagem Docker da aplicação
├── 📄 docker-compose.yml                     # Orquestração de containers
├── 📄 .gitignore                             # Arquivos ignorados pelo Git
├── 📄 .env.example                           # Exemplo de variáveis de ambiente
├── 📄 test-api.sh                            # Script de teste (Linux/Mac)
├── 📄 test-api.ps1                           # Script de teste (Windows)
├── 📄 Music-API.postman_collection.json      # Coleção Postman
├── 📄 websocket-demo.html                    # Demo WebSocket
│
├── 📂 src/
│   ├── 📂 main/
│   │   ├── 📂 java/com/musicapi/
│   │   │   │
│   │   │   ├── 📄 MusicApiApplication.java  # Classe principal Spring Boot
│   │   │   │
│   │   │   ├── 📂 config/                   # Configurações
│   │   │   │   ├── OpenApiConfig.java       # Swagger/OpenAPI
│   │   │   │   ├── SecurityConfig.java      # Spring Security + JWT
│   │   │   │   ├── WebSocketConfig.java     # STOMP WebSocket
│   │   │   │   └── RateLimitService.java    # Bucket4j Rate Limiting
│   │   │   │
│   │   │   ├── 📂 controller/               # Controladores REST
│   │   │   │   ├── AuthController.java      # Login, Register, Refresh
│   │   │   │   ├── ArtistController.java    # CRUD Artistas
│   │   │   │   ├── AlbumController.java     # CRUD Álbuns + Upload
│   │   │   │   └── RegionalController.java  # Regionais
│   │   │   │
│   │   │   ├── 📂 dto/                      # Data Transfer Objects
│   │   │   │   ├── ArtistDTO.java           # DTO de Artista
│   │   │   │   ├── AlbumDTO.java            # DTO de Álbum
│   │   │   │   ├── LoginRequest.java        # Requisição de login
│   │   │   │   ├── RegisterRequest.java     # Requisição de registro
│   │   │   │   ├── AuthResponse.java        # Resposta de autenticação
│   │   │   │   └── RegionalDTO.java         # DTO de Regional
│   │   │   │
│   │   │   ├── 📂 entity/                   # Entidades JPA
│   │   │   │   ├── Artist.java              # Entidade Artista
│   │   │   │   ├── Album.java               # Entidade Álbum
│   │   │   │   ├── AlbumCover.java          # Entidade Capa de Álbum
│   │   │   │   ├── User.java                # Entidade Usuário
│   │   │   │   └── Regional.java            # Entidade Regional
│   │   │   │
│   │   │   ├── 📂 filter/                   # Filtros HTTP
│   │   │   │   └── RateLimitFilter.java     # Filtro de Rate Limiting
│   │   │   │
│   │   │   ├── 📂 repository/               # Repositórios JPA
│   │   │   │   ├── ArtistRepository.java    # Repo Artistas
│   │   │   │   ├── AlbumRepository.java     # Repo Álbuns
│   │   │   │   ├── AlbumCoverRepository.java # Repo Capas
│   │   │   │   ├── UserRepository.java      # Repo Usuários
│   │   │   │   └── RegionalRepository.java  # Repo Regionais
│   │   │   │
│   │   │   ├── 📂 security/                 # Segurança JWT
│   │   │   │   ├── JwtTokenUtil.java        # Geração/Validação JWT
│   │   │   │   ├── JwtAuthenticationFilter.java # Filtro JWT
│   │   │   │   └── CustomUserDetailsService.java # UserDetails
│   │   │   │
│   │   │   └── 📂 service/                  # Lógica de negócio
│   │   │       ├── ArtistService.java       # Service Artistas
│   │   │       ├── AlbumService.java        # Service Álbuns
│   │   │       ├── AlbumCoverService.java   # Service Capas
│   │   │       ├── AuthService.java         # Service Autenticação
│   │   │       ├── MinioService.java        # Service MinIO/S3
│   │   │       └── RegionalService.java     # Service Regionais + Sync
│   │   │
│   │   └── 📂 resources/
│   │       ├── application.properties       # Configurações da aplicação
│   │       └── 📂 db/migration/             # Flyway Migrations
│   │           ├── V1__create_tables.sql    # Criação do schema
│   │           └── V2__insert_initial_data.sql # Dados iniciais
│   │
│   └── 📂 test/
│       ├── 📂 java/com/musicapi/
│       │   ├── 📂 service/
│       │   │   ├── ArtistServiceTest.java   # Testes Service Artistas
│       │   │   └── AlbumServiceTest.java    # Testes Service Álbuns
│       │   └── 📂 controller/
│       │       └── ArtistControllerTest.java # Testes Controller
│       └── 📂 resources/
│           └── application.properties       # Config de testes
│
└── 📂 target/                                # Build artifacts (gerado)
    └── music-api-1.0.0.jar                  # JAR compilado

```

## 🎯 Principais Componentes

### 1. **Controllers** (Camada de Apresentação)
- Recebem requisições HTTP
- Validam DTOs
- Retornam respostas padronizadas
- Documentados com OpenAPI annotations

### 2. **Services** (Camada de Negócio)
- Implementam regras de negócio
- Orquestram operações entre repositórios
- Gerenciam transações
- Convertem entre Entity e DTO

### 3. **Repositories** (Camada de Dados)
- Abstraem acesso ao banco de dados
- Queries customizadas com JPQL
- Paginação e ordenação

### 4. **Entities** (Modelo de Domínio)
- Mapeamento JPA
- Relacionamentos (1:N, N:N)
- Auditoria automática (created_at, updated_at)

### 5. **Security** (Segurança)
- Autenticação JWT stateless
- Filtros de segurança
- Password encoding (BCrypt)
- CORS configuration

### 6. **Config** (Configuração)
- Beans do Spring
- Swagger/OpenAPI
- WebSocket STOMP
- Rate Limiting

## 📊 Fluxo de Requisição

```
HTTP Request
    ↓
CORS Filter
    ↓
JWT Authentication Filter
    ↓
Rate Limit Filter
    ↓
Controller (validação DTO)
    ↓
Service (lógica de negócio)
    ↓
Repository (acesso a dados)
    ↓
Database
    ↓
Repository
    ↓
Service (conversão Entity → DTO)
    ↓
Controller
    ↓
HTTP Response
```

## 🗄️ Schema do Banco de Dados

```
┌──────────────┐         ┌──────────────────┐         ┌──────────────┐
│   ARTISTS    │         │  ALBUM_ARTISTS   │         │    ALBUMS    │
├──────────────┤         ├──────────────────┤         ├──────────────┤
│ id (PK)      │◄───────┤ artist_id (FK)   │         │ id (PK)      │
│ name         │         │ album_id (FK)    ├────────►│ title        │
│ type         │         └──────────────────┘         │ release_year │
│ created_at   │                                      │ created_at   │
│ updated_at   │                                      │ updated_at   │
└──────────────┘                                      └──────┬───────┘
                                                             │
                                                             │ 1:N
                                                             │
                                                      ┌──────▼───────┐
                                                      │ ALBUM_COVERS │
                                                      ├──────────────┤
                                                      │ id (PK)      │
                                                      │ album_id (FK)│
                                                      │ file_name    │
                                                      │ object_key   │
                                                      │ uploaded_at  │
                                                      └──────────────┘

┌──────────────┐                 ┌──────────────┐
│    USERS     │                 │   REGIONAL   │
├──────────────┤                 ├──────────────┤
│ id (PK)      │                 │ id (PK)      │
│ username     │                 │ nome         │
│ password     │                 │ ativo        │
│ email        │                 │ created_at   │
│ role         │                 │ updated_at   │
│ created_at   │                 └──────────────┘
└──────────────┘
```

## 🔐 Fluxo de Autenticação JWT

```
1. POST /api/v1/auth/login
   ├── Username + Password
   └── AuthenticationManager valida
       ├── UserDetailsService carrega usuário
       └── PasswordEncoder compara senhas
           └── JWT gerado (5min) + Refresh Token (10min)

2. Requisição autenticada
   ├── Header: Authorization: Bearer <token>
   └── JwtAuthenticationFilter
       ├── Extrai token
       ├── Valida assinatura
       ├── Verifica expiração
       └── Seta SecurityContext

3. POST /api/v1/auth/refresh
   ├── Refresh Token
   └── Gera novo Access Token
```

## 🚀 Pontos de Extensão

### Adicionar novo endpoint:
1. Criar DTO em `dto/`
2. Criar métodos no Service
3. Criar endpoints no Controller
4. Atualizar testes

### Adicionar nova entidade:
1. Criar Entity em `entity/`
2. Criar Repository em `repository/`
3. Adicionar migration em `db/migration/`
4. Atualizar Service e Controller

### Adicionar validação customizada:
1. Criar annotation em `validation/`
2. Criar validator
3. Aplicar no DTO

## 📚 Documentação Adicional

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs
- **Health Check**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics

## 🛠️ Ferramentas de Desenvolvimento

- **IDE Recomendada**: IntelliJ IDEA / VS Code
- **Java**: JDK 17+
- **Build**: Maven 3.8+
- **Database Client**: DBeaver / pgAdmin
- **API Client**: Postman / Insomnia
- **Docker**: Docker Desktop

---

**Nota**: Este projeto segue as melhores práticas de Clean Architecture, SOLID principles e padrões REST.
