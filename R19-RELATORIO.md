# VIVI v01 — R19: endurecimento do enrolamento e persistência local

## Continuação da auditoria Android da R18

Foram identificados dois pontos no cliente Android:

1. A tela de configuração aceitava qualquer endereço começando por `http`, e o método de enrolamento validava HTTPS, mas não rejeitava userinfo, caminho, query ou fragmento na URL-base.
2. O salvamento do token no Android Keystore/SharedPreferences ignorava o retorno booleano de `commit()` e não confirmava que a credencial podia ser lida novamente.

## Correções R19

- O enrolamento agora exige origem HTTPS com host e rejeita userinfo, caminho diferente de `/`, query e fragmento.
- O salvamento verifica o resultado de `commit()`.
- Após gravar, o aplicativo lê e decifra novamente a credencial e compara com o token recebido.
- Em falha de gravação ou verificação, remove os dados locais e informa erro em vez de declarar ativação concluída.
- Fonte principal e cópia embarcada foram sincronizadas.
- R18 permanece como arquivo separado; R9 original não foi alterada.

## Testes executados

- `node --check servidor-vivi/worker.js`: aprovado.
- `node --check worker.mjs`: aprovado.
- `node --test servidor-vivi/tests/auth-r12.test.mjs servidor-vivi/tests/auth-r14.test.mjs`: 19 aprovados, zero falhas.
- `python3 -m unittest discover -s tests -v`: 6 aprovados, zero falhas.
- Total: 25 testes/verificações aprovados, zero falhas.

## Limitações

- Os testes Android são verificações estáticas de contrato; não substituem compilação nem execução em aparelho.
- Android SDK/`android.jar` não está disponível neste ambiente; APK não foi compilado.
- Worker não foi publicado e não houve teste contra Cloudflare em produção.
- O fluxo de compensação do Worker após falha simultânea de `commit` e exclusão no KV continua exigindo validação/recuperação específica em ambiente Cloudflare.
