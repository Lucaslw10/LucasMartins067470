# Branching Strategy

Este documento descreve a estratégia de branching utilizada no projeto.

## Git Flow Simplified

```
                     ┌─── feature/nova-feature
                     │
                     └─→ develop (staging)
                          ├─→ git merge
                          ├─→ GitHub Actions: build, test, deploy staging
                          │
                          └─→ main (production)
                               ├─→ git merge
                               ├─→ GitHub Actions: build, test, deploy prod
                               └─→ Tag release
```

## Tipos de Branches

### 🔀 `main` - Produção
- **Propósito:** Código em produção
- **Política:** Apenas merges de `develop` via Pull Request
- **Tag:** Versão semântica (ex: v1.0.0)
- **Deploy:** Automático para produção (requer aprovação)

### 🔄 `develop` - Staging
- **Propósito:** Código preparado para produção
- **Política:** Apenas merges de `feature/*` via Pull Request
- **Deploy:** Automático para staging

### ✨ `feature/*` - Features
- **Padrão:** `feature/nome-descritivo`
- **Base:** Criar a partir de `develop`
- **Exemplos:**
  - `feature/user-authentication`
  - `feature/cache-redis`
  - `feature/prometheus-metrics`
- **Delete:** Após merge em `develop`

### 🐛 `bugfix/*` - Correções
- **Padrão:** `bugfix/descricao-do-bug`
- **Base:** Criar a partir de `develop`
- **Exemplos:**
  - `bugfix/auth-token-expiration`
  - `bugfix/cache-invalidation`
- **Delete:** Após merge em `develop`

### 🔒 `hotfix/*` - Correções Urgentes
- **Padrão:** `hotfix/descricao`
- **Base:** Criar a partir de `main`
- **Urgência:** Correção imediata em produção
- **Merge:** Volta para `main` E `develop`
- **Delete:** Após merge
- **Exemplo:**
  ```bash
  git checkout -b hotfix/security-patch main
  # ... correção ...
  git merge hotfix/security-patch main
  git merge hotfix/security-patch develop
  ```

## Workflow Típico

### ✨ Nova Feature

```bash
# 1. Atualize local
git checkout develop
git pull origin develop

# 2. Crie branch de feature
git checkout -b feature/nova-feature

# 3. Desenvolva e faça commits
git add .
git commit -m "feat: descrição da feature"

# 4. Envie para GitHub
git push origin feature/nova-feature

# 5. Abra Pull Request no GitHub
# - Compare: develop ← feature/nova-feature
# - Descreva mudanças
# - Aguarde CI/CD passar

# 6. Review e merge
# GitHub Actions validará:
# - Build ✅
# - Testes ✅
# - Qualidade de código ✅

# 7. Delete branch local
git branch -d feature/nova-feature
git push origin --delete feature/nova-feature
```

### 🐛 Correção de Bug

```bash
# Similar a feature, mas:
git checkout -b bugfix/nome-bug develop

# ... fix ...

# Commit com prefixo fix:
git commit -m "fix: corrigir comportamento xyz"

# PR e merge como feature
```

### 🔥 Hotfix Urgente

```bash
# Crie a partir de main
git checkout -b hotfix/urgencia main

# ... correção ...
git commit -m "hotfix: descrição urgente"

# 1. Merge em main
git checkout main
git merge hotfix/urgencia

# 2. Merge em develop (importante!)
git checkout develop
git merge hotfix/urgencia

# 3. Delete
git branch -d hotfix/urgencia
```

## Convenção de Commits

Seguimos [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

```
<tipo>(<escopo>): <descrição>

<corpo>

<rodapé>
```

### Tipos
- `feat`: Nova feature
- `fix`: Correção de bug
- `hotfix`: Correção urgente
- `refactor`: Refatoração sem mudança funcional
- `perf`: Melhoria de performance
- `test`: Adiciona testes
- `docs`: Adiciona documentação
- `ci`: Alterações CI/CD
- `chore`: Tarefas gerais

### Exemplos

```bash
# Nova feature
git commit -m "feat(artist): adicionar filtro por tipo"

# Bug fix
git commit -m "fix(auth): corrigir expiração de token"

# Refactoring
git commit -m "refactor(cache): simplificar lógica de hit/miss"

# Com corpo
git commit -m "feat(album): suportar múltiplos artistas

- Atualizar schema de banco de dados
- Adicionar testes de N:N relationship
- Atualizar documentação API"
```

## Pull Request Checklist

Antes de abrir PR, verifique:

- ✅ Branch atualizado com `develop`
- ✅ Testes locais passando: `mvn clean test`
- ✅ Build local: `mvn clean package`
- ✅ Código formatado
- ✅ Sem conflitos de merge
- ✅ Descrição clara em português

### Template PR (GitHub)

```markdown
## 📝 Descrição
Breve descrição do que foi mudado e por quê.

## 🔗 Relacionado
Fecha #123

## ✅ Checklist
- [ ] Testes adicionados
- [ ] Documentação atualizada
- [ ] Não há breaking changes
- [ ] Build local passou

## 📸 Screenshots (se aplicável)
Imagens da interface alterada
```

## Política de Merge

### Antes de Mergear
1. ✅ CI/CD passou completamente
2. ✅ Pelo menos 1 aprovação (em produção: 2)
3. ✅ Sem conflitos com base
4. ✅ Branch atualizado

### Opções de Merge
- **Squash and Merge:** Para features pequenas (1 commit)
- **Create a Merge Commit:** Para features grandes (múltiplos commits)
- **Rebase and Merge:** Preferível para manter histórico limpo

## Release Process

### Preparar Release

```bash
# 1. Crie branch de release
git checkout -b release/1.2.0 develop

# 2. Atualize versão
# - pom.xml: <version>1.2.0</version>
# - README.md: versão

# 3. Commit
git commit -m "chore: preparar release 1.2.0"

# 4. Merge em main
git checkout main
git merge release/1.2.0

# 5. Tag
git tag -a v1.2.0 -m "Release versão 1.2.0"

# 6. Merge em develop
git checkout develop
git merge release/1.2.0

# 7. Delete
git branch -d release/1.2.0

# 8. Push
git push origin main develop --tags
```

## Protected Branches

Configurações recomendadas no GitHub:

### `main`
- ✅ Require pull request reviews before merging
- ✅ Require status checks to pass before merging
- ✅ Require branches to be up to date before merging
- ✅ Require conversation resolution before merging
- ❌ Allow force pushes

### `develop`
- ✅ Require status checks to pass before merging
- ✅ Require branches to be up to date before merging
- ❌ Require pull request reviews (mais rápido)
- ❌ Allow force pushes

---

**Referências:**
- [Git Flow Cheatsheet](https://danielkummer.github.io/git-flow-cheatsheet/index.pt_BR.html)
- [Conventional Commits](https://www.conventionalcommits.org)
- [GitHub Flow Guide](https://guides.github.com/introduction/flow/)

