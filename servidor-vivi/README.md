# Servidor da Vivi (grátis) — acesso para a Vivi e para a Android

PUBLICADO em 2026-12-25 na conta Cloudflare do Eduardo (acesso
total concedido por ele): https://vivi.eduardoferr27.workers.dev
— ligado na Vivi como padrão a partir da 70.0, sem ele colar nada.
Conferido no ar: GET / responde ok e POST /v1/chat/completions
respondeu. Para republicar um dia, o passo manual é:

1. Entre em dash.cloudflare.com com a conta dele.
2. Workers & Pages → Create → Create Worker → nome `vivi` → Deploy.
3. Edit code: apague o exemplo, cole o `worker.js` inteiro → Deploy.
4. Copie o endereço que aparece (termina em `.workers.dev`).
5. Na Vivi: Opções ⋮ → Cérebro → "Servidor dela" → cole o endereço →
   Salvar e testar. Ou mande no chat dela: `meu servidor é <endereço>`.

Acesso: a Vivi e a Android usam o mesmo endereço, sem chave.
A Vivi se identifica com `X-Cliente: vivi`; a Android, `X-Cliente: android`.
Conferir se está no ar: abrir o endereço no navegador mostra
`{"ok":true,"servidor":"vivi",...}`.

O que ele faz: recebe a conversa da Vivi (ou da Android) e gira os
servidores grátis sem chave por trás; se um limitar, tenta o próximo.
Limite honesto: quem responde são servidores grátis de terceiros, que
ainda podem limitar/falhar — o servidor dela organiza e tenta de novo
sozinho, não cria uso infinito. Não guarda conversa, não pede senha
nem código, e não tem chave nenhuma dentro.
92.0: servidor melhorado e republicado em 2026-12-25 — rotas/modelos grátis mais fortes primeiro em corrida paralela (Cloudflare 70B, OVH gpt-oss-120b/Llama-3.3-70B/Mistral, Kilo; reserva CF 8B, gpt-oss-20b, Qwen, Pollinations, LLM7), resposta curta por padrão, saudação na hora, montagem de código detectada com instrução de contexto numerado e edição por linha_inicio/linha_fim (só JSON, mais tokens, timeout maior) e limpeza de resumo/aprovação grudada. Sem chave nova e sem pagar. Testado no ar: estado 92.0, oi local, pergunta curta e edição por linhas.

Editor 1.6 (2026-12-25): nova rota POST /editar-foto no mesmo
worker (prompt + image_b64 até ~512px) usando Workers AI
FLUX.2 klein-4b/9b/dev em corrida, sem nudez. Republicado pela
conexão Cloudflare; teste real respondeu cota grátis diária de
10.000 neurônios esgotada naquele dia (a conversa da Vivi
também usa a mesma cota) — volta no dia seguinte. GET / e
/v1/chat/completions preservados.

Separado em 2026-12-25: código novo em ~/workspace/servidor-eduardo/
(vivi.js, editor.js, anime.js, comum.js, worker.js), publicado no
mesmo endereço com rotas antigas mantidas. Cota Workers AI continua
compartilhada da conta; Vivi tenta externas primeiro, Anime não gasta.
