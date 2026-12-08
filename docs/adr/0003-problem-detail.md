# ADR 0003 — Erros no formato ProblemDetail (RFC 9457), inclusive 401 e 403

**Problema.** O checkpoint tinha um formato de erro próprio. Além disso, os erros 401/403 do Spring Security
acontecem nos filtros, antes do controller, e por padrão saem num formato diferente do resto da API.

**Decisão.** O `GlobalExceptionHandler` devolve `ProblemDetail` com `Content-Type: application/problem+json`
e os campos `type` (`urn:servicehub:problem:...`), `title`, `status`, `detail`, `instance` e `timestamp`.
O `ErrosSegurancaHandler` (entry point e access denied handler) repassa as exceções do Security para o mesmo
`HandlerExceptionResolver`, então 401 e 403 passam pelo mesmo handler.

**Consequência.** Um único lugar define o formato de todos os erros, e o cliente identifica o problema pelo
`type` sem depender do texto. Erros inesperados viram 500 com detail genérico; o erro real fica só no log,
junto com o `X-Request-Id`.
