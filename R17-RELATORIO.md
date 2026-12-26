# VIVI v01 — R17: enrolamento com reserva e confirmação

## Correção

A R16 consumia definitivamente o código administrativo no Durable Object antes de confirmar a gravação do token no KV. Se o KV falhasse, o código podia ficar inutilizado sem credencial emitida.

A R17 substitui o consumo direto por um fluxo em duas fases:

1. `prepare`: valida o código, aplica o limite por IP e cria uma reserva exclusiva de cinco minutos.
2. O Worker grava o hash do token no KV.
3. `commit`: somente após a gravação bem-sucedida, marca o código como utilizado por um ano e remove a reserva.
4. `abort`: se a gravação falhar, libera a reserva. Reservas abandonadas também expiram em cinco minutos.

Se o commit falhar depois da gravação no KV, o Worker tenta apagar o token e liberar a reserva; não devolve a credencial ao cliente.

## Testes executados

- `node --check servidor-vivi/worker.js`: aprovado.
- `node --test servidor-vivi/tests/auth-r12.test.mjs servidor-vivi/tests/auth-r14.test.mjs`: 18 testes aprovados, zero falhas.
- `python3 -m unittest discover -s tests -v`: 4 testes de contrato Android aprovados, zero falhas.
- Total: 22 testes aprovados, zero falhas.
- Cópia embarcada `app/src/main/assets/codigo/servidor-vivi/worker.js` sincronizada com o Worker ativo.
- Cópia de teste `worker.mjs` sincronizada com `servidor-vivi/worker.js`.

## Limitações

Os testes usam mocks locais de KV e Durable Object. Não comprovam comportamento em produção Cloudflare. APK não compilado; Worker não publicado; nenhuma validação em aparelho real.

## Preservação

R17 deriva da R16. A R9 original permanece preservada e não foi sobrescrita.
