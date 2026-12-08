# ADR 0002 — JWT emitido e validado pelo próprio Spring Security

**Problema.** A API precisa de autenticação stateless (sem sessão) com papéis, e o token de um usuário
desativado tem que parar de valer na hora (RN11), mesmo antes de expirar.

**Decisão.** Usar o suporte nativo do Spring Security (`spring-boot-starter-oauth2-resource-server`, Nimbus):
`NimbusJwtEncoder` assina com HS256 no login e `NimbusJwtDecoder` valida assinatura e expiração em cada
requisição. O segredo vem de `JWT_SECRET` (mínimo 32 bytes; sem ele a aplicação não sobe). Um conversor
(`ConversorTokenUsuario`) consulta o usuário no banco a cada requisição: se estiver inativo, responde 401.

**Consequência.** Nenhuma biblioteca de JWT de terceiros e nenhum filtro escrito à mão. O custo é uma consulta
por id (chave primária) por requisição, que é barata; em troca, desativação e troca de papel valem na hora.
