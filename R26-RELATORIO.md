# Vivi v01 — Relatório R26

## Objetivo
Auditar e corrigir a etapa de assinatura do APK sem substituir nem gerar silenciosamente uma chave diferente da chave de atualização já usada pelo aplicativo.

## Problemas encontrados
- `build.sh` fixava senha de armazenamento, senha da chave e alias em `android` / `androiddebugkey`, impedindo o uso de um keystore existente com credenciais diferentes.
- Se `KEYSTORE_PATH` apontasse para um arquivo inexistente, o script criava ali uma nova chave. Isso poderia produzir um APK que não atualiza a instalação existente.
- O workflow decodificava o segredo Base64 sem `pipefail` e não validava antecipadamente arquivo, senha e alias do keystore.

## Correções
- `build.sh` agora aceita `KEYSTORE_PASSWORD`, `KEY_ALIAS` e `KEY_PASSWORD`, mantendo os valores antigos como padrão para compatibilidade.
- Quando `KEYSTORE_PATH` é explicitamente informado e não existe, a compilação é interrompida; nenhuma chave substituta é criada.
- Antes de assinar, `keytool -list` valida o arquivo, a senha e o alias.
- O workflow recebe as credenciais por variáveis de ambiente/segredos, decodifica com `set -euo pipefail` e valida o keystore antes da compilação.
- A cópia embutida de `build.sh` e o índice de fontes foram sincronizados.

## Validação

Validação concluída: 13 testes Python aprovados; 22 testes Node aprovados; sintaxe dos dois Workers, do `build.sh` e de todos os blocos `run` do workflow conferida; YAML lido; índice com 44 itens sem duplicatas/ausências; cópia embutida de `build.sh` comparada byte a byte. Um keystore temporário confirmou que senha e alias corretos são aceitos e valores incorretos são rejeitados.

## Limitações
- Não foi acessado o repositório remoto nem a conta Cloudflare.
- Não foram lidos, alterados ou criados segredos/chaves reais.
- Sem o keystore real e o ambiente Android SDK/JDK configurado, não é possível provar que a assinatura resultante mantém a identidade do APK instalado.
- Nenhum APK R26 foi compilado, instalado ou publicado nesta revisão.
- A R9 original não está presente no ZIP R25; seu hash não foi recalculado.
