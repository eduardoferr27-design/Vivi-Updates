# Relatório Vivi v01 — R8

## Correção aplicada
- A habilitação do Gemini não depende mais de uma chave salva no Android.
- A tela Cérebro inteligente e o comando “conectar Gemini” não solicitam nem armazenam uma nova chave local; informam que a credencial deve existir como secret `GEMINI_API_KEY` no Worker.
- O teste do Gemini usa a rota central do Worker e só informa sucesso se a resposta do provedor retornar.
- A chamada de visão e edição de imagem continua usando `/v1/central/gemini/{modelo}`; o Worker lê a chave do ambiente.
- Sincronizada a cópia de `MainActivity.java` usada pelos assets de autoatualização.
- Preferências antigas de chave local não são apagadas automaticamente, para evitar perda silenciosa de dados; deixam de ser requisito e deixam de ser usadas para ativar o Gemini.

## Verificações
- ZIP de origem R7 íntegro antes da edição.
- Busca estática: nenhum endpoint Google/Gemini direto encontrado no código Java do Android.
- Busca estática: os endpoints Gemini aparecem somente no Worker e usam `env.GEMINI_API_KEY`.
- Sintaxe JavaScript do Worker validada com `node --check`.
- Verificação estrutural Python: habilitação sem chave local, comando de conexão sem coleta de chave e rota central presentes.

## Limites
- Não foi possível compilar o APK neste ambiente.
- Não houve publicação do Worker nem teste autenticado no Google.
- O status local habilitado não significa que o secret esteja configurado ou que o Google tenha autenticado; o botão de teste precisa ser executado contra o Worker publicado.
