# Diagnóstico — Checkpoint × Mapa de Construção (etapa 1)

Comparação entre a API do checkpoint (CRUD de Serviço em `/api/servicos`) e o Mapa de Construção v1.2.

## O que já atendia
- Arquitetura em camadas (Controller → Service → Repository), DTOs em vez de entidades na resposta.
- Bean Validation com `@Valid` e resposta 400 com a lista de campos.
- `@RestControllerAdvice` centralizando os erros.
- `201 Created` com header `Location` e `204 No Content` na exclusão.
- Swagger com exemplos; credenciais do banco fora do código (`.env`).
- Testes unitários do service com Mockito.

## O que faltava
| Item do Mapa | Situação no checkpoint |
|---|---|
| Prefixo `/api/v1` e `GET /info` | não existia |
| Usuários, papéis, cadastro/login com JWT, BCrypt | não existia (sem Spring Security) |
| Ordens de serviço com máquina de estados | não existia |
| Avaliações | não existia |
| Erros em ProblemDetail (RFC 9457) | formato próprio (`ErrorResponse`) |
| Paginação nas listagens | lista simples |
| Flyway + `ddl-auto=validate` | `ddl-auto=update` |
| CORS para `http://localhost:5173`, header `X-Request-Id` | não existia |
| Dockerfile e compose subindo a API na porta 8090 | compose só com o banco, exigia `.env` |
| Pipeline no GitHub Actions | não existia |

## O que contrariava
- **Nome de serviço único**: o checkpoint recusava dois serviços com o mesmo nome (409). O Mapa não tem essa
  regra; dois prestadores podem oferecer "Instalação elétrica". A regra foi removida.
- **Exclusão física**: o `DELETE` apagava a linha. O Mapa pede exclusão lógica (`is_active = false`).
- **Campos em português** (`nome`, `preco`, `categoria` livre): o contrato usa `title`, `price` e o enum `category`.
- **Campo `duracaoMinutos`**: não existe no schema do Mapa; foi retirado.

## Plano seguido
1. Banco: migrações V1–V4 com o schema da seção 3; entidades validando com `ddl-auto=validate`.
2. Contrato: `/api/v1`, DTOs do Mapa, paginação, ProblemDetail, `X-Request-Id`.
3. Segurança: BCrypt, JWT HS256, `/auth/me`, papéis, regras de dono, CORS, admin inicial por variável de ambiente.
4. Domínio: ordens (máquina de estados), avaliações, exclusão lógica (RN10–RN12).
5. Testes: um ou mais testes unitários por regra RN01–RN13.
6. Ambiente: Dockerfile multi-stage, compose com healthcheck na porta 8090, GitHub Actions.
