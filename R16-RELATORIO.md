# VIVI v01 — R16: proteção da credencial por origem

## Falha encontrada na auditoria

A função de autenticação Android aplicava `Authorization: Bearer` sem validar por conta própria a origem da conexão. Parte do código tinha uma verificação de origem em uma rota específica, mas as demais chamadas protegidas dependiam do endereço configurado e podiam seguir redirecionamentos HTTP. Isso deixava a proteção distribuída e sujeita a regressões.

## Correções aplicadas

- `AutenticacaoVivi.aplicar` agora recebe a URL-base configurada do Worker e valida HTTPS, host e porta efetiva iguais antes de liberar o Bearer.
- Rejeita URLs com informação de usuário (`userinfo`) e destinos fora da origem configurada.
- Desativa redirecionamentos na conexão antes de inserir o cabeçalho `Authorization`.
- A chamada de enrolamento também desativa redirecionamentos, para não encaminhar o código administrativo a outro destino.
- As seis chamadas protegidas do `MainActivity` usam a validação centralizada.
- Cópias de `AutenticacaoVivi.java` e `MainActivity.java` dentro dos assets foram sincronizadas com as fontes reais.
- R9 original não foi alterada.

## Testes

- `node --check servidor-vivi/worker.js`: aprovado.
- `node --test servidor-vivi/tests/auth-r12.test.mjs servidor-vivi/tests/auth-r14.test.mjs`: 16 execuções aprovadas, 0 falhas.
- `python3 -m unittest discover -s tests -v`: 4 testes de contrato Android aprovados, 0 falhas.
- Comparação binária das duas fontes Android com suas cópias embutidas: idênticas.

## Limitações e pendências

- Não foi possível compilar o APK neste ambiente: Android SDK platform 34 e Build Tools 34.0.0 não estão disponíveis no caminho do `build.sh`; o ambiente também não fornece o JDK 17 esperado.
- Não houve implantação do Worker nem teste em aparelho ou produção.
- Permanecem pendentes a criação do namespace KV real, configuração do secret administrativo no Cloudflare e validação do Durable Object publicado.
- Os testes Python são verificações de contrato do código-fonte; não substituem testes instrumentados no Android.

R16 é uma correção de segurança no cliente Android. Não altera nem substitui o conteúdo histórico da R9.
