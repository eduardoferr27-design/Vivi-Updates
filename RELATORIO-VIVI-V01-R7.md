# Vivi v01 — R7

## Correções
- Migradas as chamadas Gemini do Android para `/v1/central/gemini/{modelo}` no Worker.
- Abrange conversa com imagem (`chamarGemini`) e edição de fotos (`enviarGeminiBruto`).
- A chave Google é lida exclusivamente como secret `GEMINI_API_KEY` no Worker.
- Removido o cabeçalho `x-goog-api-key` e o endpoint Google direto do `MainActivity.java`.
- Sincronizada a cópia do `MainActivity.java` usada pelo mecanismo interno de atualização.
- Worker sincronizado com a cópia empacotada nos assets do APK.
- Proxy exige `VIVI_OFICIAL_ATIVO=true`, valida modelo e estrutura `contents`, limita corpo a 8 MB, aplica timeout e `Cache-Control: no-store`.

## Testes executados
- 5/5 verificações Worker: modo desativado 403, secret ausente 503, modelo inválido 400, corpo inválido 400 e encaminhamento simulado aprovado.
- 5/5 testes Python dos adaptadores oficiais aprovados.
- `node --check` do Worker aprovado.
- Worker servidor e Worker empacotado idênticos.
- MainActivity principal e cópia interna idênticas.

## Limitações
- O encaminhamento Gemini foi testado com `fetch` simulado; não houve autenticação real no Google.
- `VIVI_OFICIAL_ATIVO` e `GEMINI_API_KEY` não foram configurados/publicados no Cloudflare.
- APK não compilado; SDK Android não disponível neste ambiente.
- A chave Gemini local ainda existe nas preferências/tela antiga de configuração, mas não é enviada nas chamadas centrais migradas. Pode ser removida numa etapa posterior após revisar dependências restantes.
