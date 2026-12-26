# VIVI v01 — R20: validação estrita da origem do Worker

## Auditoria complementar da integração Android

Na revisão da R19, identifiquei que `AutenticacaoVivi.aplicar()` comparava protocolo, host e porta, mas aceitava que a URL-base configurada do Worker contivesse caminho, consulta ou fragmento. Isso não fazia o token sair para outro host, mas permitia configuração ambígua e divergente da regra de usar somente a origem.

## Correção R20

- A URL-base do Worker agora precisa ser HTTPS, conter host e não conter userinfo, query ou fragmento.
- O único caminho permitido na URL-base é vazio ou `/`.
- A comparação de host e porta efetiva com o destino continua obrigatória.
- A origem principal e a cópia embarcada foram sincronizadas.
- R19, R18 e a R9 original permanecem preservadas em seus arquivos/revisões anteriores.

## Verificações executadas

- `node --check servidor-vivi/worker.js`: aprovado.
- `node --check worker.mjs`: aprovado.
- Testes Node do Worker: 19 aprovados, zero falhas.
- Testes estáticos de contrato Android: 7 aprovados, zero falhas.
- Total: 26 testes/verificações aprovados, zero falhas.
- Confirmado que as seis chamadas diretas ao Worker no `MainActivity` passam pela aplicação do Bearer.
- Confirmado que as cópias embarcadas de `AutenticacaoVivi.java` e `MainActivity.java` correspondem às fontes principais.

## Limitações

- Os testes Android são estáticos; não substituem compilação, testes instrumentados ou execução em aparelho.
- Android SDK/`android.jar` não está disponível neste ambiente; nenhum APK foi compilado nesta revisão.
- Worker não foi publicado e não houve teste contra Cloudflare em produção.
- A compensação do Worker se a confirmação no Durable Object falhar e a exclusão do KV também falhar continua sendo uma limitação operacional a validar/mitigar em ambiente Cloudflare.
