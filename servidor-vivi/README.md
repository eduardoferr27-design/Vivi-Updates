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
