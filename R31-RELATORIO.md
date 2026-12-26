# Vivi v01 — R31: pré-validação de implantação Cloudflare

## Trabalho realizado
- Adicionado `servidor-vivi/preflight_deploy.py` para validar o TOML antes de qualquer publicação.
- O preflight exige exatamente um binding `VIVI_DEVICES` com ID real de 32 caracteres hexadecimais.
- Confere o binding `VIVI_ENROLLMENT_GUARD`, a migration SQLite de `ViviEnrollmentGuard`, tags únicas e os metadados básicos do Worker.
- Adicionados testes para configuração válida, KV ausente, ID placeholder, migration ausente, tags duplicadas e configuração atual do projeto.

## Validação
- A configuração atual é bloqueada corretamente porque o binding KV `VIVI_DEVICES` continua comentado e não contém ID real.
- O Durable Object e sua migration estão declarados corretamente no arquivo atual.
- O preflight é somente validação local: não acessa a conta Cloudflare, não verifica o secret remoto e não faz deploy.

## Bloqueios externos restantes
1. O titular precisa criar/selecionar o namespace KV e fornecer o ID real no `wrangler.toml`.
2. O secret `VIVI_ENROLLMENT_CODE` deve ser configurado diretamente como secret no Worker; não deve entrar no ZIP, APK ou repositório.
3. Após autorização explícita, publicar o Worker e testar enrolamento, chamadas autenticadas e revogação em produção.
4. Compilar o APK com JDK/Android SDK adequados e validar no aparelho físico.

## Segurança
Nenhum segredo foi criado, solicitado, exibido ou armazenado. Nenhum deploy foi executado. O Worker continua falhando de forma fechada enquanto o KV não estiver configurado.
