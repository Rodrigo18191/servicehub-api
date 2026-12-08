# ADR 0001 — Exclusão lógica de usuários e serviços

**Problema.** Ordens e avaliações apontam para usuários e serviços. Apagar um prestador apagaria (ou deixaria
órfão) o histórico de outras pessoas: o cliente perderia a ordem que contratou e a avaliação que escreveu.

**Decisão.** "Excluir" usuário ou serviço marca `is_active = false`. Todas as FKs usam `ON DELETE RESTRICT`,
então o banco recusa um `DELETE` físico que deixaria registros órfãos. Usuário ou serviço com ordem
`PENDING`, `ACCEPTED` ou `IN_PROGRESS` não pode ser desativado (409, RN10).

**Consequência.** Toda consulta pública precisa filtrar `active = true` (listagem de serviços, RN12), e serviço
inativo responde 404 ao público. Em troca, o histórico fica íntegro e a desativação pode ser desfeita.
