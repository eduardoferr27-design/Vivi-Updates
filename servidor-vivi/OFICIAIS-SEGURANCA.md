# Adaptadores oficiais opcionais — Vivi v01

O Worker agora tem `GET /v1/central/status` e suporte opcional às APIs oficiais de OpenAI, Gemini, Anthropic (Claude) e DeepSeek.

## Segurança e custos

- O modo oficial fica desligado por padrão.
- Só é ativado com o secret/variable `VIVI_OFICIAL_ATIVO=true`.
- Credenciais devem ser cadastradas como secrets do Cloudflare Worker, nunca no APK ou no código-fonte:
  - `OPENAI_API_KEY`
  - `GEMINI_API_KEY`
  - `ANTHROPIC_API_KEY`
  - `DEEPSEEK_API_KEY`
- Chamadas oficiais podem gerar cobrança conforme a conta e o uso. Não ativar sem autorização explícita do titular.
- `/v1/central/status` informa apenas se a credencial está configurada e se o modo está habilitado. Isso não valida autenticação nem saldo.
- Se o modo oficial estiver desligado, o Worker mantém o caminho gratuito anterior.

## Limite atual

Esta alteração prepara o ponto de integração no Worker usado pelo APK. Ela não publica o Worker, não configura secrets, não valida chaves e não comprova conectividade real. O cérebro Python `vivi-central4` ainda não está sendo executado por esse Worker; esta implementação é uma ponte de provedores no próprio Worker, não uma execução do módulo Python.
