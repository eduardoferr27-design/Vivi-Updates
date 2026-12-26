# Vivi v01 — R24: falha na instalação do Android SDK não pode ser ocultada

## Achado

A auditoria do pipeline encontrou `|| true` no comando de instalação do Android SDK 34 / Build Tools 34.0.0. Isso convertia uma falha real do `sdkmanager` em sucesso aparente e deixava a execução avançar até falhar mais tarde na compilação, dificultando identificar a causa.

## Correção

- Removido `|| true` da etapa de instalação do SDK no workflow.
- O workflow agora falha imediatamente se o `sdkmanager` não conseguir instalar a plataforma ou os Build Tools exigidos.
- Nenhuma alteração foi feita no APK, no Worker ou nas credenciais.
- R23 e R9 original permanecem preservadas como versões anteriores.

## Validação local

- `node --check servidor-vivi/worker.js` — aprovado.
- `node --check worker.mjs` — aprovado.
- Testes Node do Worker — 22 aprovados, 0 falhas.
- Testes Python Android — 9 aprovados, 0 falhas (inclui regressão do pipeline SDK).
- `bash -n build.sh` — aprovado.
- O arquivo YAML foi validado separadamente quando o parser PyYAML está disponível.

## Limites

Não foi gerado APK nesta execução: o ambiente não possui Android SDK 34 / Build Tools 34.0.0 nem JDK 17. Nenhum workflow remoto foi executado e nenhum deploy Cloudflare foi feito.
