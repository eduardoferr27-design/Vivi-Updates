# Vivi v01 — R25: sincronização da configuração Wrangler embarcada

## Achado

A auditoria de integridade encontrou divergência entre `servidor-vivi/wrangler.toml` e a cópia incorporada em `app/src/main/assets/codigo/servidor-vivi/wrangler.toml`. A cópia embarcada não continha os comentários operacionais que explicam a configuração obrigatória do binding KV `VIVI_DEVICES` e o comportamento fail-closed enquanto o binding não estiver configurado.

## Correção

- Cópia embarcada sincronizada byte a byte com o `wrangler.toml` do servidor.
- `indice.txt` regenerado com todos os arquivos presentes na árvore de código embarcada.
- Adicionados testes para impedir nova divergência do Wrangler e entradas ausentes no índice.
- Nenhum segredo, ID de namespace, token, APK ou configuração de produção foi criado ou alterado.
- R24 permanece preservada como revisão anterior.

## Validação

- Testes Node do Worker: 22 aprovados.
- Testes Python Android: 11 aprovados.
- Total: 33 aprovados, zero falhas.
- `node --check worker.mjs`: aprovado.
- `node --check servidor-vivi/worker.js`: aprovado.
- `bash -n build.sh`: aprovado.
- YAML do workflow: válido com PyYAML.
- Cópias de `worker.mjs`, `servidor-vivi/worker.js` e Worker embarcado: idênticas.
- Cópias Android `MainActivity.java` e `AutenticacaoVivi.java`: idênticas.
- Cópias do `wrangler.toml`: idênticas.
- Índice embarcado: sem entradas duplicadas ou arquivos ausentes.

## Limitações

- APK não compilado: Android SDK 34 / Build Tools 34.0.0 não estão instalados neste ambiente. O JDK disponível é 21, enquanto o workflow configura JDK 17.
- Worker não publicado: faltam o ID real do namespace KV e o secret `VIVI_ENROLLMENT_CODE`; não há autorização/configuração de produção validada nesta execução.
- Não houve teste em aparelho Android real.
- A cópia histórica original da R9 não está incluída neste ZIP, portanto sua integridade não foi recalculada nesta revisão. O pacote contém relatórios anteriores que registram sua preservação.
