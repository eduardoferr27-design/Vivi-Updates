# VIVI v01 — R21: enrolamento fail-closed e compensação segura

## Problema tratado

Na R20, o Worker gravava uma credencial ativa no KV antes de confirmar o consumo do código no Durable Object. Se o `commit` falhasse e a exclusão no KV também falhasse, a credencial poderia permanecer utilizável apesar de o enrolamento não ter sido confirmado.

## Correção R21

- O Worker grava inicialmente a credencial com `status: "pending"`.
- A autenticação rejeita explicitamente credenciais pendentes.
- O Durable Object confirma o consumo do código administrativo.
- Somente depois do commit o Worker atualiza a credencial para `status: "active"`.
- Se o commit falhar, a exclusão e o abort são tentados como limpeza, mas a segurança não depende deles: a credencial continua pendente e não autentica.
- Se a ativação no KV falhar depois do commit, o token não é devolvido ao Android; a credencial fica inacessível e o código administrativo já consumido deve ser substituído por um novo secret para outro enrolamento.
- As cópias `worker.mjs`, `servidor-vivi/worker.js` e o Worker embarcado no projeto Android foram sincronizadas.

## Testes executados

- `node --check servidor-vivi/worker.js`: aprovado.
- `node --check worker.mjs`: aprovado.
- Testes Node do Worker: 21 aprovados, zero falhas.
- Testes Python de contrato Android: 7 aprovados, zero falhas.
- Total: 28 aprovados, zero falhas.
- Novo teste simula falha no commit e falha na exclusão do KV; a credencial pendente não autentica.
- Novo teste simula falha na ativação depois do commit; nenhum token é entregue.

## Limitações

- Testes Android continuam estáticos; não substituem compilação nem execução em aparelho.
- Android SDK/`android.jar` não está disponível no ambiente; nenhum APK foi compilado.
- Worker não foi publicado nem testado no Cloudflare em produção.
- A R20 foi mantida no Library como revisão anterior; a R9 original não foi modificada.
