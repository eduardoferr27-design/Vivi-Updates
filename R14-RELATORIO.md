VIVI v01 — R14

Objetivo: eliminar a condição de corrida na utilização única do código de enrolamento identificada na R12/R13.

Alterações:
- Adicionada a classe Durable Object ViviEnrollmentGuard.
- O consumo do código e a contagem de tentativas por IP ocorrem dentro de uma transação de armazenamento do Durable Object.
- O Worker exige o binding VIVI_ENROLLMENT_GUARD e falha fechado se ele não estiver configurado.
- Adicionada a declaração do binding e migração SQLite ao wrangler.toml.
- Worker sincronizado com worker.mjs e com a cópia incorporada nos assets do aplicativo.
- Teste concorrente garante que duas requisições simultâneas com o mesmo código resultem em apenas uma ativação (HTTP 200) e uma rejeição (HTTP 409).

Verificações locais:
- node --check worker.js: aprovado.
- node --test tests/auth-r12.test.mjs: 8/8 aprovados.
- Cópias do Worker e wrangler.toml sincronizadas.

Limitações e pendências:
- Não publicado no Cloudflare; requer configurar KV VIVI_DEVICES, secret VIVI_ENROLLMENT_CODE e deploy com migração Durable Objects.
- Não foi possível validar o binding em produção neste ambiente.
- APK não foi compilado; Android SDK/Gradle continuam indisponíveis.
- Se ocorrer falha ao gravar token no KV depois do consumo atômico, o código de ativação será consumido; será necessário emitir outro.
- R9 original não foi alterada.
