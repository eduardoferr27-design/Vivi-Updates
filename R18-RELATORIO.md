# VIVI v01 — R18: código administrativo de uso único permanente

## Achado da auditoria R17

A R17 mantinha o hash do código administrativo como consumido por 365 dias. Após esse prazo, o mesmo segredo poderia ser reutilizado caso continuasse configurado no Worker. Isso contrariava a intenção de uso único.

## Correção R18

- O Durable Object agora registra o hash consumido sem prazo de expiração.
- O mesmo segredo não pode ser reutilizado após um ano ou qualquer outro intervalo.
- Para um novo enrolamento administrativo, é necessário configurar um segredo novo; seu hash será diferente.
- Worker principal, cópia raiz de testes e cópia embarcada no Android foram sincronizados.

## Testes executados

- `node --check servidor-vivi/worker.js`: aprovado.
- `node --check worker.mjs`: aprovado.
- `node --test servidor-vivi/tests/auth-r12.test.mjs servidor-vivi/tests/auth-r14.test.mjs`: 19 testes aprovados, zero falhas.
- `python3 -m unittest discover -s tests -v`: 4 testes de contrato Android aprovados, zero falhas.
- Total: 23 testes aprovados, zero falhas.
- Teste de regressão avança o relógio em 400 dias e confirma que o segredo continua bloqueado.
- Cópias do Worker comparadas e sincronizadas.

## Limitações

Os testes são locais e usam mocks para KV e Durable Object. Não comprovam comportamento em produção Cloudflare. Worker não publicado; APK não compilado; nenhuma validação em aparelho real.

## Preservação

R18 deriva da R17. A R9 original permanece preservada e não foi sobrescrita.
