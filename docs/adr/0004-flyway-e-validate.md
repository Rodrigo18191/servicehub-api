# ADR 0004 — Schema só por migrações Flyway, com ddl-auto=validate

**Problema.** No checkpoint o Hibernate criava as tabelas (`ddl-auto=update`). Isso não versiona o banco,
não cria CHECKs nem `ON DELETE RESTRICT` e pode alterar o schema sem ninguém perceber.

**Decisão.** O schema é criado apenas pelas migrações em `src/main/resources/db/migration` (V1 a V4), e o
Hibernate roda com `ddl-auto=validate`: só confere se as entidades batem com o banco. Migração aplicada
nunca é editada; mudança nova é uma nova versão.

**Consequência.** Se uma entidade mudar sem migração, a aplicação não sobe e o erro diz qual coluna falta.
O volume do Docker mudou de nome (`pgdata`) para começar num banco vazio, sem as tabelas criadas pelo
`ddl-auto=update` do checkpoint.
