# Vivi v01 — Relatório R28

## Objetivo
Garantir que o APK carregue o manifesto de versão correspondente à versão publicada.

## Problema encontrado
O workflow R27 gravava `ola-android-version.json` depois de executar `build.sh`. Como o script copia esse manifesto para `app/src/main/assets/codigo` antes de compilar o APK, o pacote podia conter o número da versão anterior, embora o JSON anexado à publicação mostrasse a versão nova.

## Correção
- O workflow agora valida `VERSION_CODE` como inteiro positivo.
- Confirma que `VERSION_NAME` corresponde ao código (`<código>.0`).
- Grava `ola-android-version.json` antes de executar `build.sh`.
- O APK passa a incorporar o manifesto atualizado durante a montagem dos assets.
- Foram adicionados testes que verificam a ordem no workflow e no script de compilação.
- O índice dos arquivos embutidos foi regenerado.

## Validação
Os resultados finais das suítes Python/Node, verificações sintáticas e validação YAML foram executados localmente; consulte o resumo de validação entregue junto com o pacote.

## Limitações
- Não houve execução do GitHub Actions nem acesso ao repositório remoto.
- Não foi compilado, instalado ou publicado APK R28.
- Não foram acessados segredos, keystore ou conta Cloudflare.
- Configuração do KV, segredo de enrollment, publicação do Worker e teste no telefone continuam pendentes.
- A R9 original não está incluída no arquivo recebido; seu hash não pode ser confirmado nesta revisão.
