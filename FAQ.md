# ❓ Perguntas Frequentes (FAQ)

## 🚀 Execução e Deploy

### P: Como faço para rodar a aplicação?
**R:** Use Docker Compose:
```bash
docker-compose up -d
```
A API estará disponível em `http://localhost:8080`

### P: Posso rodar localmente sem Docker?
**R:** Sim! Mas você precisará:
- Java 17
- Maven 3.8+
- PostgreSQL 15
- MinIO rodando localmente

Então execute:
```bash
mvn clean install
mvn spring-boot:run
```

### P: Como resetar o banco de dados?
**R:** Execute:
```bash
docker-compose down -v
docker-compose up -d
```
Isso remove todos os volumes e reinicia com dados iniciais.

---

## 🔐 Autenticação e Segurança

### P: Quais são as credenciais padrão?
**R:** 
- **Admin**: username: `admin` / password: `admin123`
- **User**: username: `testuser` / password: `user123`

### P: Como renovar um token expirado?
**R:** Use o endpoint de refresh:
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh?refreshToken=<seu-refresh-token>
```

### P: Quanto tempo o token dura?
**R:** 
- **Access Token**: 5 minutos
- **Refresh Token**: 10 minutos
- Configurável em `application.properties`

### P: Posso alterar o secret do JWT?
**R:** Sim, em `application.properties`:
```properties
jwt.secret=seu-novo-secret-muito-longo-256bits
```

---

## 💾 Banco de Dados

### P: Como acessar o PostgreSQL diretamente?
**R:**
```bash
docker exec -it music-api-postgres psql -U musicuser -d musicdb

# Listar tabelas
\dt

# Sair
\q
```

### P: Como ver os dados iniciais?
**R:** Na primeira execução, o Flyway popula automaticamente com:
- 4 artistas: Serj Tankian, Mike Shinoda, Michel Teló, Guns N' Roses
- 13 álbuns
- 2 usuários

### P: Posso modificar os dados iniciais?
**R:** Sim! Edite `src/main/resources/db/migration/V2__insert_initial_data.sql`

---

## 📁 MinIO e Armazenamento

### P: Como acessar o MinIO Console?
**R:** 
- URL: http://localhost:9001
- Username: `minioadmin`
- Password: `minioadmin`

### P: As imagens expiram?
**R:** Sim! Os links pré-assinados expiram em 30 minutos. Quando clica novamente, gera um novo link válido.

### P: Onde os arquivos são armazenados?
**R:** No volume Docker `minio-data`. Persiste entre restarts.

### P: Como deletar todas as imagens?
**R:**
```bash
docker exec -it music-api-minio mc rm -r minio/album-covers
```

---

## 🧪 Testes

### P: Como rodar os testes?
**R:**
```bash
mvn test
```

### P: Posso rodar os testes sem Maven?
**R:** Com Docker:
```bash
docker-compose run --rm api mvn test
```

### P: Por que alguns testes usam H2 ao invés de PostgreSQL?
**R:** H2 é mais rápido para testes unitários. Não requer dependências externas.

---

## 📊 Paginação e Filtros

### P: Qual é o tamanho padrão de página?
**R:** 10 registros. Pode alterar com `?size=50`

### P: Como ordena os resultados?
**R:** Use `sortBy` e `sortDir`:
```bash
# Ascendente
?sortBy=name&sortDir=asc

