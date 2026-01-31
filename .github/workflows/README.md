# GitHub Workflows Documentation

## CI/CD Pipeline Overview

Este documento descreve o pipeline de CI/CD implementado para a Music API.

### 🔄 Workflows Automáticos

#### 1. **Build and Test** (`build` job)
Executado em:
- ✅ Push em `main`, `develop`, ou branch `feature/**`
- ✅ Pull Requests para `main` ou `develop`

**O que faz:**
1. Instancia serviços (PostgreSQL, Redis, MinIO)
2. Faz checkout do código
3. Configura Java 17
4. Executa todos os testes (mvn test)
5. Constrói a aplicação (mvn clean package)
6. Faz upload de artefatos de teste

**Tempo estimado:** 5-10 minutos

#### 2. **Code Quality Analysis** (`code-quality` job)
Executado após sucesso de `build`

**O que faz:**
1. Análise SonarQube/SonarCloud
2. Verifica bugs, vulnerabilidades, code smells
3. Gera relatório de cobertura de testes
4. Rejeita PRs se não atingir qualidade mínima

**Requisitos:**
- `SONAR_TOKEN`: Token de autenticação SonarCloud
- `SONAR_ORGANIZATION`: Organização no SonarCloud
- `SONAR_PROJECT_KEY`: Chave do projeto

#### 3. **Docker Build** (`docker-build` job)
Executado após sucesso de `build` e apenas em push

**O que faz:**
1. Constrói imagem Docker
2. Faz push para Docker Hub (se `main`)
3. Faz push para GitHub Container Registry
4. Usa cache para acelerar builds

**Tags geradas:**
- `latest` (apenas de main)
- `develop` (de develop)
- Versão git (semantic versioning)
- Hash do commit

#### 4. **Integration Tests** (`integration-tests` job)
Testes de integração com Testcontainers

**O que faz:**
1. Executa testes de integração (mvn verify)
2. Valida comportamento com componentes reais
3. Faz upload de relatórios

#### 5. **Security Scan** (`security-scan` job)
Verificação de vulnerabilidades com Trivy

**O que faz:**
1. Escaneia sistema de arquivos por vulnerabilidades
2. Gera relatório SARIF
3. Integra com GitHub Security tab

#### 6. **Deploy to Staging** (`deploy-staging` job)
Executado apenas em push para `develop`

**O que faz:**
1. Valida pipeline anterior
2. Executa script de deploy para staging
3. Requer secrets: `STAGING_DEPLOY_KEY`, `STAGING_DEPLOY_HOST`

#### 7. **Deploy to Production** (`deploy-production` job)
Executado apenas em push para `main`

**O que faz:**
1. Valida todo pipeline
2. Requer aprovação via GitHub Environment
3. Executa script de deploy para produção
4. Requer secrets: `PROD_DEPLOY_KEY`, `PROD_DEPLOY_HOST`

### 🔐 Secrets Necessários

Para GitHub Actions funcionar, configure os seguintes secrets:

**GitHub Container Registry:**
- `GITHUB_TOKEN`: Token automático (fornecido pelo GitHub)

**Docker Hub (opcional):**
- `DOCKER_USERNAME`: Seu usuário Docker Hub
- `DOCKER_PASSWORD`: Seu token Docker Hub

**SonarCloud (código de qualidade):**
- `SONAR_TOKEN`: Token do SonarCloud
- `SONAR_ORGANIZATION`: Sua organização
- `SONAR_PROJECT_KEY`: Chave do projeto

**Staging Deployment:**
- `STAGING_DEPLOY_KEY`: Chave SSH privada
- `STAGING_DEPLOY_HOST`: Host do servidor

**Production Deployment:**
- `PROD_DEPLOY_KEY`: Chave SSH privada
- `PROD_DEPLOY_HOST`: Host do servidor

### 📋 Como Configurar

#### 1. Adicione Secrets ao GitHub
```bash
# No repositório GitHub:
Settings → Secrets and variables → Actions → New repository secret
```

#### 2. Configure SonarCloud (opcional)
```bash
# Acesse https://sonarcloud.io
# Crie organização e projeto
# Copie tokens para secrets
```

#### 3. Configure Docker Hub (opcional)
```bash
# Se quiser fazer push automático para Docker Hub
# Adicione credenciais nos secrets
```

#### 4. Configure Deploy Scripts
```bash
# No servidor de staging:
mkdir -p /opt/music-api/staging
cd /opt/music-api/staging
docker-compose.yml (configure com seu ambiente)

# No servidor de produção:
mkdir -p /opt/music-api/production
cd /opt/music-api/production
docker-compose.yml (com backup/persistência)
```

### 🚀 Fluxo de Deployment

#### Feature Branch
```
feature/nova-feature
    ↓
Push → GitHub Actions
    ↓
[Build + Test] ✅ → [Code Quality] ✅ → Pronto para PR
    ↓
Merge para develop
```

#### Staging Deploy
```
git push origin develop
    ↓
[Build] ✅ → [CodeQuality] ✅ → [Docker] ✅ → [Integration] ✅
    ↓
[Deploy Staging] ✅
    ↓
http://staging.musicapi.local:8080/swagger-ui.html
```

#### Production Deploy
```
git push origin main
    ↓
[Build] ✅ → [CodeQuality] ✅ → [Docker] ✅ → [Integration] ✅
    ↓
[Deploy Production] (requer aprovação)
    ↓
http://api.musicapi.com/swagger-ui.html
```

### 📊 Monitoramento

#### GitHub Actions Dashboard
- URL: https://github.com/seu-usuario/seu-repo/actions
- Veja status de todos os workflows

#### SonarCloud Dashboard
- URL: https://sonarcloud.io/project/overview?id=seu-project-key
- Métricas de qualidade em tempo real

#### Docker Hub
- URL: https://hub.docker.com/r/seu-usuario/music-api
- Histórico de builds

### 🔍 Troubleshooting

#### Build Falha em Testes
```bash
# Verifique logs no GitHub Actions
# Local: mvn clean test
# Verifique se serviços (PostgreSQL, Redis) estão rodando
```

#### Docker Build Falha
```bash
# Verifique Dockerfile: docker build -t music-api .
# Verifique credenciais Docker Hub
# Verifique permissões do token
```

#### Deploy Falha
```bash
# SSH key não acessível: verifique secrets
# Host indisponível: teste conexão SSH
# Espaço em disco: limpe container antigos
```

### 📚 Referências

- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [SonarCloud Setup](https://docs.sonarcloud.io)
- [Docker Build Action](https://github.com/docker/build-push-action)
- [Trivy Security Scanner](https://github.com/aquasecurity/trivy-action)

---

**Último update:** 31/01/2026
**Versão:** 1.0.0
