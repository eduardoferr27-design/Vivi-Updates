# Vivi v01 — Relatório R29

## Objetivo
Auditar a segurança do mecanismo de autoatualização acionado por solicitações externas.

## Problema encontrado
A automação era iniciada quando qualquer pessoa abria uma issue com título `[Vivi]`. Nesse fluxo, o texto da issue era enviado ao montador automático. Além disso, o montador aceitava diffs unificados aplicados pelo Git sem limitar os caminhos alterados, e a edição JSON permitia modificar qualquer arquivo Java do aplicativo. Isso ampliava desnecessariamente a superfície de ataque de um mecanismo que recebe texto externo e executa com permissões de gravação e acesso a segredos de CI.

## Correções
- O gatilho por issue agora só é aceito quando o autor é `eduardoferr27-design` e o título começa com `[Vivi]`.
- O acionamento manual (`workflow_dispatch`) continua disponível para quem tem permissão no repositório.
- O montador automático só pode editar `MainActivity.java`.
- A aplicação de diffs livres foi desativada; a automação exige o formato JSON de edições já validado.
- A validação impede que uma edição automática reduza as chamadas de `AutenticacaoVivi.aplicar`, `AutenticacaoVivi.enrolar` ou os pontos de envio do cabeçalho `Authorization`.
- A cópia embutida de `scripts/aplicar_mudanca.py` foi sincronizada e o índice foi regenerado.
- Foram adicionados testes de regressão para o autor permitido, restrição de arquivo, bloqueio de diffs livres e preservação dos pontos de autenticação.

## Validação local
- Python: 20 testes aprovados.
- Node: 22 testes aprovados.
- Total: 42 testes aprovados, nenhuma falha.
- `node --check` nos dois Workers: aprovado.
- `bash -n build.sh`: aprovado.
- YAML do workflow: válido.
- Cópia embutida do montador: idêntica ao arquivo-fonte.
- Índice de assets: sem entradas ausentes ou duplicadas.

## Limitações
- Não houve acesso ao repositório remoto nem execução do GitHub Actions.
- Não houve compilação, instalação ou publicação de APK R29.
- Nenhum segredo, keystore ou configuração Cloudflare foi acessado ou alterado.
- KV, segredo de enrollment, publicação do Worker e teste de autenticação no telefone continuam pendentes.
- A revisão R9 original não está incluída no arquivo recebido; seu hash não foi recalculado.
