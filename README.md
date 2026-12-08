# ServiceHub API

API REST do **ServiceHub**: prestadores publicam serviços, clientes contratam (ordens de serviço),
o prestador aceita, executa e conclui, e quem contratou avalia. Construída com Spring Boot seguindo o
Mapa de Construção da disciplina.

**Aluno:** Rodrigo Henrique Toniolli Oliveira
**Disciplina:** Desenvolvimento Backend com Java (APIs e Web Services)

## Como rodar (Docker)

Pré-requisito: Docker Desktop aberto.

```bash
docker compose up -d --build
```

Sobe o PostgreSQL e a API em **http://localhost:8090**. Não precisa de `.env`: o `docker-compose.yml` tem
valores padrão de desenvolvimento. Os dados ficam no volume `pgdata` e persistem após
`docker compose down` / `up`.

| O quê | Onde |
|---|---|
| API no ar | http://localhost:8090/api/v1/info |
| Swagger UI | http://localhost:8090/docs |
| OpenAPI (JSON) | http://localhost:8090/api-docs |
| Health (Docker) | http://localhost:8090/actuator/health |

Um ADMIN é criado no primeiro startup (`admin@servicehub.local` / `Admin12345` no ambiente de desenvolvimento).

Para parar: `docker compose down` (os dados continuam). Para apagar o banco: `docker compose down -v`.

## Como rodar fora do Docker (IDE)

1. Suba só o banco: `docker compose up -d postgres`
2. Copie `.env.example` para `.env` e ajuste (o `.env` está no `.gitignore`).
3. Rode `ServicehubApiApplication` na IDE, ou `./mvnw spring-boot:run` (`mvnw.cmd` no Windows).

## Variáveis de ambiente

| Variável | Uso | Padrão no compose |
|---|---|---|
| `DB_URL` | URL JDBC do PostgreSQL | `jdbc:postgresql://postgres:5432/servicehub` |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciais do banco | `servicehub` / `servicehub` |
| `JWT_SECRET` | Segredo do JWT (mínimo 32 bytes; sem ele a API não sobe) | segredo de desenvolvimento |
| `CORS_ALLOWED_ORIGINS` | Origens liberadas, separadas por vírgula | `http://localhost:5173` |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Admin criado no startup | `admin@servicehub.local` / `Admin12345` |

Os padrões do compose são só para desenvolvimento. Em produção, defina valores próprios.

## Arquitetura

```
Cliente (Swagger / bancada / Postman)
      │  HTTP + JSON, Authorization: Bearer <JWT>
      ▼
Spring Security  → JWT, papéis, CORS; 401/403 em ProblemDetail
Controller       → rotas /api/v1, @Valid, status HTTP
Service          → regras de negócio RN01–RN13, dono do recurso, máquina de estados
Repository       → Spring Data JPA (Specifications para filtros)
PostgreSQL       → schema criado pelo Flyway (V1–V4), ddl-auto=validate
```

```
src/main/java/br/com/servicehub
├── config/       OpenApiConfig, RequestIdFilter (X-Request-Id)
├── controller/   Auth, Usuario, Servico, OrdemServico, Avaliacao, Info
├── dto/          records de entrada e saída (nunca entidades na resposta)
├── exception/    GlobalExceptionHandler (ProblemDetail) e exceções de domínio
├── model/        Usuario, Servico, OrdemServico, Avaliacao, StatusOrdem (máquina de estados)
├── repository/   repositórios JPA e filtros (Specification)
├── security/     SecurityConfig, TokenService, ConversorTokenUsuario, AdminInicial
└── service/      regras de negócio
```

## Endpoints (`/api/v1`)

| Método | Rota | Acesso |
|---|---|---|
| GET | `/info` | público |
| POST | `/auth/register` · `/auth/login` | público |
| GET | `/auth/me` | autenticado |
| GET | `/users` | ADMIN |
| GET · PUT | `/users/{id}` | o próprio ou ADMIN |
| DELETE · PATCH `/role` · PATCH `/active` | `/users/{id}` | ADMIN |
| GET | `/services` · `/services/{id}` · `/services/{id}/reviews` | público |
| POST | `/services` | PROVIDER |
| PUT · DELETE | `/services/{id}` | dono ou ADMIN |
| POST | `/service-requests` | CLIENT ou PROVIDER |
| GET | `/service-requests` · `/service-requests/{id}` | participantes ou ADMIN |
| PATCH | `/service-requests/{id}/status` | conforme a máquina de estados |
| POST | `/service-requests/{id}/reviews` | quem abriu a ordem |
| GET | `/reviews/{id}` | público |

Ciclo da ordem: `PENDING → ACCEPTED → IN_PROGRESS → COMPLETED` (prestador); `CANCELLED` a partir de
`PENDING` ou `ACCEPTED` (cliente ou prestador). Qualquer outra transição responde 409 `invalid-transition`.

Erros sempre em `application/problem+json` (RFC 9457), com `type` `urn:servicehub:problem:...`.

O arquivo `api-requests.http` tem o fluxo completo pronto para rodar no IntelliJ ou no VS Code (REST Client).

## Testes

```bash
./mvnw test        # mvnw.cmd test no Windows
```

Testes unitários das regras de negócio (JUnit 5 + Mockito), com o código da regra no `@DisplayName`
(RN01–RN13). Não precisam de banco. O GitHub Actions roda `mvn verify` a cada push.

## Documentação do projeto

- `docs/diagnostico.md`: comparação entre o checkpoint e o Mapa (etapa 1).
- `docs/adr/`: decisões técnicas (problema → decisão → consequência).