# Descendente
?sortBy=name&sortDir=desc
```

### P: Quais campos posso ordenar?
**R:** 
- Artistas: `name`, `type`, `createdAt`
- Álbuns: `title`, `releaseYear`, `createdAt`

---

## 🔗 Relacionamentos

### P: Um artista pode ter vários álbuns?
**R:** Sim! E um álbum pode ter vários artistas (colaborações).

### P: Como associar múltiplos artistas a um álbum?
**R:** Ao criar o álbum, passe um array de `artistIds`:
```json
{
  "title": "Collaborations",
  "releaseYear": 2023,
  "artistIds": [1, 2, 3]
}
```

### P: Como remover um artista de um álbum?
**R:** Atualize o álbum sem incluir o ID do artista.

---

## 📸 Upload de Imagens

### P: Quantas imagens posso fazer upload?
**R:** Múltiplas! Use o endpoint POST `/api/v1/albums/{id}/covers`

### P: Quais formatos são suportados?
**R:** Qualquer formato de arquivo. Recomendado: JPEG, PNG, WebP (< 10MB)

### P: Como obter as URLs das imagens?
**R:** Use GET `/api/v1/albums/{id}/covers`

### P: As imagens são redimensionadas?
**R:** Não automaticamente. Recomenda-se fazer no frontend.

---

## ⚡ Rate Limiting

### P: Qual é o limite de requisições?
**R:** 10 requisições por minuto por usuário autenticado.

### P: Que status HTTP indica limite excedido?
**R:** `429 Too Many Requests`

### P: Como resetar o limite?
**R:** Aguarde 1 minuto ou reinicie a aplicação.

### P: Posso alterar o limite?
**R:** Sim, em `application.properties`:
```properties
rate.limit.capacity=10
rate.limit.refill-tokens=10
rate.limit.refill-duration-minutes=1
```

---

## 🔔 WebSocket

### P: Como me conectar ao WebSocket?
**R:** Use SockJS + STOMP:
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);
stompClient.connect({}, () => {
  stompClient.subscribe('/topic/albums', (msg) => {
    console.log('Novo álbum:', JSON.parse(msg.body));
  });
});
```

### P: O WebSocket requer autenticação?
**R:** Não. É aberto por padrão (pode ser protegido futuramente).

### P: Recebo notificações quando crio um álbum?
**R:** Sim! Qualquer cliente conectado recebe a notificação em tempo real.

---

## 🌍 Regionais

### P: De onde vêm os dados de regionais?
**R:** De um endpoint externo: `https://integrador-argus-api.geia.vip/v1/regionais`

### P: Com que frequência é sincronizado?
**R:** A cada 6 horas (configurável via cron em `application.properties`)

### P: Como sincronizar manualmente?
**R:**
```bash
curl -X POST http://localhost:8080/api/v1/regionais/sync \
  -H "Authorization: Bearer <token>"
```

### P: O que acontece se um regional é removido da API externa?
**R:** Ele é marcado como inativo (`ativo = false`), não deletado.

---

## 🏥 Health Checks

### P: Como verificar se a API está saudável?
**R:**
```bash
curl http://localhost:8080/actuator/health
```

### P: Qual é a diferença entre Liveness e Readiness?
**R:**
- **Liveness**: A aplicação está viva (rodando)?
- **Readiness**: A aplicação está pronta para receber requisições?

---

## 🐛 Troubleshooting

### P: "Connection refused" ao executar docker-compose
**R:** Verifique:
1. Docker está rodando?
2. Porta 5432 (PostgreSQL) está livre?
3. Porta 9000 (MinIO) está livre?

### P: "Flyway migration failed"
**R:** Possíveis causas:
1. PostgreSQL não iniciou
2. Migrations duplicadas
3. Erro na sintaxe SQL

Solução: `docker-compose down -v && docker-compose up -d`

### P: Erro 401 ao fazer requisição
**R:** O token JWT expirou. Faça login novamente.

### P: Erro 403 ao criar/atualizar
**R:** Você não tem permissão. Verifique:
1. Se está autenticado
2. Se o token é válido
3. Se tem role ADMIN

### P: MinIO: "bucket not found"
**R:** Execute:
```bash
docker exec -it music-api-minio mc mb minio/album-covers
```

---

## 📈 Melhorias Futuras

### P: Quando vocês adicionam autenticação OAuth2?
**R:** Não está no escopo inicial, mas é uma possível melhoria.

### P: Quando vocês adicionam cache Redis?
**R:** Listado no backlog de melhorias futuras.

### P: Posso adicionar novos campos às entidades?
**R:** Sim! Crie uma nova migration Flyway.

---

## 🎓 Conceitos e Boas Práticas

### P: Por que usar DTOs?
**R:** Isolar a camada de apresentação do modelo de domínio, segurança.

### P: Por que usar Flyway?
**R:** Versionamento do schema, rastreabilidade, CI/CD.

### P: Por que Spring Boot?
**R:** Frameworks opinionado, comunidade ativa, fácil de começar.

### P: Por que PostgreSQL?
**R:** Relacional robusto, JSON support, open source.

---

## 📞 Suporte

Se tiver dúvidas não cobertas aqui, abra uma issue ou consulte a documentação Swagger:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **README**: README.md
- **Estrutura**: STRUCTURE.md

---

**Última atualização**: Janeiro de 2026 | **Versão**: 1.0.0
