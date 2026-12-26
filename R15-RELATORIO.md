VIVI v01 — R15

Objetivo: corrigir documentação operacional contraditória e evitar que a versão antiga sem autenticação seja confundida com a R14.

Alterações:
- README do servidor reescrito com estado real: R14 não comprovada como publicada.
- Removidas instruções históricas que afirmavam acesso compartilhado sem chave.
- Adicionado bloco-modelo comentado para o binding KV `VIVI_DEVICES`; o ID real precisa ser fornecido pelo Cloudflare e não foi inventado.
- Documentados passos e pré-requisitos de implantação, sem publicar.
- README principal atualizado com o estado de implantação.

Validações locais:
- TOML parseado com tomllib: válido.
- Wrangler não está instalado neste ambiente; validação nativa Wrangler não executada.
- Testes R12/R14 serão executados novamente no pacote final.

Pendências:
- Inserir o ID real do namespace KV `VIVI_DEVICES`.
- Configurar secret `VIVI_ENROLLMENT_CODE`.
- Validar e implantar Durable Object com Wrangler atualizado.
- Testar produção e compilar/testar APK.
- Nenhuma publicação foi feita.
- R9 original permanece fora desta árvore e intacta.
