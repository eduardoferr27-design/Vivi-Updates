# Vivi v01 — R22

Revisão R22: autenticação fail-closed exige que cada registro tenha `ativo === true`, `device_id` e `status === "active"`. Estados pendentes, ausentes, nulos ou desconhecidos são rejeitados.

## Testes

- Node Worker: 22 aprovados.
- Python contrato Android: 7 aprovados.
- Total: 29 aprovados, zero falhas.

Consulte `R22-RELATORIO.md` para detalhes. A R21, R20 e a R9 original foram preservadas em arquivos/revisões anteriores.

## Pendências de implantação

- Configurar o namespace KV `VIVI_DEVICES` no Cloudflare.
- Configurar `VIVI_ENROLLMENT_CODE` como secret no Cloudflare.
- Implantar Durable Object e Worker com Wrangler.
- Validar em produção e em aparelho Android real.
- Compilar APK em ambiente com Android SDK e Gradle.

Nenhuma publicação ou compilação APK foi realizada nesta revisão.
