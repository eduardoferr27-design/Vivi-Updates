# Vivi v01 — Relatório R30

## Objetivo
Reduzir o risco de exposição acidental de credenciais quando o montador envia contexto do código a provedores externos de IA.

## Problema encontrado
O montador envia trechos do código-fonte e do pedido para rotas de modelos externas. Se uma credencial estivesse escrita acidentalmente em um arquivo ou no pedido, ela poderia ser incluída no conteúdo transmitido.

## Correções
- Criado `scripts/sanitizar_prompt.py`, com remoção de padrões comuns de chaves de provedores, tokens GitHub, credenciais AWS, chaves OpenAI-like, cabeçalhos Bearer, JWTs e blocos PEM de chave privada.
- A sanitização é aplicada na fronteira de transporte em todas as rotas externas, incluindo Gemini.
- O novo módulo é incluído pelo `build.sh` no código-fonte incorporado ao APK.
- Cópias incorporadas dos scripts foram sincronizadas e o índice de assets foi regenerado.
- Adicionados testes de regressão para os padrões de credenciais e para garantir que o módulo seja incorporado e usado antes do envio.

## Validação local
- Python: 24 testes aprovados.
- Node: 22 testes aprovados.
- Total: 46 testes aprovados, nenhuma falha.
- `node --check` nos dois Workers: aprovado.
- `bash -n build.sh`: aprovado.
- Workflow YAML: válido.
- Índice de assets: 46 entradas, sem duplicatas ou arquivos ausentes.
- `scripts/aplicar_mudanca.py` e `scripts/sanitizar_prompt.py` incorporados: sincronizados.

## Limitações
- A sanitização usa padrões conhecidos; não garante detectar toda credencial possível ou segredo codificado de forma incomum.
- O código ainda é enviado às rotas externas de IA configuradas no montador, depois da sanitização.
- Não houve acesso ao repositório remoto nem execução do GitHub Actions.
- Não houve compilação, instalação ou publicação de APK R30.
- Nenhum segredo, keystore ou configuração Cloudflare foi acessado ou alterado.
- KV, segredo de enrollment, publicação do Worker e teste de autenticação no telefone continuam pendentes.
- A revisão R9 original não está incluída no arquivo recebido; seu hash não foi recalculado.

## Arquivos alterados
- `scripts/sanitizar_prompt.py` (novo)
- `scripts/aplicar_mudanca.py`
- `build.sh`
- `tests/test_android_auth_contract.py`
- `app/src/main/assets/codigo/scripts/` (cópias incorporadas)
- `app/src/main/assets/codigo/indice.txt`
