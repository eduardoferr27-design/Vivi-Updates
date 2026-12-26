# VIVI v01 — R22: autenticação estritamente ativa

## Achado
A autenticação R21 rejeitava explicitamente `status: "pending"`, mas aceitava qualquer outro valor de status quando `ativo` era verdadeiro. Isso deixava estados desconhecidos ou registros antigos sem status fora da regra fail-closed.

## Correção
- A autenticação agora exige simultaneamente `ativo === true`, `device_id` presente e `status === "active"`.
- Credenciais pendentes, sem status, nulas ou com status desconhecido são rejeitadas com HTTP 401.
- Worker de produção, cópia `worker.mjs` e Worker embarcado no projeto Android sincronizados.
- Adicionado teste de regressão cobrindo status pendente, ausente, nulo, desconhecido e ativo.

## Testes executados
- `node --check servidor-vivi/worker.js`: aprovado.
- `node --check worker.mjs`: aprovado.
- Testes Node do Worker: 22 aprovados, zero falhas.
- Testes Python de contrato Android: 7 aprovados, zero falhas.
- Total: 29 aprovados, zero falhas.

## Limitações
- Testes Android são verificações estáticas; não substituem compilação e teste em aparelho.
- Android SDK/Gradle não está disponível neste ambiente; nenhum APK foi compilado.
- Worker não foi publicado nem testado no Cloudflare em produção.
- R21 e R9 original permanecem preservadas.
