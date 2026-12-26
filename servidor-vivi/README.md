# Servidor da Vivi — estado de segurança R14

## Estado confirmado deste pacote

Este pacote contém o Worker com autenticação individual R12 e enrolamento atômico R14. **Não há comprovação de que esta versão esteja publicada no Cloudflare.** Um histórico antigo abaixo descrevia um Worker anterior, sem autenticação; ele não deve ser tratado como configuração segura atual. Não use o endpoint antigo para tráfego privado até confirmar que a R14 foi implantada e testada.

## Proteções implementadas no código

- Rotas de negócio exigem `Authorization: Bearer` com token individual.
- Tokens aleatórios são armazenados apenas como hashes no KV e expiram em 30 dias.
- O app guarda o token cifrado com AES-GCM e Android Keystore.
- `POST /v1/device/enroll` exige o secret `VIVI_ENROLLMENT_CODE`, não incluído no APK.
- O Durable Object `ViviEnrollmentGuard` serializa o uso único do código e o limite de tentativas.
- Sem KV ou Durable Object, o Worker falha fechado.

## Configuração necessária antes de publicar

1. Crie um namespace KV no Cloudflare e adicione o binding `VIVI_DEVICES` ao `wrangler.toml`, usando o ID real fornecido pela conta. O bloco-modelo está comentado no arquivo; não invente nem reutilize IDs.
2. Configure `VIVI_ENROLLMENT_CODE` como secret do Worker (`wrangler secret put VIVI_ENROLLMENT_CODE`). Use um código forte, temporário e fora do APK/repositório.
3. Confira a migration `v1-enrollment-guard` e a compatibilidade de Durable Objects SQLite no ambiente Cloudflare.
4. Execute os testes locais e valide a configuração com uma versão atual do Wrangler.
5. Só então faça deploy, após autorização explícita do titular.
6. Teste enrolamento, chamadas autenticadas, revogação e rejeição sem token no endpoint implantado.

**Não publique antes de configurar KV e secret.** O binding Durable Object já está declarado; o binding KV requer o ID real da conta e por isso não pode ser preenchido neste pacote.

## Testes locais

```bash
node --check worker.js
node --test tests/auth-r12.test.mjs tests/auth-r14.test.mjs
```

## Limitações conhecidas

- O token é gravado no KV depois do consumo do código no Durable Object. Se a gravação falhar, o código administrativo fica consumido e deve ser substituído.
- O APK ainda precisa ser compilado com Android SDK/Gradle e testado no aparelho.
- Nenhuma publicação ou teste de produção é alegado por este pacote.
