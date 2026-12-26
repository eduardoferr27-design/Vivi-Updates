# Vivi v01 — Relatório R27

## Objetivo
Impedir que uma alteração automática seja assinada/publicada sem executar primeiro os testes de contrato do Android e de autenticação do Worker.

## Problema encontrado
O workflow R26 aplicava uma mudança e seguia diretamente para a compilação/assinatura. Os testes existiam no repositório, mas não eram uma barreira obrigatória da publicação automática. Assim, uma regressão podia chegar ao APK mesmo com a suíte disponível.

## Correção
Foi incluída a etapa **Testar alterações antes de assinar**, imediatamente após a aplicação da mudança e antes da compilação. Ela executa:
- suíte Python de contratos Android;
- testes Node das revisões de autenticação R12/R14;
- verificação sintática dos dois Workers;
- verificação sintática do script de compilação.

Qualquer falha interrompe o workflow antes da assinatura e publicação. Foi acrescentado teste automatizado que confirma a presença dos comandos e a ordem da barreira no workflow.

## Validação local
Executados os testes Python e Node, verificações de sintaxe e leitura do YAML. A etapa de validação está posicionada antes da etapa de assinatura.

## Limitações
- Não houve acesso ao repositório remoto nem execução real do GitHub Actions.
- Não foi compilado, instalado ou publicado APK R27.
- Não foram acessados segredos, keystore ou conta Cloudflare.
- Configuração do KV, segredo de enrollment, publicação do Worker e teste no telefone continuam pendentes.
- A R9 original não está incluída no arquivo recebido; seu hash não pode ser confirmado nesta revisão.
