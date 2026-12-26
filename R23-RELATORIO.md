# Vivi v01 — R23: proteção contra redirecionamento com Bearer do GitHub

## Achado da auditoria

A revisão das chamadas de rede encontrou três chamadas autenticadas à API do GitHub que enviavam `Authorization: Bearer` sem desativar explicitamente o seguimento automático de redirecionamentos. Embora o destino inicial fosse `api.github.com`, a política não estava declarada no cliente.

## Correção

- Desativado `setInstanceFollowRedirects(false)` antes de anexar o Bearer nas três rotas autenticadas: leitura de comentários de Issue, helper geral `githubApi` e criação de Issue.
- Mantida a autenticação do Worker separada: `AutenticacaoVivi.aplicar` só envia o token do dispositivo à origem HTTPS exata configurada e também bloqueia redirecionamentos.
- Atualizada a cópia embarcada de `MainActivity.java`; os hashes das duas cópias foram comparados e coincidem.
- Adicionado teste de regressão que exige a política de redirect antes de cada chamada que define `Authorization`.

## Validação executada

- `node --check servidor-vivi/worker.js` — aprovado.
- `node --check worker.mjs` — aprovado.
- Testes Node do Worker — 22 aprovados, 0 falhas.
- Testes Python Android — 8 aprovados, 0 falhas.
- `bash -n build.sh` — aprovado.
- Total: 30 testes aprovados, 0 falhas.

## Limites

Não foi compilado APK: este ambiente não contém Android SDK platform 34 / Build Tools 34.0.0 nem JDK 17 exigido pelo `build.sh`. Nenhum deploy foi feito no Cloudflare. A R9 original e a R22 permanecem preservadas como versões anteriores.
