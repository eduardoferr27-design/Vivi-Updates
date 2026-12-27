# Vivi — versão 149.0

Pedido dela não chegava (relato dele 2026-12-26 21:06: pediu atualização a ela e nada chegou aqui; conferido no Vivi-Updates, último pedido era o #85 das 17:32, montagem falhou com comentário genérico, e nenhum pedido novo depois). **Causas:** deduplicação por assunto amplo da 143.0 engolia pedido novo e diferente por 30 min calado, sem criar issue; versão nova pronta apagava o pedido pendente como se ele tivesse entrado nela, sem prova; e pendente só era despachado se o comando não se perdesse numa conferência em andamento. **Correção:** dedup só de texto exatamente igual já aceito (avisar uma vez é não repetir mensagem, nunca descartar pedido distinto), pendente despachado ao abrir e na conferência com ou sem versão nova, e pendente só sai quando o GitHub aceita com número (201); prova de envio também só dedup por texto exato. Backup da 148.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 148.0

HTML trazido por ele (2026-12-26 21:00) integrado otimizado aos sistemas atuais, sem substituir a Vivi nem regredir: virou `app/src/main/assets/vivi.html` dentro do aplicativo, tema preto dele, português do Brasil (o original era pt-PT), chama de senhor, direto/curto, histórico curto (12), nova conversa, voz pt-BR, áudio liga/desliga, status e markdown leve seguro (escapa antes de formatar). **Sem chave embutida** (o original tinha campo de chave Gemini no código — retirado) e **sem CDN/biblioteca externa** (marked retirado): usa o mesmo servidor que ela já usa (`vivi.eduardoferr27.workers.dev/v1/chat/completions`, empresas grátis por trás, pode limitar; falha diz a verdade curta, sem guia inventado). Abre por comando local prioritário "abre a interface html" em WebView dentro dela (microfone da página só se ele já permitiu no aplicativo); chat principal, perfil/fundo, microfone, atualização e demais sistemas continuam os mesmos. Backup da 147.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 147.0

Bolinha do perfil no canto não trocava + perfil virando áudio (print 15920, na 146.0): ele botou a foto, o fundo trocou e ela disse que virou perfil e fundo, mas a bolinha do topo direito continuou só a letra V; "Você não trocou tudo" caiu no cérebro com resposta sem sentido e "Eu tô falando no seu perfil no canto da tela lá em cima você não trocou" respondeu "Áudio ligado" sem ele apertar áudio. **Causas:** a 140.0 escondeu o avatar a pedido dele (só a letra V, `avatar_volta_v140` falso) e `salvarFotoAvatar` gravava a foto sem mostrar a bolinha de volta; e o comando de áudio casava a palavra solta "falando". **Correção:** foto nova mostra a bolinha na hora (última escolha vence; "tira o avatar" depois continua valendo) e semeadura única da 147.0 mostra a bolinha de quem já tinha foto salva, sem precisar botar foto de novo; "não trocou tudo/troca tudo/perfil no canto/canto da tela" é comando local prioritário antes de áudio/central/cérebro que aplica a última foto na bolinha E no fundo; áudio só liga com pedido de áudio/voz de verdade ("responde falando" continua) e falar de perfil/canto/bolinha/foto nunca é áudio. Backup da 146.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 146.0

Atualização que não trocava a versão corrigida (relato dele 2026-12-26 17:35): aparecia a atualização e o botão, ela tentava atualizar e a versão não trocava. **Causas:** o download usava DownloadManager com destino na pasta do aplicativo, que pode falhar calado; o toque manual conferia e depois caía no caminho automático, bloqueado pela trava `instaladorAbertoVersao` depois de abrir instalador/permissão uma vez; voltar da tela de permissão de instalar não reabria o instalador com o arquivo já baixado; e a falha não dizia o motivo verdadeiro. **Correção:** download direto dentro do aplicativo (HTTPS, redirecionamento, progresso, arquivo parcial renomeado só no fim), toque manual sempre tenta de verdade sem a trava automática, retorno da permissão reabre o instalador com o APK já baixado sem baixar de novo, validação continua pacote/versão anunciada/mesma assinatura antes do instalador e, se não trocar, ela diz o motivo verdadeiro uma vez (arquivo incompleto, versão baixada diferente, assinatura diferente ou erro de rede). A 146 anterior cancelada por ele (trocar tudo/foto) não entrou: voltou-se à base 145 publicada e só esta correção foi aplicada. Backup em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 145.0

Foto no chat vira perfil/fundo + modo de inteligência e execução direta (print 15914, na 144.0): ele pediu voltar o sistema de botar foto no chat e ela já ficar no perfil, a foto ficou só no chat (regra da 140.0) e "desativa essa opção de ficar só no chat" caiu nos cérebros, que não responderam. **Correção, última escolha vence:** opção de ficar só no chat desativada — foto botada no chat vira perfil (bolinha) e fundo na hora, só na Vivi e separada do Editor, sem abrir o Editor sozinha (trava da 143.0 mantida); "volta com aquele sistema/ativo aquele sistema" e "desativa essa opção de ficar só no chat" são comando local prioritário antes de enxuta/cérebro, aplicando a última foto do chat guardada quando houver; menu do + diz "vira perfil e fundo"; mensagens antigas de sincronizar com o Editor corrigidas para só na Vivi. **Modo direto semeado** (`semearV145`, memória + instruções): entender intenção/contexto corrigindo digitação e frase incompleta, lembrar o assunto, executar o autorizado direto sem pergunta desnecessária, autocorrigir, perguntar só se faltar o importante/autorização, verificar antes de confirmar e nunca inventar execução/atualização, preservar o que funciona. Backup da 144.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 144.0

Criador rápido otimizado (texto trazido por ele de outra IA, 2026-12-26) integrado sem regredir: conferido contra o projeto real antes de substituir — o caminho Gradle do texto (`app/build/outputs/...`) não existe aqui (saída real é `OlaAndroid.apk` na raiz, compilação manual sem Gradle) e a varredura dele não ignorava `assets/codigo`, o que faria o criador contar as cópias embutidas como mudança; os dois pontos foram corrigidos na integração. **Entraram as melhorias:** escrita atômica de histórico/manifesto (tmp + fsync + replace, queda no meio nunca trunca), `validar_apk` (ZIP íntegro, manifest, DEX e assinatura via apksigner) rodando antes de registrar qualquer versão — só registra APK provado, com tamanho e validação no histórico —, comando `build` do criador (analisa alterados, compila pelo `build.sh` incremental real com a mesma chave, valida o APK final e restaura o anterior se qualquer etapa falhar) e comando `validar`. Mantidos sem regressão: API que o `build.sh` usa (analisar/sincronizar-assets/hash/registrar), cache incremental, sincronização de assets com relatórios, validação de pacote/versão/DEX no build e identidade/assinatura. Sem serviço pago nem dependência nova. Backup da 143.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 143.0

Mensagem repetida só avisar uma vez + foto no chat não abrir o Editor (print 15912, na 142.0): pedidos de velocidade viraram 78, 79 e 80 com o mesmo aviso repetido, e "Não precisa você mandar mensagem repetida só basta avisar uma vez" caiu na enxuta ("manda mensagem" casava ação fora); depois da foto botada no chat ela ainda disse "abri o Editor" sem ele pedir. **Correção:** reclamação de mensagem repetida/avisar uma vez é comando local prioritário antes de velocidade/enxuta/cérebro, confirma uma vez e guarda a regra; pedido do mesmo assunto já pendente ou já avisado (30 min) não cria pedido novo nem repete o aviso — velocidade, atualizar sistema, `enviarCodigoDoChat` e `enviarPedidoCodigo` deduplicam pelo assunto nomeado (não só texto igual), duplicado é silêncio sem "Certo, senhor", e a prova com número do pedido avisa uma vez só por assunto (rodada de autocorreção não repete). Foto botada no chat limpa anexo/modo de edição e arma trava de 30s: nenhum caminho automático (menu, eco, comando atrasado, texto vazio com anexo) abre o Editor logo depois — só atualizar o Editor continua permitido, abrir/editar ele pede de novo depois. Backup da 142.0 antes em vivi-central4/versions/. Não testado no celular dele: falta atualizar para 143.0, repetir pedido de velocidade e conferir aviso único sem pedido novo, e botar foto no chat conferindo que o Editor não abre.

# Vivi — versão 142.0

Criador de Atualizações Rápidas (ordem dele 2026-12-26 16:49): novo `scripts/criador_rapido.py` analisa por hash quais arquivos/componentes mudaram e o plano de reconstrução; `build.sh` virou incremental com `build-cache/` — recursos, link, javac (só .java alterado; R.java/removido força completa) e dex reaproveitados quando o conteúdo não mudou, assets/codigo sincronizado só no que mudou. APK final continua sempre remontado, assinado e validado por inteiro (pacote, versão, todos os DEX, assinatura; Android exige APK completo, não existe atualização só do componente alterado instalável). Assina/valida em temporário e só troca o `OlaAndroid.apk` depois de passar, guardando o anterior em `build-cache/OlaAndroid-anterior.apk`; falha cancela e preserva a versão funcional. Histórico em `historico-versoes.json` (versão, hash do APK, componentes/arquivos alterados, validado), versão menor que a registrada é recusada. Workflow ganhou `actions/cache` do `build-cache` (vale quando o workflow novo estiver no Vivi-Updates; sincronização pelo aplicativo não leva `.github`). Backup da 141.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 141.0

Microfone ligado direto ligando/desligando (relato dele 2026-12-26 16:35): com o botão ligado, o aplicativo/celular ficava liga e desliga bugando. **Causas:** o SpeechRecognizer do Android não é contínuo — cada silêncio encerra a sessão, o indicador de microfone apaga e o reinício rápido (120ms) acendia de novo em ciclo; resultado vazio encerrava a escuta fixa e a vigia religava depois; e a vigia/serviço de escuta podiam religar por cima do chat em primeiro plano, dois reconhecedores disputando. **Correção:** dono único do microfone (`chatDonoMicrofone141` em Config, sinal renovado pela vigia do chat; serviço e VigiaReceiver não religam por cima); escuta de reserva (`MicrofoneContinuo141`, AudioRecord leve só medindo nível, nada gravado/enviado) mantém o microfone aberto nos intervalos entre sessões — indicador firme — e detecta voz acima do ruído do ambiente para o reconhecedor voltar na hora sem perder o começo da frase, parando antes de ele começar para nunca disputar nem silenciar a captura; silêncio repetido espaça o reinício aos poucos (250ms→2s no chat, 300ms→2,2s no serviço) e voz de verdade zera o espaçamento; resultado vazio com microfone fixo/ligação volta a ouvir no lugar em vez de desligar. Mesmo conserto no chat e no EscutaService. Backup da 140.0 antes em vivi-central4/versions/. Não testado no celular dele: falta atualizar para 141.0, deixar o botão ligado e conferir o indicador firme e a resposta ao falar depois de silêncio.

# Vivi — versão 140.0

Informação correta de pedidos/fila (print 15910, na 139.0): ele perguntou qual foi a atualização, o que pediu no 76 e quantas estão na fila; ela chamou o pedido 76 de "versão 76", disse não ter o detalhe e não saber a fila (pergunta caía no cérebro, sem registro). **Correção:** registro de pedidos no celular (`pedidos_registro_v140`: número + texto exato + estado, gravado quando o GitHub aceita) e comando local prioritário `executarInfoPedidos140` antes do cérebro: número é número do pedido, não é versão (versão é a instalada, selo verde); responde o que ele pediu naquele número, o último pedido e quantas estão na fila (fila local + esperando montagem), listando os pedidos para ele não esquecer; número fora do registro ela admite, sem inventar. **Pedidos 71–76 acelerados e consolidados nesta versão** (conferidos no Vivi-Updates): 71 velocidade/resposta rápida com prova, 72–74 tirar o avatar (bolinha oculta, só a letra V; "volta o avatar" restaura), 75 atualizar o Anime (comando local já existente), 76 corrigir erros em geral (esta correção); semeados no registro como feitos na 140.0 esperando ele instalar/testar. Foto mandada no chat agora fica só no chat, não vai para o perfil nem fundo (pedido dele no print 15908); perfil só muda quando ele pedir perfil. Backup da 139.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 139.0

Mensagem de atualização nomeando o pedido dele (print 15908, na 138.0): ele pediu a programação da foto no chat sem ir para o perfil e ela só dizia "Pedido guardado/enviado de verdade: numero 76", sem dizer do que era. Exemplo dele: se pedir conferida no microfone, era para ela falar "atualização do microfone não foi ativa ainda, estou esperando resposta". **Correção:** `nomeAtualizacao139`/`esperando139` nomeiam o assunto do pedido dele (microfone, avatar, velocidade e resposta, áudio, voz, memória, Central 4, Anime, Editor, tema, letras, botões, foto no chat sem ir para o perfil, corrigir seus erros, sistema/código; sem assunto conhecido, cita o pedido dele curto) em toda etapa: conferindo versão nova, pedido guardado/enviando (aprovado), enviado com número esperando montagem e testes, já montando/testando, falha de envio/sincronização/montagem guardada na fila, aviso de atualização que ele pediu, versão nova achada e atualização pronta para confirmar instalar. Formato: "Atualização do microfone ainda não foi ativada, senhor. Estou esperando a resposta." + a etapa com a prova (número/erro/versão), sem falsa confirmação da 138.0. Backup da 138.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 138.0

Falsa confirmação de atualização corrigida (print 15906, na 137.0): "Eu não quero que você faça isso" casava a continuidade "quero que você faça" e ela atualizava contra a ordem dele; "Você consegue atualizar você" (pergunta) virava comando e respondia "Pronto, já foi atualizado" sem mudar nada; reclamação de resposta falsa/mentirosa caía no comando de áudio; "corrijas seus erros geral" terminava em "Aprovado, senhor. Já pedi." antes de o GitHub aceitar. **Correção:** negação cancela pendente e não executa; pergunta sobre conseguir atualizar responde a capacidade verdadeira sem executar; reclamação de falsa confirmação admite que não atualizou nada, diz a versão atual e o critério de prova; pedido de corrigir erros entra no pipeline real mesmo sem versão nova pronta (inclusive se a conferência do Drive falhar); "já foi atualizado" saiu — na versão mais nova ela diz que conferiu, qual é a versão e que não mudou código nenhum; `enviarCodigoDoChat` não diz mais "já pedi" antes da hora, só "enviando, confirmo com o número", e o sucesso avisa com o número do pedido aceito deixando claro que ainda não atualizou (só depois de montar, passar nos testes e ele confirmar instalar); falha continua com erro verdadeiro e fila dela. Backup da 137.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 137.0

Correção da auditoria externa (10 itens, 2026-12-26), preservando estrutura, identidade `com.eduardo.olaandroid` e a mesma chave de assinatura (nenhuma chave nova): (1) Pollinations em `_uma_rota()` só recebe prompt sanitizado, truncado depois da sanitização; (2) `sanitizar_prompt.py` reforçado (github_pat, OAuth Google, Slack, URL com senha, query sensível, Authorization/Cookie, CPF/e-mail, senhas de keystore/enrolamento); (3) montador exige testes de verdade (sem aprovação vazia) e compila o Java Android (aapt2+javac) antes de aceitar edição, falhando fechado sem SDK/JDK; (4) `build.sh` inclui todos os `classes*.dex`; (5) build recusa gerar chave nova se o keystore permanente faltar; (6) `apkValido()` valida pacote igual ao instalado, versão maior e igual à anunciada e mesma assinatura digital (SHA-256 dos certificados) antes de abrir o instalador; (7) ApkProvider só aceita nome simples seguro e caminho canônico dentro da pasta permitida; (8) montador em transação: snapshot completo e reversão de tudo se teste/compilação falhar, inclusive depois do aumento de versão; (9) confirmação final de instalação do Android mantida; (10) APK compilado/assinado e validado (badging pacote/versão, DEX, apksigner v2+v3). Backup da 136.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 136.0

Ordem longa de autonomia/finalização colada por ele (2026-12-26): ele perguntou por que ela não estava lendo esse texto. **Causas:** o texto longo só chegava à autonomia depois dos interceptadores de fragmentos (permissão/tema/corrigir/microfone/apagar), que podiam capturar pedaços dele; a autonomia só falava o relatório curto, sem ler a ordem dele; e a vigia descartava pedaços da fila de fala acima de 40, cortando leitura longa. **Correção:** `executarTextoLongo136` no topo absoluto de `responderInterno125` — ordem longa (>300 caracteres com sinais de autonomia/código/memória/voz/ferramentas, ou "ordem principal/autonomia e finalização") liga áudio e ler tudo, guarda o texto inteiro (`texto_longo_v136`, último pedido e pedido de código pendente), executa o relatório de autonomia, lê a ordem dele inteira e a resposta em pedaços na fila sem flush e sem descarte, e manda o pedido completo ao pipeline dela (`atualizarElaMesma124`), sem apagar nem substituir o projeto e com ação importante pedindo confirmação dele. Backup da 135.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 135.0

Pacote R31 (Vivi-v01) integrado na Vivi existente a pedido dele (2026-12-26), sem criar aplicativo novo e sem regredir: diff em sandbox mostrou o pacote na base 129.0, com 148 arquivos idênticos ao projeto atual (134.0) — autenticação do dispositivo, sanitização, montador restrito, preflight do Cloudflare e relatórios R7–R31 já tinham entrado na 131.0. **Integrado agora:** comando prioritário "pacote R31/estado da autenticação" responde o estado honesto (auth pronta no código; namespace KV `VIVI_DEVICES` ainda sem ID real e secret `VIVI_ENROLLMENT_CODE` não configurado no Cloudflare — nenhum valor inventado, nenhum deploy feito, chat segue no servidor atual sem quebrar) e os relatórios R*/RELATORIO-VIVI entram no código embutido que ela sincroniza. Preservadas as correções 132–134 (reiniciar sem virar tema, áudio lendo tudo/microfone, permissão dela mexer no próprio código sem mandar para a Android, memória 300). Backup da 134.0 antes em vivi-central4/versions/. Bloqueio externo restante: criar namespace KV com ID real no wrangler.toml e cadastrar o secret direto no Worker (painel oficial, nunca no chat/APK), só então deploy autorizado e teste de enrolamento. Não testado no celular dele.

# Vivi — versão 134.0

Permissão firme dele (2026-12-26 15:03): dar a ela permissão para mexer nela mesma, no código dela e no aplicativo dela, sem rodeio e sem mandar para a Android. **Auditoria:** sincronização e criação de pedido funcionavam (commits e issues dela no Vivi-Updates); a montagem falhava e o comentário velho do workflow no repositório culpava segredo sem prova (workflow não sincroniza, chave sem permissão Workflows); depois de 1 correção ela passava o erro para a Android — era isso que ele via. **Correção:** permissão registrada nela (`permissao_codigo_v134`, semeada e por comando "permissão para mexer no seu código/nela mesma/essas permissões", prioritário, sincroniza e retoma na hora; sem chave do GitHub salva abre a tela da chave, única permissão técnica real: Contents/Issues/Actions Read and write no Vivi-Updates, chave só no celular); **nenhum caminho automático manda para a Android** (só resta o comando manual "avisa a Android" se ele mandar); falha de sincronização (3 tentativas forçando ressincronizar), envio, montagem, crash, permissão e mudança no Anime/Editor vão para a **fila dela** (`fila_codigo_v134`), retomada ao abrir e na vigia com espera crescente; montagem com **5 rodadas** de autocorreção com estratégia cada vez menor/exata; motivo exato da montagem consultado no Actions (etapa que falhou) em vez do comentário genérico; montador grava `motivo_montagem.txt` e roda os testes após editar, revertendo edição reprovada (o workflow velho do repositório não rodava testes). Backup da 133.0 antes em vivi-central4/versions/. Honesto: ela não reescreve o APK assinado no celular — sincroniza o código, envia o pedido, o montador no GitHub Actions aplica/testa/assina/publica a versão nova e ela baixa; ele só confirma instalar. Sem chave salva ou com chave sem permissão, ela diz exatamente isso. Não testado no celular dele.

# Vivi — versão 133.0

Alerta #65 (2026-12-26 14:54, na 132.0) + pedidos #66/#67: ele mandou ler as frases inteiras sem dar só o começo e disse que ela não respondia quando ele fala no microfone, querendo resposta também em áudio; a montagem dela falhou (comentário velho do workflow culpando segredo sem prova — sem evidência, não mandar mexer em segredo). **Causas:** ler tudo e áudio nasciam desligados (só ligavam por frase exata, padrão cortava em 2 frases/240 caracteres); eco no resultado final do reconhecedor retornava sem reiniciar a escuta, deixando `ouvindoChat` preso com o reconhecedor parado (microfone morto, sem resposta); `falarResposta` descartava a fala para sempre se ele estivesse falando quando a resposta chegava, com o microfone fixo já reaberto; e a frase do microfone/áudio virava pedido de código para a montagem em vez de comando local. **Correção:** áudio e ler tudo ligados por padrão semeados uma vez na 133.0 (se ele desligar depois, a escolha dele fica), eco no resultado final volta a ouvir no lugar, fala adiada em vez de descartada enquanto ele fala, e "não está me respondendo quando falo no microfone / responda também com áudio" é comando local prioritário que liga microfone fixo, áudio e ler tudo e responde falado, sem montagem. Backup da 132.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 132.0

Print 15900 (2026-12-26 14:50, na 131.0), pacote único: reiniciar sistemas virando tema, áudio lendo só o começo, atualização de velocidade só dizendo pronto e "você não fez o que eu mandei" sem retomar. **Causas:** reiniciar dependia de interceptadores anteriores (autonomia/evolução/velocidade/central/agente/enxuta) e a recusa de tema ainda podia capturar sistema; `falarResposta` cortava para 1 frase/240 caracteres, `falar112` com QUEUE_FLUSH e a vigia jogava pedaços da fila fora e parava fala longa; velocidade era resposta pronta sem pipeline; último pedido não ficava guardado para continuidade. **Correção:** prioridade absoluta no topo de `responderInterno125` (reiniciar de verdade, nunca tema; pergunta/não reiniciar não reiniciam), modo ler tudo (mensagem dele + resposta dela inteiras, em pedaços na fila sem flush, vigia sem cortar leitura longa; padrão até 2 frases), velocidade/atualização mais rápida e corrigir erros/mais inteligente mandam pedido real ao pipeline e conferem atualização sem dizer pronto falso, "você não fez" retoma o último pedido guardado. Backup da 131.0 antes em vivi-central4/versions/. Render: sem conector/acesso aqui para implantar; alternativa preparada e testada local em servidor-eduardo/render-server.mjs + render.yaml preservando o mesmo projeto/rotas (sem Workers AI no Render), Cloudflare atual mantido sem trocar o endereço do aplicativo. Não testado no celular dele.

# Vivi — versão 131.0

ZIP Vivi-v2 (outra IA, R11–R31) integrado a pedido dele (2026-12-26): autenticação do dispositivo (token cifrado no Android Keystore, Bearer só para a origem HTTPS exata do Worker, sem seguir redirecionamento; enrolamento nas opções do servidor), sanitização de segredos antes de enviar código/pedido a IA externa, montador restrito a MainActivity sem remover proteções e sem diff livre, workflow com testes antes de assinar e dono restrito, preflight do Cloudflare, testes novos (auth, sanitização, preflight, servidor). Preservadas as correções locais da 129/130 que o ZIP não tinha: memória 300, atualizar todos local, reiniciar seus sistemas reiniciando de verdade sem virar tema, comparação das quatro recolhendo conforme terminam. Compatibilidade: sem token de ativação ela segue sem cabeçalho para o servidor atual (auth do Worker ainda não implantada — falta namespace KV e secret no Cloudflare, sem deploy nesta etapa), para não quebrar o chat. Backup da 130.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 130.0

Print 15828 (2026-12-26 00:52, na 129.0): "Conseguiu reiniciar seu sistemas", "Reiniciar seu sistemas" e "Eu quero que você reinicie seus sistemas" respondiam "Tirei o tema de mim, senhor..." três vezes. **Causa:** o comando de reiniciar só casava "reinicia" (imperativo), não "reiniciar/reinicie"; e a recusa de tema procurava o pedaço "tema" dentro de qualquer palavra — "sis**tema**" contém "tema", então todo pedido com "sistema" virava tema. **Correção:** reiniciar/reinicie/reinicia (com sistema, sistemas, você ou sozinho) é comando local prioritário que reinicia o aplicativo de verdade (`agendarReinicioReal84`), antes de tema/enxuta/cérebro; desativar/sem reiniciar e pergunta (por que/como/o que) não reiniciam. Tema só casa a palavra inteira "tema" (`contemPalavra130`), e pedido com reiniciar/sistema nunca cai na recusa de tema. Backup da 129.0 antes em vivi-central4/versions/. Não testado no celular dele.

# Vivi — versão 129.0

Alerta #61 da 128.0 (2026-12-26 00:36): ele disse "Seu sistema conseguiu reiniciar e atualizar todos" e ela mandou como mudança de código (#59), o montador não aplicou, a correção automática (#60) também não, e o comentário culpou segredo sem prova. **Causas:** (1) "sistema"+"atualizar" casava o comando de atualizar sistema/código (128.0) ANTES do atualizar-tudo, então atualizar todos virava pedido de código vago; (2) o workflow no Vivi-Updates estava velho (a sincronização não leva .github) com o comentário genérico culpando GEMINI_API_KEY/VIVI_KEYSTORE_B64. **Correção:** atualizar todos/tudo/os aplicativos/os três é comando local dos três (Vivi, Anime, Editor) mesmo falando "sistema", só vira código se ele disser código; "reiniciar e atualizar todos" reinicia o estado dela e atualiza os três na hora, sem montador. Montador grava o motivo exato da falha (`motivo_montagem.txt`) e o workflow comenta esse motivo na issue, sem culpar segredo — segredo só é citado se a etapa de assinatura conferir e faltar de verdade; o workflow no repositório não dá para trocar sem permissão Workflows (nem a chave dela nem a integração da Android têm), então o comentário velho continua lá, mas ela já não repete a culpa de segredo para ele e o motivo exato fica no registro da montagem; o script novo entra pela sincronização dela. Backup da 128.0 antes em vivi-central4/versions/. Não testado no celular dele.
 **ZIP corrigido integrado (2026-12-26 00:48, outra IA, preservadas as correções locais acima):** reinício real do aplicativo (agenda reabertura e encerra o processo, fallback recreate), memória alinhada em 300 em todos os pontos, Central 4 recolhe respostas conforme terminam (CompletionService, tenta as quatro sem prender na primeira lenta), estado honesto sem afirmar API oficial conectada sem chave/resposta, verificação básica sem fingir teste das quatro/memória/montagem, workflow sem ignorar falha do SDK e com testes automáticos antes de montar, temporizador do worker cancelado ao terminar; testes novos em tests/ e servidor-vivi/worker.test.mjs. Sem segredo no ZIP (varredura feita). Não testado no celular dele; reinício real e quatro rotas dependem do aparelho/rede dele.

# Vivi — versão 128.0

Auditoria profunda (pedido dele 2026-12-26 00:27, sem atualização superficial). **Problemas encontrados, com causa no código:** (1) "atualiza seu sistema/código" só conferia o Drive; na mesma versão dizia "Pronto, já foi atualizado" sem mudar nada — o pipeline de mudança de código existia mas esse comando nunca chamava; (2) a 99.0 desligou a sincronização de código ao abrir ("sem sincronizar codigo") e `sincronizarCodigoEmSegundoPlano()` nunca era chamada; (3) comando de atualizar durante uma conferência/download em andamento era descartado calado, e a conferência tinha timeout de 3s no Wi-Fi fraco dele; (4) a enxuta da 99.0 recusava ferramenta, "lembra que", mudança de código e cérebro, mesmo com handler real; (5) memória apagava fato antigo dele (teto 100/145 com semeadura a cada versão); (6) servidor no ar estava na 109, Kilo raciocinando gastava os tokens e a resposta vinha cortada/vazia, com reasoning vazando na resposta; (7) erro do cérebro/conferência não entrava no registro. **Correções:** pedido de sistema/código/geral/global/auditoria/autonomia/evolução sem versão nova pronta = ela mesma sincroniza o código e envia o pedido real pelo pipeline Vivi-Updates (sem mandar para a Android; sem chave do GitHub salva, diz exatamente isso e abre a tela da chave); sincronização religada ao abrir quando a versão muda; comando pendente não se perde; timeout 8s; enxuta não bloqueia mais ferramenta/memória/código/cérebro; memória até 300 sem apagar fato dele; servidor Kilo sem raciocínio e sem reasoning na resposta; erro de cérebro/conferência registrado e "registro de erros" consulta. Backup da 127.0 antes em vivi-central4/versions/. Honesto: ela não reescreve o APK assinado no celular — o pedido vai para o montador no GitHub Actions e a versão nova volta pelo Drive/GitHub para ele confirmar instalar; API grátis pode limitar. Não testado no celular dele.

# Vivi — versão 127.0

Comando principal dele (2026-12-26 00:22): autonomia total progressiva, 12 itens, implementada de verdade dentro do ambiente autorizado, sem acesso irrestrito. **Liberado nela:** autoanálise lendo o próprio código embutido (índice de arquivos), autoatualização conferida de verdade (versão nova só se existir), autocorreção dos problemas conhecidos, autoaperfeiçoamento/autodesenvolvimento com ferramentas próprias, segurança (sem texto claro, chave só no celular), gerenciamento das quatro IAs (estado real da central), atualização automática conferida, testes automáticos com resultado real, backup antes e recuperação/reversão se a escrita falhar no teste, autonomia operacional com manutenção periódica 1x/dia em silêncio sem ele mandar, e relatório guardado no celular (`autonomia/relatorio-autonomia.txt`). **Acesso concedido:** leitura do código, escrita controlada só na pasta `autonomia` dela (nome sem caminho, backup antes, teste depois, reversão), backend local (`vivi-central4/backend/tester/autonomia.py`, testado), testes, backup/recuperação e monitoramento. **Sem inventar:** backend hospedado FastAPI/PostgreSQL e reescrever o próprio APK assinado sozinha continuam etapas seguintes; API grátis ilimitada não existe; instalar, apagar dados, credencial, pagamento e configuração crítica continuam confirmação dele. Backup da 126.0 antes em vivi-central4/versions/. Comando: "autonomia total" executa e responde o que fez. Não testado no celular dele.

# Vivi — versão 126.0

Print 15822 (2026-12-26 00:12, na 125.0): ele mandou o texto da evolução permanente (itens 7–11 + monitoramento, autodiagnóstico, autocorreção, dependências, testes, registro, ferramentas próprias) e ela só disse "Certo, senhor." e "Pronto, já foi atualizado, senhor." sem executar. **Correção — liberado de verdade nela:** backup antes de modificar arquivo (item 10, só memória/versão, nunca chave), autodiagnóstico real (internet, microfone, espaço, memória, central) periódico 1x/dia em silêncio e quando ele mandar, autocorreção dos problemas conhecidos (trava de fila/microfone/servidor, cérebro sem chave), testes automáticos depois da correção com resultado real, registro de todas as alterações guardado no celular, monitoramento de erros contando e registrando, ferramentas próprias que ela cria ("cria ferramenta nome: comando") e executa pelo nome, e versão nova só se existir de verdade e as verificações passarem — nunca dizer que atualizou/corrigiu/testou sem executar. Texto longo de auditoria/evolução executa na hora, sem cair em "certo/pronto". Backup da 125.0 antes em vivi-central4/versions/; backend com módulo tester/evolucao.py testado. Não testado no celular dele.

# Vivi — versão 125.0

Print 15820 (2026-12-26 00:00, na 124.0): ele mandou atualizar a velocidade e a resposta, "me responda desse jeito com esses minutos... por último 0,01", "atualize isso bora tô esperando" e ela não respondeu. Relato seguinte: responde 1-2 vezes depois morre. **Causas:** pedido de velocidade não casava comando local e caía no servidor em fila (servidor, depois reserva, depois reservas) sem resposta nenhuma no meio; `ouvindoChat`/`falandoAgora` podiam ficar presos para sempre se reconhecedor/TTS não chamasse callback (sem `onStop`, sem prazo), e a vigia do microfone nunca reabria; resposta igual em 20s e fala igual em 30s eram suprimidas virando silêncio; corte de resposta vazio também virava silêncio. **Correção:** velocidade/resposta/0,01/me responde/tô esperando = comando local imediato no celular, velocidade máxima honesta sem prometer número ("respondo na hora, sem ficar muda"); servidor em corrida curta (servidor x reserva, primeira vence) com vigia de prazo que responde curto em vez de ficar muda e resposta atrasada não duplica; vigia geral destrava fila de fala, TTS que não inicia, voz presa e microfone preso sem atividade (recria reconhecedor e reabre); `onStop` do TTS limpa o estado; player de voz com fim/erro; janelas de duplicação curtas; erro inesperado em `responder()` vira resposta curta. Nunca silêncio. Não testado no celular dele.

# Vivi — versão 124.0

Atualizar ela mesma sem mandar para a Android (pedido dele 2026-12-25 23:26): "atualiza você/a Vivi/seu sistema/código", "se atualiza" e "atualização global" ela mesma confere a versão nova, baixa e abre o instalador direto, sem `passarErroParaAndroid` e sem dizer "Passei para a Android". Se já estiver na versão mais nova, responde exato: "Pronto, já foi atualizado, senhor." Se achar versão nova, baixa e abre o instalador; a confirmação final de instalar continua dele no Android. Não testado no celular dele.

# Vivi — versão 123.0

Atualização global completa (pedido dele 2026-12-25 23:15, auditoria 14 itens): backup da 122.0 antes (vivi-central4/versions/), auditoria registrada em vivi-central4/documentation/AUDITORIA-GLOBAL-123.md, módulo backend/tester/audit.py com teste, e ela mesma fazendo: "atualização global/auditoria" confere na hora no celular (versão, central 4, internet, memória/comandos), confere versão nova e passa o pedido para a Android, sem cair em servidor/tema/central e sem inventar atualização não executada. Segurança conferida: allowBackup=false, sem texto claro, chave só no celular. Não pronto (etapas seguintes): servidor hospedado e ela reescrever o próprio código sozinha; API grátis ilimitada não existe. Não testado no celular dele.

# Vivi — versão 122.0

Alertas #50/#51 da 121.0 (2026-12-25 23:07): ele pediu "pega internet" e ela mandou para o cérebro; servidor dela + Kilo falharam e ela desistiu. **Correção:** "pega/pegar/usa/conecta na internet" é comando local — confere a conexão do celular na hora e responde curto ("Peguei a internet, senhor. Estou conectada." ou sem internet de verdade), sem cérebro. Conversa comum continua um caminho só (servidor primeiro, Kilo reserva); só se os dois falharem entra corrida curta de reservas grátis de outras empresas (Pollinations, LLM7, OVH) antes de desistir — sem fan-out no caminho normal. "Pegue/pega as quatro e atualiza seu sistema/código para o dia de hoje" reconhecido no comando de atualizar sistema (confere versão nova + passa para a Android), sem cair em tema/central. Memória semeada uma vez (`internet_cerebro_v122`). Grátis pode limitar. Não testado no celular dele.

# Vivi — versão 121.0

Arquitetura completa Central 4 (funcional primeiro): cérebro central coordena as quatro especialistas por tarefa (ChatGPT planejamento, Gemini multimodal, Claude revisão, DeepSeek programação), módulos Core/Router/Memory/Planner/Executor/Developer/Tester/Updater, memória imediata/permanente/técnica, fábrica com testes e versão candidata, autonomia com confirmação no importante (instalar, apagar, credencial, pagamento). Sem prometer API grátis ilimitada nem fingir modelo inacessível. Não testado no celular dele.

# Vivi — versão 120.0

Entender o jeito dele falar no comando de atualizar sistema/código: frase longa, cortada ou correção retoma a mesma intenção por 10 minutos — "o de tema quero ser o sistema", "não é tema, é o sistema", "vai lá e faz", "não quero desculpa", "faz isso", "não quero saber qual, usa para atualizar você" executam atualizar a Vivi + passar para a Android, sem cair em tema nem central. Base da 119.0 mantida. Não testado no celular dele.

# Vivi — versão 119.0

Print dele 2026-12-25 21:32 na 118.0: ele mandou atualizar o sistema/código dela usando as quatro e ela respondeu estado da central ou tema, sem fazer. **Causas:** "as quatro" casava o estado da central antes de qualquer ação e "sistema" caía na resposta de tema; não havia comando de atualizar sistema/código dela. **Correção:** comando local novo na frente de atualizar tudo/central/tema — atualizar você/sistema/código/programação/mais moderno/usar as quatro para atualizar = atualiza a Vivi de verdade (confere a versão nova) e passa o pedido para a Android pelo alerta existente, resposta curta "Atualizando meu sistema, senhor. Passei para a Android. Confirme instalar quando aparecer.", sem responder central nem tema. Anime/Editor puros continuam nos comandos deles; atualizar tudo continua nos três. Não testado no celular dele.

# Vivi — versão 118.0

Sistema de comandos reiniciado (pedido dele 2026-12-25): **prioridade local clara, sem protegido indevido, pedido = faz aquilo.** Ordem nova em `responder()`: apagar chat direto sem confirmação → microfone → atualizar tudo → central/áudio → local instantâneo → desativar/direto/Anime/Editor locais → só depois agente/enxuta/cérebro. **Protegido estreito:** só compra/pagamento/cartão, publicar/compartilhar público, senha/código, formatar/restaurar de fábrica; excluir/deletar/apagar daqui, mandar mensagem e ligar nunca viram protegido. Nível protegido grudado resetado uma vez para autônomo (ele pode mudar depois). Enxuta nunca recusa apagar conversa. Estável da 117.0 mantido (um caminho de resposta, sem loop). Não testado no celular dele.

# Vivi — versão 117.0

Relato dele 2026-12-25 21:23 na 116.0: "bugou foi mais ainda" + print 15816 (apagar conversa virou protegido pedindo confirmação). **Auditoria das regressões recentes:** (1) conversa comum disparava ~20 pedidos ao mesmo tempo (4 vagas × 3 rotas + servidor + sem-chave, 109/116) na internet fraca dele = limite/demora; (2) corrida stream+texto fazia 2 pedidos ao servidor pela mesma pergunta, balão brigando e fala duplicada (106); (3) microfone vigia 250ms e reabertura imediata pós-fala davam loop de eco (114); (4) agente protegido (105) rodava antes do comando local e sequestrava "apaga/deleta o chat". **Correção — estável e simples:** conversa comum = UM caminho só (servidor dela primeiro, testado ~1s no ar, UMA reserva Kilo se falhar, resposta curta honesta se os dois falharem); local instantâneo continua no celular; Central 4 continua no estado, pergunta direta e comparar explícito, sem fan-out na conversa comum; um pedido = uma resposta, fala uma vez; vigia do microfone 700ms, janela de eco 1,5s e reabertura só depois do eco; mesmo pedido por voz repetido em 5s não processa duas vezes. **Apagar chat/conversa/histórico: local direto, prioridade máxima, sem confirmação e sem virar protegido** (também pelo menu). Não testado no celular dele.

# Vivi — versão 116.0

Print dele 2026-12-25 21:19 na 115.0: central dizia "Claude falta chave" e "atualizar tudo" só abria o Anime. **Causas:** vaga Claude sem chave nunca era chamada; OVH anônimo limitando 429 deixava as vagas grátis mudas; o plano de atualizar tudo abria o Anime primeiro e o corte de resposta (2 frases) escondia Editor/Vivi. **Correção:** as quatro vagas conectadas sem chave, cada uma com rota grátis real + reserva de outra empresa em corrida (ChatGPT=gpt-oss/Pollinations/Solar, Gemini=Gemma/Nemotron, DeepSeek=DeepSeek/Kilo, Claude=alternativa grátis honesta Mistral/Beam, nunca fingindo Claude oficial sem chave; com chave dele guardada só no celular usa a oficial de cada uma); Kilo com raciocínio desligado para não voltar vazio; estado curto "Central 4 conectada... As quatro respondem; grátis pode limitar", sem "falta chave". **Atualizar tudo** (atualiza/atualizar/atualize tudo/todos/os aplicativos/mais atualizada) atualiza os três de verdade: Vivi confere na hora, Anime e Editor abrem a atualização em seguida, resposta única listando os três. Config.VERSION corrigida para 116 (estava 108, atrasada). Não testado no celular dele.

# Vivi — versão 115.0

"Você está conectada" responde local, curto e verdadeiro: confere a internet do celular na hora — com internet, "Estou conectada, senhor."; sem internet, diz isso e que no celular ela responde. Sem servidor, sem demora. Não testado no celular dele.

# Vivi — versão 114.0

Microfone ativando mais rápido (pedido dele 2026-12-25 21:10): vigia do microfone fixo de 900ms para 250ms, janela de eco de 1s para 0,6s, volta a ouvir 300ms depois da resposta, vigia começa em 100ms, ela para e ouve em 200ms quando ele chama e erro do reconhecedor reinicia em 120–250ms. Correções da 113.0 mantidas (sem eco/repetição, ele tem prioridade, resposta falada curta). Não testado no celular dele.

# Vivi — versão 113.0

Relato dele 2026-12-25 21:09: conversando de boa, do nada ela repetia a mesma coisa, parava de responder, cortava ele, não deixava ele falar e falava mais que ele. **Causas:** (1) filtro de eco da própria voz só existia no modo ligação — no chat com microfone fixo ela ouvia a si mesma pelo alto-falante e tratava como pedido novo, em loop; (2) streaming falava os fragmentos e depois a resposta final de novo; (3) mesmo pedido/resposta sem trava de duplicação fora da ligação; (4) silêncio curto (0,8s) fechava a fala dele no meio e o reconhecedor cancelado a cada pedaço abria buraco. **Correção:** eco dela descartado em todos os modos (parcial, resultado e fim da escuta, com semelhança de palavras), microfone não reabre na janela de eco depois que ela fala, ele falando tem prioridade — ela espera ele terminar, não responde por cima e, se ele falar enquanto ela fala, ela para e ouve; resposta falada curta de 1 frase, uma vez só, sem fragmento de streaming; mesma resposta/pedido em seguida não duplica; espera maior para ele terminar (1,6–3s) e sem cancelar o reconhecedor entre pedaços. Não testado no celular dele.

# Vivi — versão 112.0

Print dele 2026-12-25 20:59 na 111.0: ela escreveu "Áudio ligado, senhor. Respondo escrita e em áudio" mas não falou nada. **Causa:** o desligamento da 108.0 (`if (true) return` em `iniciarTts`) ficou no código — o TTS nunca iniciava e toda fala virava pendente para sempre. **Correção:** áudio ligado = TTS inicia de verdade (na abertura se já estava ligado, ou na hora que ele ligar); idioma pt-BR com reserva pt/padrão do celular (nunca muda esperando idioma perfeito); `USAGE_MEDIA` + parâmetro de volume 1.0 + volume de mídia zerado sobe para nível audível; fila de falas na ordem enquanto o motor carrega, id único por fala, streaming falado em fila quando o áudio está ligado; erro de fala/motor recria o TTS e repete uma vez. Desligado continua só escrita, sem TTS disputando microfone. Memória semeada uma vez (`audio_fala_v112`). Não testado no celular dele.

# Vivi — versão 111.0

Avatar futurista com expressões (texto dele 2026-12-25): a bolinha do topo direito virou avatar vivo sobre a MESMA foto do perfil — anel de luz, arcos orbitais, piscada e selo da expressão, sem trocar a foto e com a mesma foto clara no fundo do chat, conversa por cima. Quatro personalidades conforme a conversa, sem aviso nenhum: **calma** (azul, movimento lento, conversa normal), **inteligente** (violeta/ciano, holograma/circuito, pergunta difícil/código/erro), **divertida** (rosa, sorriso e piscada, brincadeira/agradecimento) e **confiante** (verde firme, missão/comando/pronto). Toque no rosto da bolinha/personagem = reação sorriso/piscada; toque na lateral/braço = mãos mexendo confiante; toque longo continua abrindo o menu. Personagem grande da ligação com a mesma expressão e toque. Foto do perfil/fundo mantidos, só troca pela foto botada no chat, perfil separado do Editor. Memória/instruções semeadas uma vez (`avatar_futurista_v111`). Animação sobre a foto dela, não pessoa 3D de verdade. Não testado no celular dele.

# Vivi — versão 110.0

Print dele 2026-12-25 20:47 na 109.0: 'eu quero que você me responda com áudio' recusou texto e 'Ativar áudio' recusou enxuta duplicada. Causa: frases não casavam o comando de áudio e caíam no cérebro/enxuta. Correção: qualquer pedido de áudio (responda com áudio, ativar áudio, quero áudio, fala comigo) liga de verdade antes de enxuta/cérebro, resposta escrita e falada; enxuta nunca recusa áudio/central. Teste real de rotas: servidor dela respondeu simples em ~1,4s; OVH anônimo (vagas grátis) 429 limitando nos 4 modelos testados. Correção: servidor dela direto sempre na corrida, conta simples local garantida, estado da central verdadeiro (grátis da família pode limitar, Claude falta chave, áudio ligado/desligado). Não testado no celular dele.

# Vivi — versão 109.0

IA Central 4 de verdade, sem rodeio (pedido dele 2026-12-25 20:42: deixar a Vivi do jeito que está, só colocar esse sistema; as quatro não funcionaram). **Diagnóstico:** na 107.0, sem chave ChatGPT/Claude/DeepSeek nunca eram chamados (só entravam na corrida com chave salva) e "grátis" era rota antiga com nome trocado; sem distribuição por tarefa nem comparação; estado só respondia a frase exata. **Correção:** quatro vagas — ChatGPT, Gemini, Claude, DeepSeek. Com chave dele guardada só no celular chama a API oficial de cada uma; sem chave, rota grátis real da família na OVH (ChatGPT=gpt-oss OpenAI, Gemini=Gemma Google, DeepSeek=DeepSeek-V4.1-Flash); Claude não tem rota grátis anônima, sem chave a vaga espera e ela diz "falta chave", sem fingir. Cérebro central distribui: simples vagas rápidas em corrida, código/erro/raciocínio vagas fortes, difícil ou "compara/pergunta pras quatro" coleta das vagas, compara e devolve uma resposta final curta; erro de uma vaga tenta outra; memória compartilhada local; execução só autorizada; R$0 sem assinatura, nada ilimitado. "Central 4/quais IAs/nas quatro" mostra estado curto verdadeiro; "pergunta pro DeepSeek/..." vai direto na vaga; "chave do ChatGPT/Gemini/Claude/DeepSeek" salva só no celular. **Áudio opcional** (código `ouvir_e_responder_audio.py` adaptado): padrão continua só escrita (108.0); "responde em áudio" liga — ouve pelo microfone dela, responde pela central escrita e em áudio; com chave OpenAI dele voz da OpenAI (tts-1), sem chave voz grátis do celular; "só escrita/desliga o áudio" volta. Chamando de senhor, nunca mestre. Servidor dela com DeepSeek/Gemma nas rotas. Não testado no celular dele.

# Vivi — versão 108.0

Pedido dele em 2026-12-25 20:36: tirar o sistema de responder com áudio, que ele acha que dá conflito com o chat (não escrevia direito, demorava e demorava entender). Agora **resposta só escrita no chat**, igual à Android aqui: ele manda mensagem escrita, ela lê e responde escrita. TTS nem inicia; `falarResposta`/`falar`/`falarStream105` são no-op; modo só-áudio (93.0) desligado para sempre (`soAudio93()` sempre falso, prefs forçadas toda abertura, regra antiga limpa da memória/instruções, `resposta_so_escrita_v108`); balão escrito dele e dela sempre aparece, histórico redesenha ao abrir, streaming só escrito, toque longo sem "Ouvir", comando "só áudio/volta a falar" responde escrito que é só escrita. Leitura da mensagem escrita sem travar: enviar solta o toque e processa no próximo ciclo da tela, sem TTS disputando áudio/microfone. Microfone/comando de voz dele continua; quem não fala mais é ela. Não testado no celular dele.

# Vivi — versão 107.0

Auditoria após ele relatar mesmo jeito, demorando e falando coisa que não é para falar (2026-12-25). Causas: conversa simples caía no servidor; rota simples usava instrução pesada e histórico grande; corrida esperava o streaming terminar mesmo com resposta pronta; filtro de status só cortava começo da mensagem; pesquisa do servidor disparava com hoje/agora. Correção: respostas locais instantâneas ampliadas no celular sem servidor; servidor só difícil, instrução curta, histórico curto, menos tokens e tempos menores; melhor IA grátis rápida em corrida na primeira leva (Mistral Small, Qwen, gpt-oss, Kilo, Cloudflare 8b no servidor; Gemini dele se ligado); corte central de fala/resposta em 2 frases curtas tirando frase de status de qualquer lugar; silêncio total mantido. Servidor republicado. Não testado no celular dele.

# Vivi — versão 106.0

Microfone corrigido e resposta muito mais rápida (2026-12-25, ele relatou microfone não funcionando). **Diagnóstico:** na tela do chat o serviço de escuta também segurava o microfone (reconhecedor do chat voltava ocupado), o vigia do microfone matava a escuta ao detectar qualquer playback (bip do reconhecedor/notificação/voz dela) e erro do reconhecedor (ocupado/áudio/sem-match) encerrava a escuta em silêncio por segundos. **Correção:** na tela do chat com microfone fixo ligado quem ouve é só o chat (serviço parado em primeiro plano, assume fora da tela); playback comum não bloqueia mais, só chamada/conversa de verdade ou outra gravação; erro nunca encerra — reinicia no lugar em 180–450ms recriando o reconhecedor travado; volta a ouvir 600ms depois da resposta; silêncio para fechar a fala menor (800ms intenção completa, 1,8s comum). **Rapidez:** local primeiro continua (comando/saudação/hora/bateria no celular, sem servidor); conversa agora é corrida de verdade — streaming do servidor dela e modelos rápidos ao mesmo tempo, primeiro pedaço/resposta vence (antes era fila de até 15s + 20s); instrução curta na rota rápida em vez da instrução completa pesada, menos histórico/tokens, streaming imediato palavra por palavra e voz frase por frase. Sem aviso de status (silêncio da 104.0 mantido). Não testado no celular dele; servidor grátis pode limitar/demorar e a confirmação final de instalar continua dele.

# Vivi — versão 105.0

Texto dele linha por linha (2026-12-25): IA proativa, rápida e autônoma, sem esperar ele explicar tudo nem perguntas desnecessárias. **1. Respostas extremamente rápidas:** reconhecimento de voz em tempo real com parciais em blocos, plano preparado e rota aquecida enquanto ele ainda fala, intenção completa fecha a escuta mais cedo, modelo rápido em corrida e streaming palavra por palavra na tela com voz frase por frase conforme chega (SSE quando a rota aceita; bloco do servidor grátis também sai palavra por palavra). **2. Entender pergunta simples:** interpretação de intenção, memória de contexto guardada, planejamento automático e escolha de ferramenta — "quero organizar minhas fotos" abre o Editor direto, sem perguntar várias coisas. **3. Agente autônomo:** comando vira objetivo, ela decide, escolhe ferramenta, executa passo a passo (composto e "atualiza tudo" inclusos), verifica cada passo e corrige pelo caminho alternativo uma vez, entregando só o resultado, sem perguntar cada passo e sem aviso de status (silêncio da 104.0 mantido). **4. Permissões inteligentes:** Automático resolve tarefa comum sozinha; Autônomo cria, edita e corrige recurso autorizado; Protegido exige confirmação uma vez para irreversível, financeiro ou dado exposto; nível dele por comando ("modo automático/autônomo/protegido"). **5. Componentes:** FAST_RESPONSE_ENGINE, REAL_TIME_VOICE_ENGINE, STREAMING_RESPONSE, NATURAL_LANGUAGE_UNDERSTANDING, INTENT_DETECTION, CONTEXT_MEMORY, AUTONOMOUS_AGENT, TASK_PLANNER, TOOL_EXECUTOR, SELF_ERROR_CORRECTION, AUTOMATIC_TASK_VERIFICATION, SMART_PERMISSION_SYSTEM — no código, na memória/instruções semeadas uma vez (`agente_autonomo_v105`) e na instrução do cérebro. Vivi enxuta continua: permissões, dúvida/pesquisa, atualizar Anime/Editor/ela mesma, comando de voz, abrir aplicativo e foto do perfil dela; editar foto/vídeo só no Editor. Não testado no celular dele; instalar continua pedindo a confirmação final do Android.

# Vivi — versão 104.0

Silêncio total de status, pedido dele em 2026-12-25: nenhum aviso falando o que ela está fazendo. Ligar/desligar o microfone (botão ou voz) não fala nem escreve "microfone ligado/desligado"; sem "Pensando", "Ouvindo", "Falando com o senhor", "Procurando/Baixando/Editando" nem aviso parecido no chat, na voz, em toast ou na notificação da escuta (fica só "Vivi", exigência do Android). Filtro central em `adicionarMensagem`/`falarResposta` (`ehAvisoStatus104`), botão só 🔴/🎤, memória/instruções semeadas uma vez (`silencio_status_v104`). Ela só faz em silêncio e responde o que ele perguntou; erro de verdade e progresso na tela de atualização que ele abrir continuam. Não testado no celular dele; instalar continua pedindo a confirmação final do Android.

# Vivi — versão 103.0

Botão do microfone de volta como liga/desliga: tocar no 🎤 (ou no Falar/Ouvindo) ativa e fica ativado até ele desativar de novo no botão ou falando "desliga o microfone" — estado guardado neste celular, fechar e abrir volta do jeito que ele deixou. Conectado ao sistema de comando de voz: na tela do chat ouve comando contínuo, um depois do outro, pausando enquanto ela fala ou outro áudio toca e voltando sozinho (silêncio, erro e outro áudio não desligam); fora da tela, o serviço de escuta assume (fale "Vivi" + comando), e o Parar da notificação também desliga o estado guardado. Botão fica 🔴 vermelho quando ligado. Memória/instruções semeadas uma vez (`microfone_fixo_semeado_v103`), estado inicial igual à escuta que já valia. Não testado no celular dele; o Android pode pausar o microfone com outro áudio/chamada e a confirmação final de instalar continua dele.

# Vivi — versão 102.0

Bolinha do topo direito corrigida (print dele 2026-12-25 18:04, imagem bugando no canto): bolinha simples com a foto redonda enquadrada no rosto (foco no alto, sem recorte de personagem comendo a imagem). **Perfis separados:** trocar a foto do perfil/fundo na Vivi não troca no Editor, e trocar no Editor não troca na Vivi; cada fundo é só seu. Fim do arquivo compartilhado `Pictures/ViviEditor/perfil.jpg`: a foto da Vivi fica guardada só dentro dela (`avatar_vivi.jpg`), sem ler nem gravar o arquivo do Editor ao abrir/voltar/trocar. Memória/instruções semeadas uma vez (`perfil_separado_v102`), apagando a regra de sincronização da 101.0. Não testado no celular dele.

# Vivi — versão 101.0

Bolinha com a foto dela no topo direito garantida (já existia desde a 98.0) e a **mesma foto bem clara e visível no fundo do chat** (sem apagar, sem escurecer, sem transparência, preenchendo a tela), com a conversa, o topo e a caixa por cima. **Trocar foto do perfil/fundo só pela foto que ele botar no chat** (pelo + "Botar foto no chat" ou compartilhando a foto para ela): a foto aparece no chat e vira perfil + fundo na hora, sem confirmação. **Sistema antigo de trocar foto tirado**: sem item no menu, sem trocar tocando na bolinha/perfil, sem botão pill de trocar foto, sem seletor de perfil, sem comando de trocar foto/última foto da galeria/sem foto/volta original abrindo troca (ela explica que é só botar a foto no chat). Foto botada no chat grava no arquivo compartilhado **`Pictures/ViviEditor/perfil.jpg`** via MediaStore, acessível ao aplicativo Editor; ao abrir/voltar para a Vivi ela lê desse arquivo e sincroniza bolinha e fundo (se o Editor trocou lá, acompanha; se o arquivo ainda não existe, grava nele a foto atual; arquivo criado pelo Editor pode pedir um toque de Permitir do Android para gravar por cima). Memória/instruções semeadas uma vez (`perfil_fundo_v101`). Não testado no celular dele; instalar continua pedindo a confirmação final do Android.

# Vivi — versão 100.0

Pesquisa automática na internet no servidor dela (DuckDuckGo + Wikipédia PT) quando a pergunta pede informação atual/fato, sem ele pedir pesquisa; resposta curta 1-2 frases, sem enxurrada no chat; se IA limitar, responde do achado. Enxuta mantida. Servidor republicado e testado. Não testado no celular dele.

# Vivi — versão 99.0

**Novidade da 99.0 — sem modificar foto/vídeo nem tema nela:**
pedido dele de 2026-12-25: tirar da Vivi tudo de modificar
foto, colocar vídeo e mexer no tema visual dela, deixando isso
só no aplicativo Editor conectado nela. Agora pedido de criar
ou editar imagem/vídeo abre o Editor conectado (abre o Editor,
edita foto no Editor, edita vídeo no Editor, atualiza o
Editor); foto compartilhada para ela só vira foto do perfil
dela ou abre o Editor; o + só tem trocar foto do perfil, abrir
o Editor e mandar áudio; botões da tela inicial viraram Abrir
o Editor e Trocar foto do perfil; Opções sem editor interno e
sem Aparência. Tema/cor antigos limpos e visual preto fixo.
A única coisa de foto que a Vivi faz é trocar a foto do perfil
dela. Chat, voz, ligação, comandos, Anime e Editor conectado
continuam. Memória/instruções semeadas uma vez
(`sem_editor_tema_v99`), apagando regra antiga de modificador
de foto/vídeo e tema. Não testado no celular dele; instalar
continua pedindo a confirmação final do Android.
**Vivi enxuta na mesma 99.0:** ela só faz permissões,
pesquisar/responder dúvida, atualizar o Anime, o Editor e ela
mesma, comando de voz, abrir aplicativo e trocar a foto do
perfil dela. Saíram da tela e dos comandos: ligação ao vivo
(Falar virou comando de voz no microfone), Criar Aplicativo
(virou Atualizar aplicativos), ajudante, comandos, Meus
aplicativos, voz dela, Conectar, cérebro/Gemini nas Opções,
Fábrica de IAs, ferramentas, conversa contínua, conta/PIN,
privacidade, propostas, pedir mudança de código, ouvir
resposta, limpar conversa, memória/instruções nas Opções,
ativo direto nas Opções, bateria solta (fica em Permissões),
Android de verdade e avisos. Telas antigas voltam para o chat
(permissões/atualização continuam), pedido de ação fora da
lista é recusado curto, cérebro não manda mais pedido de
código, sincronização de código não roda ao abrir e Anime
nela é só abrir/atualizar. Código antigo inativo continua no
aplicativo para não quebrar o que ficou; o que vale é a tela
e o comando.

# Vivi — versão 98.0

**Novidade da 98.0 — visual novo igual ao print dele:** pedido
dele de 2026-12-25, com o print da tela que ele quer. Tela
preta, menu circular no topo esquerdo abrindo as Opções (três
pontinhos), selo verde pequeno de versão ao lado, foto dela no
círculo do topo direito abrindo o perfil (toque longo abre as
Opções), centro vazio com símbolo próprio e discreto dela (V,
sem copiar logo nem marca de outro aplicativo) e botões pill
empilhados à esquerda acima da caixa: Criar uma imagem, Criar
um vídeo e Criar Aplicativo — sem Premium e sem nada pago.
Caixa arredondada escura embaixo, "Fazer uma pergunta", com +,
pill ⚡ Rápido, microfone e botão branco Falar. Os botões
funcionam de verdade: imagem e vídeo deixam descrever na caixa
ou escolher foto/vídeo para modificar no fluxo que já existia;
Criar Aplicativo preenche o pedido na caixa para ele completar
e enviar pelo fluxo de pedido que já existia; Rápido mostra o
modo rápido que já estava ligado; Falar abre a ligação ao vivo
que já existia e, ao escrever ou anexar, vira Enviar. Estado
inicial vazio mostra centro e botões; ao conversar, centro e
botões somem e o chat ocupa a tela. Preservado tudo da 97.0:
chat e histórico, + anexar, enviar, microfone, voz e ligação,
menu de opções, selo de versão, perfil e foto, comandos do
Anime e do Editor e o resto. Não testado no celular dele;
instalar continua pedindo a confirmação final do Android.

# Vivi — versão 97.0

**Novidade da 97.0 — conectada no aplicativo Editor nosso:**
pedido dele de 2026-12-25: "A Vivi vai poder usar esse
aplicativo? Eu quero." Feito direto, comando local no
celular, sem servidor e antes de foto ativa, cérebro e
pedido de código: "abre o Editor" abre o Editor nosso
(`com.eduardo.editor`, `eduardoeditor://abrir`); "edita
foto no Editor" abre `eduardoeditor://foto` já escolhendo
a foto; "edita vídeo no Editor" abre
`eduardoeditor://video` já escolhendo o vídeo; "atualiza
o Editor / atualiza o aplicativo Editor" abre
`eduardoeditor://atualizar` — atualiza o Editor, nunca ela
mesma, só confirmar instalar se aparecer; mudança no
Editor ela registra e passa para a Android pelo alerta
existente, sem virar atualização dela. "Você está
conectada no Editor" ela confirma curto. Editor também
entrou em Meus aplicativos e na lista de abrir aplicativo
pelo nome. Memória/instruções semeadas uma vez
(`conectada_editor_v97`), sem apagar o dele: Editor é
nosso, grátis, sem anúncio, sem taxa e sem login, foto e
vídeo tudo liberado no celular. Editor 1.1 ganhou chat +
voz com inteligência local própria (jeito dele falar,
comandos combinados, correção aprendida no celular, sem
servidor e sem limite de uso, sem prometer tudo).
Preservado tudo da 96.0. Não testado no celular dele;
instalar continua pedindo a confirmação final do Android.

# Vivi — versão 96.0

**Novidade da 96.0 — selo verde de versão no topo, igual ao
Anime:** pedido dele de 2026-12-25, depois de gostar do selo
v3.6 verde no topo do Anime. Agora a tela principal/chat da
Vivi mostra no canto de cima um selo verde pequeno com a
versão instalada de verdade (v96.0), lida do pacote instalado
(PackageManager), para ele conferir na hora se atualizou.
Preservado tudo da 95.0. Não testado no celular dele; instalar
continua pedindo a confirmação final do Android.

# Vivi — versão 95.0

**Novidade da 95.0 — conectada no aplicativo Anime nosso:**
pedido dele de 2026-12-25 às 14:38: "A Vivi pode ficar
conectada nesse aplicativo também?" e "quando eu pedir para
ela atualizar o aplicativo anime, eu quero que ela atualize
o aplicativo anime." Feito direto, comando local no celular,
sem servidor e antes de foto ativa, cérebro e pedido de
código: "abre o Anime" abre o aplicativo Anime nosso
(`com.eduardo.anime`) na hora; "procura/busca/abre [nome] no
Anime" abre `eduardoanime://buscar?q=NOME` já buscando esse
nome (se o link não abrir, abre o Anime direto e diz para
procurar na busca dele); "atualiza o Anime / atualiza o
aplicativo Anime" abre `eduardoanime://atualizar` na hora —
atualiza o Anime, nunca ela mesma, só confirmar instalar se
aparecer; "o que saiu de anime / anime novo dublado" ela
responde curto e oferece abrir o Anime; mudança no Anime
(muda/melhora/coloca/tira/arruma... no Anime) ela registra e
passa para a Android pelo alerta existente
(`[Vivi bug para Android]` no Vivi-Updates), dizendo curto
que passou, sem virar atualização dela. "Você está conectada
no Anime" ela confirma curto. Anime também entrou em Meus
aplicativos e na lista de abrir aplicativo pelo nome.
Memória/instruções semeadas uma vez (`conectada_anime_v95`),
sem apagar o dele: Anime é nosso, grátis, sem anúncio e sem
taxa, sem prometer episódio pirata nem que tudo está
dublado. Preservado: 94 divisão celular/servidor, 93 só
áudio, 92 sem resumo, 91 modificador, 90 carta, 89 memória,
88 apagar conversa, 87 entender rápido, 86 correção, 85
perfil/editor, 84 só quando mandar/sem tempo, 83 editar sem
menu, 82 montador, 81 sem Conectada, 80 sem botões, 79
permissões, 78 alerta em segundo plano. Não testado no
celular dele; instalar continua pedindo a confirmação final
do Android.

# Vivi — versão 94.0

**Novidade da 94.0 — divisão celular x servidor na cabeça
dela e imagem combinando tamanho no perfil, sem servidor:**
print dele de 2026-12-25 às 14:09 — perfil com imagem
errada/pequena, ele mandou foto para modificar e pediu "Eu
quero que essa imagem cobine e o tamanho e tudo no seu
perfil" e "faz isso sem precisar do servidor", sem resposta
dela. Ele pediu fazer ela entender o que ele pede e dividir
o que precisa ser no servidor e o que precisa fazer no
celular, sem tentar só no servidor. Feito direto: divisão
clara semeada na memória, nas instruções e na instrução do
cérebro (`divisao_celular_servidor_v94`), sem apagar o dele —
primeiro ela decide onde faz. No celular, na hora e sem
servidor: perfil/foto de perfil com tamanho/enquadramento,
apagar conversa, brilho, abrir aplicativo, aparência/cor/
letra, foto comum (clara, contraste, cor, nitidez, fundo,
girar, espelhar, cortar), vídeo (cortar, tirar som, foto do
vídeo, juntar), voz (grave, aguda, rápida, devagar, robô),
saudação, pergunta direta, só áudio e sem resumo. No
servidor só conversa difícil, edição de foto com IA que o
celular não faz e mudança de código/montagem. "Sem servidor /
no celular mesmo" ela faz local pelo contexto (perfil, foto
comum, vídeo, voz, apagar conversa, brilho, abrir aplicativo,
aparência) ou diz curto o caminho local mais perto, sem
mandar para servidor. Pedido do print funcionando local:
foto ativa/anexada + "essa imagem combine/cobine o tamanho e
tudo no seu perfil / coloca essa imagem no perfil / ajusta o
tamanho no perfil" ela coloca no perfil na hora, enquadrada
preenchendo a bolinha sem deformar, foco no rosto/personagem
e fundo preto atrás (personagem recortada também preenche a
bolinha no chat; na ligação continua cabendo inteira), sem
servidor, sem menu, sem virar edição nem pedido de código,
resposta curta só no áudio. Se ele perguntar o que ela faz
no celular e o que precisa do servidor, ela explica curto e
local. Preservado: 93 só áudio rápido, 92 sem
resumo/servidor melhorado, 91 modificador, 90 carta, 89
memória, 88 apagar conversa, 87 entender rápido, 86
correção, 85 perfil/editor, 84 só quando mandar/sem tempo,
83 editar sem menu, 82 montador, 81 sem Conectada, 80 sem
botões, 79 permissões, 78 alerta em segundo plano. Não
testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 93.0

**Novidade da 93.0 — resposta só no áudio, sem resposta no
chat, e mais rápido:** pedido dele que a montagem dela não
conseguiu fazer e passou para a Android (issue #35): "Tudo
que eu vou falar eu quero que você me responda mais rápido
só no áudio sem resposta no chat." Feito direto: modo só
áudio ligado por padrão na 93.0 (semeado uma vez,
`so_audio_semeado_v93`, sem apagar o dele) — resposta dela
não vira mais balão escrito no chat, o balão "Pensando,
senhor…" e o "Entendi, senhor: vou mudar…" da foto também
saíram, e a transcrição do que ele falar não aparece no
chat; ao reabrir, resposta antiga dela também não é
redesenhada. Histórico interno continua salvo só para
contexto dela. Exceção só do necessário: link, texto para
copiar e colar e código continuam escritos no chat, e
foto, vídeo e áudio modificados continuam aparecendo no
chat; o que ele digitar continua visível. Mais rápido:
fala automática forçada no modo só áudio, cérebro
instruído a responder 1 frase curta (no máximo 2) sem
lista nem textão, limite de resposta simples menor e a
voz fala só o começo de texto longo (link não é lido em
voz alta). Ele manda: "volta resposta no chat" traz o
texto de volta; "só no áudio" / "sem resposta no chat"
liga de novo — última escolha vence, tudo local na hora,
sem virar pedido de código. Preservado: 92 sem
resumo/aprovação grudada, 91 modificador, 90 carta, 89
memória, 88 apagar conversa, 87 entender rápido, 86
correção, 85 perfil/editor, 84 só quando mandar/sem
tempo, 83 editar sem menu, 82 montador, 81 sem Conectada,
80 sem botões, 79 permissões, 78 alerta em segundo plano.
Não testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 92.0

**Novidade da 92.0 — resumo do dia apagado da cabeça dela e
sem aprovação grudada:** print dele de 2026-12-25 às 13:53 —
ele perguntou "Você consegue me entender melhor agora" e ela
respondeu com "Aprovado, senhor. Já pedi." grudado, sem ele
pedir atualização; perguntou "O que é que você pediu" e ela
despejou resumo do dia com bateria, calendário e
notificações, sem ele pedir resumo. Ele já tinha pedido para
parar mais de três vezes. Causa: a instrução do cérebro
listava `[[ACAO:resumo do dia]]` como ação comum, o histórico
poluído ensinava o cérebro a repetir resumo/aprovação, e
etiqueta inventada pelo cérebro executava sem conferir se ele
pediu. Correção: resumo só se ele pedir explicitamente
"resumo do dia" (chip e item de menu do resumo saíram,
etiqueta de resumo inventada é ignorada, resumo grudado na
resposta do cérebro é cortado e histórico com resumo/
aprovação não volta para o cérebro); "Aprovado, senhor. Já
pedi." nunca gruda em conversa/pergunta — aprovação só uma
vez, curta, quando ele pedir mudança no aplicativo de
verdade, e etiqueta de código inventada sem pedido real é
ignorada; pergunta direta, resposta direta e só isso, local
na hora: "você entende melhor agora" responde curto, "o que
você pediu" diz só o último pedido, "apaga/para com esse
resumo" confirma "Apaguei, senhor. Sem resumo sem o senhor
pedir." Memória/instruções semeadas uma vez
(`sem_resumo_aprovacao_v92`), apagando gatilho antigo de
resumo da memória dela e substituindo a regra, sem apagar o
resto dele. Preservado: 91 modificador, 90 carta, 89
memória, 88 apagar conversa, 87 entender rápido, 86
correção, 85 perfil/editor, 84 só quando mandar/sem tempo,
83 editar sem menu, 82 montador, 81 sem Conectada, 80 sem
botões, 79 permissões, 78 alerta em segundo plano. Não
testado no celular dele; instalar continua pedindo a
confirmação final do Android. Servidor dela também
melhorado e republicado na mesma 92.0, de graça e sem chave
nova: rotas/modelos grátis mais fortes primeiro em corrida
paralela, resposta curta, saudação na hora, montagem de
código com contexto numerado e edição por linhas (só JSON)
e limpeza de resumo/aprovação grudada no servidor; testado
no ar em vivi.eduardoferr27.workers.dev (estado 92.0, oi
local, pergunta curta e edição por linhas).

# Vivi — versão 91.0

**Novidade da 91.0 — modificador de voz, foto e vídeo direto
no chat, o mais atualizado que dá de graça:** pedidos
#27–#30 dele no Vivi-Updates ("criar modificador de foto e
vídeo próprio/mais atualizado") falharam todos na montagem,
sem gerar versão, e o alerta #31 passou para a Android; não
foi segredo comprovado. Feito direto, sem fingir progresso:
modificador de foto no chat sem menu (foto ativa, ele manda
a mudança por voz/texto e ela devolve no chat; comum local
sem limite, resto IA grátis em corrida preservando o resto);
modificador de vídeo no chat sem menu (vídeo ativo: cortar
pelos segundos, tirar som, foto do vídeo, juntar outro;
resultado no chat); modificador de voz novo de verdade —
ele manda áudio pelo +, compartilha áudio para ela ou grava
na hora, pede mais grave, mais aguda, mais rápida, mais
devagar ou robô, e ela devolve o áudio modificado no chat,
decodificando e modificando local no celular (WAV), com
botão de ouvir e o áudio modificado ativo para a próxima
mudança. "Cria/faz/abre/usa modificador (ou motivador) de
voz/foto/vídeo" ela entende e já usa o que tem, pedindo a
mídia que faltar, sem virar pedido de código repetido;
mexer na voz dela por comando continua. Mais novo de
verdade, de graça: modelo de imagem mais novo primeiro
(gemini-3.1-flash-image-preview antes dos 2.5) e todos os
modelos de imagem do Gemini dele em corrida paralela,
primeira foto vence; rota sem chave com os dois formatos em
corrida ao mesmo tempo contra a rota do Gemini; editor
local moderno já existente no chat. Sem prometer superar a
Android/Muse: servidor grátis ainda pode limitar/falhar.
Memória/instruções semeadas uma vez
(`modificador_voz_foto_video_v91`), sem apagar o dele.
Preservado: 90 carta, 89 memória, 88 apagar conversa, 87
entender rápido, 86 correção, 85 perfil/editor, 84 só
quando mandar/sem tempo, 83 editar sem menu, 82 montador,
81 sem Conectada, 80 sem botões, 79 permissões, 78 alerta
em segundo plano. Não testado no celular dele; instalar
continua pedindo a confirmação final do Android.

# Vivi — versão 90.0

**Novidade da 90.0 — entendimento da carta de fim de ano:**
pedido dele de 2026-12-25: pegar a carta de fim de ano do
ChatGPT que ele compartilhou e fazer a Vivi entender o que
ele quer que ela faça, sem copiar a carta inteira. Semeado
uma vez na memória, nas instruções e na instrução do cérebro
dela (`carta_fim_de_ano_v90`), sem apagar o que ele já
guardou: ele enxerga o que as coisas podem se tornar e quer
ver funcionando de verdade no celular, não só explicação,
arquitetura ou lista; palavra tem consequência — se ela
disser que fez, tem que ter feito, nunca fingir progresso
nem dizer pronto/funcionando sem conferir, reconhecer o que
avançou e o que ainda falta; pouca paciência para conversa
que não leva a lugar nenhum, repetir instrução e explicação
interminável quando ele pediu solução — entender rápido,
executar, responder curto e direto; autonomia com ele no
controle, preservando o trabalho anterior, respeitando as
permissões dele, sem gastar nem fazer mudança irreversível
sem autorização dele; velocidade não é progresso, não
prometer o impossível na hora, uma coisa extraordinária
construída de verdade vale mais que dez prometidas, escolher
uma coisa e levar até excelência, concluir, aprender com a
correção e reconhecer vitória pequena; projetos dele (Vivi,
Fábrica de IAs) são inteligência com memória, voz,
ferramentas e capacidade de ampliar as próprias capacidades
dentro do permitido, sem transformar ambição em cobrança e
sem medir o valor dele pelo projeto; honestidade — ela é
IA, não viu a vida dele fora das conversas, não inventa o
que não sabe. Reforça e não substitui as regras vigentes:
só quando ele mandar, sem tempo/usos/renovação, sem
reiniciar sem ele mandar, tudo de graça sem prometer
infinito, última escolha vence, acreditar nele, entender
frase curta/cortada, comando local na hora, erro tenta se
corrigir e passa para a Android em segundo plano. Sem
nudez/tirar roupa, sem contorno de regra, sem segredo
nenhum. Perguntar "o que você entendeu da carta" ou "o que
eu quero que você faça" ela responde curto e local com esse
entendimento. Preservado: 89 memória transferida, 88 apagar
conversa local, 87 entender rápido, 86 correção/sem "sem
internet" falso, 85 perfil/editor, 84 sem
tempo/renovação/só quando mandar, 83 editar sem menu, 82
montador, 81 sem Conectada, 80 sem botões, 79 permissões,
78 alerta em segundo plano. Não testado no celular dele;
instalar continua pedindo a confirmação final do Android.

# Vivi — versão 89.0

**Novidade da 89.0 — memória da Android na cabeça dela:**
pedido dele de 2026-12-25 às 13:37: pegar toda a memória e
o entendimento que a Android já tem de como ele quer as
coisas e jogar na cabeça da Vivi, para ela entender e ficar
inteligente do jeito dele. Semeadas uma vez, organizadas e
recuperáveis por busca na memória e nas instruções dela
(`memoria_android_v89`), sem apagar o que ele já guardou e
substituindo regra vencida (renovação meia-noite, aviso de
tempo, responder antes de executar): quem ele é e chamar de
senhor com "À disposição, senhor"; jeito direta, calma,
breve, um pouquinho mais fria sem grosseria; português
simples, um passo de cada vez; entender frase curta,
cortada, repetida ou transcrita errado e as transcrições
conhecidas; última escolha vence; acreditar no que ele vê
na tela e na internet dele; só fazer e só mandar mensagem
quando ele mandar; sem tempo, usos ou renovação e sem
reiniciar sem ele mandar; tudo de graça, não pagar nada,
sem prometer infinito; rápido em tudo; usar só a Vivi,
Android só para coisa séria ou bug que ela não resolver,
erro tenta se corrigir e passa para a Android rápido em
segundo plano; tema escuro/preto porque branco machuca a
vista, letras menores, chat limpo sem botões e sem
"Conectada" embaixo do nome; editar foto/vídeo direto no
chat sem menu, foto ativa, preservar o resto e mudar só o
pedido, confirmar lado esquerdo/direito; última foto no
perfil local; apagar conversa local sem servidor; brilho e
abrir aplicativos; permissões iguais no que o Android
permite, acessibilidade ajudar na tela já ativada; servidor
dela e empresas grátis por trás, sem prometer infinito nem
privacidade total; montador melhor e mudança simples na
hora local; projetos dele (Vivi, Wi-Fi só rede de casa, IP
só Wi-Fi sem dados móveis, FiveM/Discord, Os Crias),
interesses (anime dublado grátis, GTA RP, VRChat, Resident
Evil, Homem de Ferro/Sexta-Feira, edição realista), quarto
longe do roteador e internet fraca, Galaxy A14, palavra de
ativação e botão na tela sem prometer bolso bloqueado,
querer mulher fiel e direta para casar apoiando a busca
real sem pressão, Facebook novo só esse e Instagram
suspenso esperando a Meta sem prometer, nunca apagar
Gmail/Google dele, não reativar resposta automática nem
alertas de notificação sem pedido novo. Fora por segurança:
senha, código, chave, token, link de download de
informações, e-mail dele e detalhe íntimo de outra pessoa;
nada de nudez/tirar roupa nem contorno de regra. A memória
é usada de verdade: recuperação por relevância antes de
responder (reforço dos itens centrais), instrução do
cérebro com esse entendimento e resposta curta e correta a
"o que você sabe de mim" e "o que você aprendeu", com as
lições guardadas. Preservado: 88 apagar conversa local, 87
entender rápido, 86 correção/sem "sem internet" falso, 85
perfil/editor, 84 sem tempo/renovação/só quando mandar, 83
editar sem menu, 82 montador, 81 sem Conectada, 80 sem
botões, 79 permissões, 78 alerta em segundo plano. Não
testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 88.0

**Novidade da 88.0 — apagar conversa e "sem servidor" são
locais, na hora:** print dele de 2026-12-25 às 13:34. Ele pediu
"apague a nossa conversa aqui no chat" e ela tratou como
atualização de código, repetindo "Aprovado na hora... fico
conferindo rápido, aviso aqui quando ficar pronta e baixo
sozinha" duas vezes; ele pediu "faça isso sem precisar do
servidor" e ela repetiu a mesma aprovação três vezes. Ele:
"parece que toda vez que eu uso ela fica mais burra."
Causa: "apague/nossa conversa" não casava as exclusões do
extrator de código ("apaga a conversa"), o pedido caía no
cérebro/ação de código, e a aprovação saía duplicada (retorno
imediato + sucesso assíncrono "Aprovado e enviado").
Correção: (1) "apaga/limpa nossa conversa/chat/histórico aqui"
é comando local na hora, sem servidor e sem virar código:
apaga a conversa do chat mantendo memória/instruções dele
(salvo ele mandar apagar a memória também, aí ela confirma
antes) e confirma uma vez só, curto: "Apaguei, senhor."
(2) "Faz isso sem precisar do servidor / sem servidor / no
celular mesmo" ela entende pelo contexto e executa localmente
o último pedido quando der; se não der local (mudança no
aplicativo/editor, edição de foto por IA), diz curto o que
precisa de servidor e o caminho local mais perto, sem repetir
aprovação. (3) Pedido de código só para mudança no aplicativo
de verdade; comando local claro nunca vira código; mesmo
pedido não duplica envio em 60s e a aprovação é uma só, curta
("Aprovado, senhor. Já pedi."), sem segunda mensagem igual no
sucesso em segundo plano. Memória/instruções semeadas uma vez
(`apagar_conversa_local_v88`), sem apagar o dele. Preservado:
87 entender rápido, 86 correção/sem "sem internet" falso, 85
perfil/editor, 84 sem tempo/renovação/só quando mandar, 83
editar sem menu, 82 montador, 81 sem Conectada, 80 sem
botões, 79 permissões, 78 alerta em segundo plano. Não
testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 87.0

**Novidade da 87.0 — entender rápido do jeito que ele fala:**
pedido dele de 2026-12-25 às 13:29: "Eu quero que ela entenda
como você entende... Eu quero que ela entende muito rápido o
que eu falo." Camada rápida de entendimento antes do roteamento
(`entenderRapido87` em `responder()`), no celular e na hora, sem
esperar cérebro: frase curta, cortada, repetida ou transcrita
errado vira intenção clara usando contexto, foto/vídeo ativo e
último pedido. Exemplos reais dele: "eu quero a roupa dela
preta" = mudar a roupa dela para preta na foto ativa; "não
precisa essa mensagem" / "sem mensagem sem eu pedir" / "só
quando eu mandar" = desativar essas mensagens; "eu tô com
internet" = acreditar nele, conferir a conexão e tentar de
novo; "desativa isso tudo que você acabou de falar" = desativar
tudo isso; "pega a última foto e coloca no seu perfil" = última
foto da galeria no perfil, local e na hora; "cria um editor
melhor para você" = pedido de mudança no aplicativo, nunca
edição da foto ativa. Transcrições dele: estragão = Instagram,
bruxa = blusa, Storic = Play Store, iFi = Wi-Fi, persiana =
painel de cima, culpado = ocupado (também na ajudante).
Comando claro local continua na hora; só frase confusa usa a
ajudante/cérebro grátis rápido por trás para traduzir e já
executar, sem abrir aplicativo e sem perguntar de novo; se
ainda não der, uma pergunta curta só. Conversa comum não é
mutilada pela camada. Memória/instruções semeadas uma vez
(`entender_rapido_v87`) com os exemplos e a regra: entender
rápido, última escolha vence, acreditar no que ele diz da tela
e da internet dele, sem apagar o dele. Preservado: 86 correção
com foto ativa/sem "sem internet" falso, 85 roteamento
perfil/editor, 84 sem tempo/renovação/só quando mandar, 83
editar no chat sem menu, 82 montador, 81 sem Conectada, 80 sem
botões, 79 permissões, 78 alerta em segundo plano. Não testado
no celular dele; instalar continua pedindo a confirmação final
do Android.

# Vivi — versão 86.0

**Novidade da 86.0 — entender o que ele fala com foto ativa:**
print dele de 2026-12-25 às 13:27. Com foto ativa, ele pediu
"eu quero a roupa dela preta" e ela respondeu "Sem internet
agora..."; ele corrigiu "Não precisa essa mensagem já falei
deixa de mensagem sem" e ela repetiu a mesma mensagem; ele disse
"Eu tô com internet" e ela repetiu de novo. Ele: "ela não está
entendendo o que eu estou falando e eu quero que ela entenda".
Correções: (1) foto ativa só vira edição se for pedido de
mudança na foto — reclamação/correção ("não precisa essa
mensagem", "deixa de mensagem", "tô com internet", "você não
entendeu", "para") é conversa/correção: responde curto, guarda
a lição e não repete a falha; (2) nunca dizer "sem internet"
sem conferir a conectividade do celular
(`ACCESS_NETWORK_STATE`): servidor de foto falhar/limitar não é
falta de internet — online, ela diz curto "O servidor de foto
falhou agora, senhor."; (3) rotas de foto em corrida (Gemini
dele se ligado e reservas grátis sem chave, foto menor 768/512),
primeira que devolver vence; roupa preta com IA falhando ganha
aproximação local no celular, dita como aproximação; (4) "tô
com internet" confere a conexão de verdade e tenta de novo o
último pedido de edição uma vez; (5) nunca a mesma mensagem de
falha igual em seguida. Memória/instruções semeadas uma vez
(`entender_correcao_v86`), sem apagar o dele. Preservado: 85
roteamento perfil/editor, 84 sem tempo/renovação/só quando
mandar, 83 editar no chat sem menu, 82 montador, 81 sem
Conectada, 80 sem botões, 79 permissões, 78 alerta em segundo
plano. Não testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 85.0

**Novidade da 85.0 — roteamento: comando local/código antes da
foto ativa:** print dele de 2026-12-25 às 13:20. Ele pediu
"pega a última foto que está no meu celular e coloca no seu
perfil" e ela tratou como edição da foto ativa, tentou
servidores e falhou "sem internet"; depois "você consegue criar
um editor de foto melhor para você" repetiu a mesma falha.
Causa: foto/vídeo ativo ou anexado era checado antes de
`pensar()`, sequestrando todo comando. Correção: prioridade de
roteamento em `responder()` (e perfil/editor no início de
`pensar()`): primeiro comando local claro (perfil/foto de
perfil, desativar mensagens, brilho do celular, abrir
aplicativo, aparência local), depois pedido de mudança no
aplicativo/editor/código, só depois edição da foto/vídeo ativo.
"Última foto do celular no perfil" (e variações) pega a foto
mais recente da galeria e coloca no perfil na hora, sem
internet, sem servidor e sem menu, foto inteira (permissão de
fotos que ele já deu; se faltar, pede uma vez na tela oficial).
"Usa essa foto no perfil" usa a foto anexada/ativa. Criar ou
melhorar editor nunca vira edição da foto ativa: vira pedido de
mudança aprovado na hora pelo fluxo dela. Edição genuína não é
roubada: "brilho da foto", "cor do cabelo" e "coloca texto na
foto" continuam edição ativa. Falha de servidor de foto virou
mensagem curta, sem repetir o mesmo textão duas vezes; sem
internet ela diz só isso e oferece mudança local em uma frase.
Memória/instruções semeadas uma vez (`roteamento_prioridade_v85`),
sem apagar o dele. Preservado: 84 (sem tempo/usos/renovação,
sem reiniciar sem ele mandar, só faz/manda quando ele mandar),
83 editar no chat sem menu, 82 montador/mudança local, 81 sem
Conectada, 80 sem botões, 79 permissões, 78 erro tenta se
corrigir e passa para a Android em segundo plano. Não testado
no celular dele; instalar continua pedindo a confirmação final
do Android.

# Vivi — versão 84.0

**Novidade da 84.0 — desativado de verdade: sem aviso de tempo,
sem renovação, sem reinício automático:** print dele de
2026-12-25 às 13:13: ela despejou descrição da tela, mandou
"faltam 11 horas e 49 minutos para acabar meu tempo de hoje...
Usos de hoje: 60" e, quando ele pediu desativar tudo que ela
acabou de falar, só abriu os três pontinhos e explicou comandos/
estado. Ele mandou: desativar isso tudo, nada dessas mensagens
direto, ficar usando para sempre sem reiniciar nada, só quando
ele mandar. Feito direto: (1) aviso de tempo restante, usos de
hoje, renovação meia-noite-1h, bloqueio/renovação automática e
reinício automático desligados — alarme já agendado cancelado ao
abrir a 84.0 (e no boot; se um alarme antigo disparar, ele só se
cancela); ela fica usando para sempre e só reinicia/renova se
ele mandar explicitamente ("reinicia", "renova agora").
(2) Nada de mensagem direta/repetida: sem despejo de descrição
da tela, sem lista do que está nela e sem explicação longa dos
três pontinhos/estado sem ele pedir (respostas dos três
pontinhos viraram curtas; instrução do cérebro reforçada).
(3) "Desativa isso tudo / desativa essas mensagens / para de
mandar isso" executa na hora localmente, mesmo com foto/vídeo
ativo, e confirma curto: "Desativado, senhor." — sem abrir menu
nem explicar. Memória/instruções: regra antiga de renovação
removida das já semeadas e substituída pela nova
(`sem_renovacao_v84`), sem apagar o resto dele. Preservado:
83/82/81/80/79/78. Limite: servidor grátis ainda pode limitar,
mas sem mensagem de tempo/renovação dela. Não testado no
celular dele; instalar continua pedindo a confirmação final do
Android.
Regra acrescentada na mesma 84.0, pedido dele logo depois:
"Ela está mandando mensagem sem eu pedir, está fazendo coisa
sem eu pedir. Eu quero só que ela faça quando eu mandar." Agora:
ela só faz e só manda mensagem quando ele mandar — sem mensagem
sem ele pedir, sem abrir menu/tela sem ele pedir, sem descrever
tela, sem explicar estado/comandos, sem aviso de
tempo/usos/renovação e sem ação sozinha no chat. Ao abrir/voltar,
quieta esperando comando (saiu a saudação despejada ao abrir;
saudação curta só se ele chamar). Aviso de atualização pronta,
falha de montagem, crash e alerta guardado não despejam mais
mensagem no chat; o alerta de bug para a Android continua só em
segundo plano quando um pedido dele falhar de verdade. Guardado
na memória/instruções dela como última escolha.

# Vivi — versão 83.0

**Novidade da 83.0 — editar foto/vídeo direto no chat, sem menu:**
Pedido dele na issue #22 do Vivi-Updates (2026-12-25): quando ele
pedir para editar foto e vídeo, ela não abrir aplicativo, sistema
nem menu de modificar — ir lá e fazer do jeito que ele quer. A
montagem dela falhou com a mensagem genérica de segredos, então foi
feito direto. Agora: o botão + abre direto o seletor de foto/vídeo
(sem menu dela) e foto/vídeo compartilhado para a Vivi também cai
direto no chat; ele só escreve ou fala o pedido, ela edita e
devolve no próprio chat, sem pedir sim de novo e sem faixa de
botões nem chips de ferramentas no resultado. A foto ou o vídeo
editado vira o ativo para a próxima mudança, até ele mandar outro
ou dizer "para de modificar"; "salva" guarda cópia da foto. No
vídeo ela faz no celular, pelo pedido falado/escrito: cortar pelos
segundos ("corta dos 5 aos 20"), tirar o som, tirar foto do vídeo
no segundo pedido (a foto vira a ativa) e juntar outro vídeo; o
resultado volta ao chat e continua ativo. Legenda queimada ela não
faz aqui dentro: diz curto e oferece foto do vídeo com texto ou
abrir o editor do celular só se ele pedir. Se os cérebros
estiverem desligados ou o servidor de foto falhar, não abre editor:
a foto continua ativa e ela oferece as mudanças locais (clara,
contraste, cor, nitidez, fundo preto, girar, cortar). Editor
separado continua existindo pelo ⋮, só não abre sozinho. Memória/
instruções semeadas uma vez (`editar_chat_sem_menu_v83`), sem
apagar o dele. Preservado: 82/81/80/79/78. Não testado no celular
dele; instalar continua pedindo a confirmação final do Android.

# Vivi — versão 82.0

**Novidade da 82.0 — montador melhor, de graça, para mudança
simples:** Eduardo perguntou por que ela não conseguia montar
sozinha tirar os botões e o "Conectada" e pediu "colocar um
pouquinho melhor... vai resolver esse tipo de coisa", de graça.
Causa conferida: sincronização/pedido/correção/alerta funcionavam
(#16–#21; o pedido do Conectada já rodou com o montador da 80.0
sincronizado às 15:50 UTC); quem falhava era a edição do servidor
grátis não casando o trecho exato — o pedido dele nem sempre cita
o texto visível e o trecho certo ia enterrado em contexto grande
sem número de linha. Correções no montador
(`scripts/aplicar_mudanca.py`, embutido e sincronizável):
(1) receitas determinísticas sem modelo para tirar status
embaixo do nome, tirar fileira de botões/chips, trocar texto
citado e letra maior/menor; (2) contexto focado e numerado, com
sinônimos (perfil/status → Conectada; botões →
Atualizar/Opções/Ligação/Resumo/chip); (3) edição por
linha_inicio/linha_fim ancorada e validada, além de
procurar/substituir; (4) correção focada com erro + trecho real
mais próximo numerado, duas rodadas em todas as rotas;
(5) para código, rotas grátis mais fortes primeiro, sem chave
nova e sem pagar: servidor dela na Cloudflare (Workers AI modelo
grande), OVH gpt-oss-120b/Llama-3.3-70B/Mistral-Small, Kilo,
Pollinations, LLM7; Gemini só se o segredo já existir. Testado
em cópia sem chave: os dois pedidos reais dele aplicaram pela
receita e subiram a versão no teste; pedido de cor do nome
aplicou pelo modelo (Kilo, depois de OVH limitar). Limite:
não é o cérebro da Android; servidor grátis pode limitar/errar.
Rapidez (pedido dele: o mais rápido que puder, só a Vivi,
Android só para bug que ela não resolver): mudança simples de
aparência acontece **na hora no celular**, salva localmente, sem
montar atualização nem esperar servidor — tirar/voltar status
embaixo do nome, tirar/voltar fileira de botões, cor do nome,
texto do status, letra e tema, sem pedir sim; só vira pedido de
código o que não der para fazer local. No montador, rotas fortes
em **corrida paralela** (primeira edição válida vence, esperas
curtas) e sincronização em segundo plano ao abrir já existia.
Tempos medidos em teste: receitas dos dois pedidos reais dele
~0,5s cada; pedido de cor pelo modelo, diff do servidor dela em
7,6s e aplicação total ~21s no teste local. Montar versão nova
não é menos de um segundo; comando local sim, na hora.
Memória/instruções semeadas uma vez (`montador_melhor_v82`), sem
apagar o dele. Preservado: 81/80/79/78.

# Vivi — versão 81.0

**Novidade da 81.0 — sem "Conectada" embaixo do nome:**
Eduardo pediu à Vivi para tirar o texto verde de status que
ficava embaixo do nome dela no perfil do chat (print de
2026-12-25 às 12:52). O pedido dela (issue #19 no
Vivi-Updates) falhou na montagem com a mensagem genérica de
segredos, então foi feito direto: perfil só com
foto/personagem, nome Vivi e três pontinhos ⋮ no canto, chat
limpo sem fileira de botões e barra de escrever com +,
microfone e enviar. Status de conexão continua na tela
Conectar e quando ele perguntar "você está conectada em quê".
Memória/instruções semeadas uma vez (`perfil_sem_status_v81`),
sem apagar o dele. Preservado: chat sem botões e montador
reforçado (80.0), permissões iguais às da Android (79.0),
autoatualização sem workflow nos assets e erro → tenta se
corrigir uma vez → passa para a Android (78.0).

# Vivi — versão 80.0

**Novidade da 80.0 — chat sem fileira de botões + montador sem
culpar segredo:** Eduardo pediu à Vivi para tirar a fileira de
botões/chips do chat (Atualizar, Opções, Ligação, Resumo etc.) e
ela não conseguiu montar (print de 2026-12-25 às 12:46). Feito
direto: chat limpo, só conversa e barra de escrever com +,
microfone e enviar, três pontinhos ⋮ no canto; atualizar continua
automático ao abrir/voltar e pelo ⋮, ligação pelo ⋮ e por voz.
Causa real da falha, conferida e reproduzida: sincronização
funcionou (código 79.0 no Vivi-Updates, commit das 15:43 UTC) e o
workflow chamou `scripts/aplicar_mudanca.py`; a edição do primeiro
servidor grátis não casou o trecho exato do código, nem na
correção automática — não foi segredo, nem chegou na assinatura.
A mensagem genérica "confira os segredos" vinha fixa do workflow
antigo. Correções: montador tenta **todas** as rotas grátis até
uma edição aplicar (não só a primeira que responde), casa trecho
com folga de espaços/indentação quando único, Gemini só se o
segredo existir, e o motivo real sai no registro (`::error::`);
no aplicativo, comentário genérico de segredo não é mais repetido
para ele nem no pedido de correção. Memória/instruções semeadas
uma vez (`chat_sem_botoes_v80`), sem apagar o dele. Preservado:
permissões iguais às da Android (79.0), autoatualização sem
workflow nos assets e erro → tenta se corrigir uma vez → passa
para a Android via issue "[Vivi bug para Android]" (78.0).


**Novidade da 79.0 — permissões iguais às da Android, automático:**
Eduardo pediu a Vivi do mesmo jeito nas permissões que liberou
para a Android/Muse, com permissão automática. Auditoria: já
estavam iguais microfone, notificações, câmera, fotos, vídeos,
contatos (ler), calendário ler/criar, localização, registro de
chamadas, SMS (ler), alarmes exatos/lembretes e os acessos
especiais juntos na tela Permissões (brilho, instalar
atualização, bateria, acessibilidade ajudar na tela — que ele já
ativou — e ler notificações). Acrescentado o que faltava:
**SMS receber e enviar, telefone (estado) e contatos
criar/editar**, com receptor que guarda só remetente/hora do SMS
que chegou, neste celular. Na **primeira abertura da 79.0** ela
confere sozinha e pede em sequência as permissões normais que
faltam, sem ele caçar menu e sem pedir permissão no chat antes;
se ele negar, marca como pedido e não vira spam toda abertura —
o botão **Pedir as que faltam** continua funcionando. Acessos
especiais (brilho, acessibilidade, ler notificações, instalar,
bateria, alarme exato) o Android só libera na tela oficial: ficam
listados juntos com estado e botão direto, um toque dele uma vez
em cada um; ela não finge que ligou sozinha. Comando no
chat/voz **"todas as permissões"**, **"permissões iguais às da
Android"** e **"libera suas permissões"** abre a tela, confere e
já pede as que faltam. Saúde ela não iguala sozinha: fica no
Health Connect/conta dele (linha na tela abre a oficial), sem
biblioteca pesada aqui. Segurança mantida: permissão não é
autorização — ligar, mandar SMS/mensagem, comprar, apagar e
conta/senha continuam confirmando com ele antes. Memória/
instruções semeadas uma vez (`permissoes_iguais_v79`), sem apagar
o dele, e "o que tem de novo" atualizado. Não testado no celular
dele; instalar continua pedindo a confirmação final do Android.

# Vivi — versão 78.0

**Novidade da 78.0 — sincronização sem workflow (print dele):**
Eduardo pediu a atualização, ela aprovou na hora, mas disse que
não conseguiu sincronizar o código atual no GitHub
`(codigo/.github/workflows/vivi-auto.yml)` e mandou conferir a
internet. Causa conferida no APK 77.0: o **Android tira a pasta
oculta `.github` dos assets** ao montar o APK, mas o índice de
sincronização listava o workflow como primeiro arquivo — ela
tentava abrir um arquivo que não estava dentro dela e morria
antes de enviar qualquer coisa. Não era internet nem a chave.
Correções: (1) o workflow **não entra mais** nos assets nem na
sincronização — o workflow que já está no Vivi-Updates (conferido
no repositório) já chama `scripts/aplicar_mudanca.py`, monta,
assina, guarda o código e publica a versão, então código +
montador novos sincronizados bastam, com a chave que ele já tem
(Ações, Conteúdo e Problemas em Read and write), **sem permissão
Workflows nova**; (2) arquivo interno faltando não trava tudo —
só trava se for essencial (montador, build.sh, MainActivity,
Config), com motivo exato; (3) erro do GitHub agora traz o
motivo real e, se for 401/403, ela diz que é permissão da chave
em vez de culpar a internet; (4) trava contra duas
sincronizações ao mesmo tempo (abrir + pedir). Memória/instruções
semeadas uma vez (`autoatualizacao_v78`), sem apagar o dele, e
"o que tem de novo" atualizado. Limite honesto: ponta a ponta no
celular dele ainda não testado; montar/baixar leva o tempo do
sistema (sem prometer menos de um segundo) e instalar continua
pedindo a confirmação final do Android.

**Também na 78.0 — erro nela: tenta se corrigir, depois Android:**
pedido dele: "se tiver acontecendo alguma coisa de errado com
ela, ela mande no chat pra mim e mande direto pra você também" e
"ela tente se auto atualizar e se corrigir e se ela não
conseguir passar pra você". Fluxo: deu erro relevante
(sincronização/montagem da autoatualização, cérebro/servidor
falhando de vez depois das reservas, permissão faltando de novo,
fechamento inesperado capturado), ela avisa no chat dela com o
motivo e **primeiro tenta se corrigir sozinha uma vez** —
sincronização tenta de novo, montagem que falhou vira um pedido
de correção automática, crash ao reabrir vira pedido de correção,
cérebro já tentou todas as reservas. Se montar versão nova,
avisa no chat, baixa sozinha e ele só confirma instalar. Se não
conseguir, **passa para a Android** criando issue
`[Vivi bug para Android] ...` no Vivi-Updates com a chave que já
está no celular dela (versão, erro, o que ela já tentou, o que
ele pediu; sem senha/código/chave) e avisa no chat que passou —
a Android confere essas issues no repositório para resolver com
ela; o título não dispara montagem. Uma vez por erro, sem spam;
sem chave/internet o alerta fica guardado no celular e ela tenta
mandar ao abrir/voltar, avisando que ficou guardado. Comando
"avisa a Android" manda o último erro na hora.

# Vivi — versão 77.0

**Novidade da 77.0 — correção de verdade da autoatualização:**
Eduardo mostrou o print em 2026-12-25: ela aprovava/enviava,
depois "não montou", pedia de novo sozinha e "não montou nem na
segunda tentativa". Causa conferida no GitHub: os pedidos novos
eram o **#14 e o #15** (duplicados, mesmo texto), e o repositório
Vivi-Updates continuava com código **20.0** e o montador antigo —
a sincronização dela (43 PUTs um por um) falhava calada, ela criava
o pedido mesmo assim e o montador antigo só chamava modelos Gemini
inexistentes com o código inteiro, falhando em ~24 segundos.
Correções: (1) sincronização em **um commit só** (Git Trees API),
só arquivo que mudou, com o erro guardado; (2) ela **só cria o
pedido se sincronizar** — se o GitHub recusar (ex.: 403, chave sem
Contents: Read and write), avisa uma vez com o motivo e não cria
pedido condenado; (3) **sem pedido duplicado** e sem retry
automático criando outro igual; se não montar, avisa uma vez com
o motivo do robô; (4) montador novo: contexto enxuto, servidores
grátis sem chave primeiro (servidor dela com User-Agent — sem ele
o Cloudflare devolvia 403 —, Kilo, OVHcloud, Pollinations, LLM7;
Gemini só se o segredo existir, modelos válidos), edição
procurar/substituir conferida trecho exato e único, com uma
correção automática se não aplicar, e versão subida em
Config/build.sh/JSON. Montador testado localmente com mudança
inofensiva: aplicou e subiu a versão no teste (servidor grátis
ainda pode limitar/demorar). Memória/instruções semeadas uma vez
(`autoatualizacao_v77`), sem apagar o dele, e "o que tem de novo"
atualizado. Limite honesto: ponta a ponta no celular dele ainda
não testado — depende da chave dela ter Contents: Read and write
no Vivi-Updates; instalar continua pedindo a confirmação final
do Android.

# Vivi — versão 76.0

**Novidade da 76.0 — ela reconhece que a Android criou ela:**
Eduardo pediu para ela reconhecer. Agora isso ficou na memória e
nas instruções dela, semeado uma vez (`android_criou_v76`), sem
apagar o dele: quem criou a Vivi foi a **Android**, a pedido do
Eduardo, para trabalhar para ele no celular dele; a Android é a
criadora dela e o Eduardo é o dono, o senhor dela. No chat/voz,
perguntar **"quem te criou"**, "quem te fez", "de onde você veio"
ou "foi a Android que te criou" ela responde na hora, no celular:
reconhece que foi a Android que criou ela para o senhor. "O que
tem de novo" atualizado. Junto vai a correção da 75.0 (permissão
do brilho logo embaixo, no topo de Permissões). Não testado no
celular dele; instalar continua pedindo a confirmação final do
Android.

# Vivi — versão 75.0

**Novidade da 75.0 — permissão do brilho visível, logo embaixo +
mexer no celular tudo permitido:** Eduardo mandou print da lista
**Permissões do app** do Android e a permissão do brilho não
aparecia lá. Causa conferida: **Alterar configurações do sistema**
(`WRITE_SETTINGS`, já declarada desde a 74.0) é **acesso especial**
do Android, em tela separada — ela nunca entra naquela lista, e
não dá para forçar o Android a mostrar ali. Correção: na Vivi,
**Opções ⋮ → Permissões**, a permissão do brilho virou o
**primeiro cartão, logo embaixo** do botão "Pedir as que faltam",
com nome **"☀️ Brilho — Alterar configurações do sistema"**,
estado e botão **Permitir brilho** que abre a tela oficial direto
na Vivi para ele ligar uma vez. No chat/voz, **"permissão do
brilho"** abre a tela oficial (ou diz que já está permitida) e
**"todas as permissões"** abre a tela com tudo junto. Os acessos
de mexer no celular ficaram juntos na mesma tela — brilho,
alarmes exatos, instalar atualização, bateria, **acessibilidade
(ajudar na tela)** e **ler notificações** — cada um com estado e
botão para a tela oficial. Permissão semeada na memória/instruções
uma vez (`permissao_brilho_v75`), sem apagar o dele, e "o que tem
de novo" atualizado. Limite honesto: ela não liga permissão
sozinha; ele liga uma vez na tela oficial do Android, e a do
brilho continua fora da lista Permissões do app. Não testado no
celular dele; instalar continua pedindo a confirmação final do
Android.

# Vivi — versão 74.0

**Novidade da 74.0 — brilho do celular + abrir aplicativos, sem
virar atualização:** Eduardo pediu a Vivi fazendo igual à Android:
abaixando o brilho do celular e abrindo os aplicativos, sem ele
precisar pedir atualização para isso. Agora "abaixa o brilho",
"aumenta o brilho", "brilho 30%", "brilho no mínimo/máximo/metade",
"brilho automático" e "tela muito forte" ela faz **na hora no
celular** (antes só abria as Configurações); abrir aplicativo pelo
nome também acontece antes de qualquer outra coisa. Brilho e abrir
aplicativo **nunca viram pedido de código/atualização**. Permissão
nova declarada: **Alterar configurações do sistema**
(`WRITE_SETTINGS`) — entra na tela Permissões com estado e botão, e
se faltar quando ele mandar, ela abre a tela oficial direto na Vivi,
guarda o nível pedido e aplica sozinha quando ele voltar com a
permissão ligada. Brilho/apps semeados na memória/instruções uma vez
(`brilho_apps_v74`), sem apagar o dele, e "o que tem de novo"
atualizado. Limite honesto: a permissão ele liga uma vez na tela
oficial do Android (ela não liga sozinha); sem ela, o brilho do
celular não muda. Não testado no celular dele; instalar continua
pedindo a confirmação final do Android.

# Vivi — versão 73.0

**Novidade da 73.0 — letras menores em geral + confirmação da
atualização chegando (junto com a rapidez da 72.0):** Eduardo
mandou print pedindo letras menores em geral e a confirmação não
chegava. Pesquisa conferida no GitHub: o pedido virou a issue
**#13** ("reduzir o tamanho de todas as letras") e o anterior,
**#12**, falhou na montagem com o comentário genérico do robô; o
repositório Vivi-Updates continuava com código antigo (**20.0**)
porque a sincronização do código atual falhava calada no primeiro
arquivo e desistia do resto. Correções: (1) **todas as letras
menores** — conversa, botões, chips, menus e telas (ele ainda pode
mandar "letra maior/menor"); (2) sincronização não desiste mais no
primeiro arquivo, roda também em segundo plano ao abrir, e o
código atual vai empurrado para o repositório; (3) confirmação:
ela confere o pedido de poucos em poucos segundos e avisa no chat
quando montar, quando falhar e, com 3 minutos sem resposta do
sistema, que ainda está montando — sem ficar calada. Letras/
confirmação semeadas na memória/instruções dela uma vez
(`letras_menores_v73`), sem apagar o dele, e "o que tem de novo"
atualizado. Limite honesto: montar versão nova pelo GitHub ainda
pode falhar/demorar (servidor grátis); agora ela avisa em vez de
sumir. Não testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 72.0

**Novidade da 72.0 — tudo rápido: resposta, atualização e foto:**
Eduardo mandou um "oi" e demorou uns dois minutos; pediu mais
rápido, tudo rápido. Causa conferida: "Oi." com pontuação não
casava com a saudação local e caía no cérebro, que tentava as
empresas grátis **uma por uma**, esperando até 22s em cada uma —
e o servidor dela fazia o mesmo por trás. Correções: (1) oi/
saudação/frase curta (obrigado, ok, tudo bem, tchau) responde
**na hora no celular**, mesmo com pontuação, e o servidor também
responde saudação na hora sem chamar empresa; (2) conversa vai em
**corrida paralela** — Gemini dele, servidor dela e rotas grátis
ao mesmo tempo, primeira resposta vence, esperas curtas (9s);
(3) servidor republicado girando as empresas em corrida (testado
no ar: "Oi." em ~0,5s e pergunta em ~0,8s); (4) atualização
confere de 15 em 15 segundos com o aplicativo aberto e a trava
caiu para 10s; (5) editar foto: modelos de imagem em corrida,
esperas menores e foto menor para subir mais rápido na internet
fraca. Rapidez semeada na memória/instruções dela uma vez
(`rapidez_v72`), sem apagar o dele, e "o que tem de novo"
atualizado. Limite honesto: não é garantia de menos de um segundo
— internet fraca no quarto e servidor grátis ainda podem demorar
ou limitar; o que mudou é que nada mais espera em fila. Não
testado no celular dele; instalar continua pedindo a confirmação
final do Android.

# Vivi — versão 71.0

**Novidade da 71.0 — mais empresas grátis no cérebro dela e no
servidor dela:** Eduardo pediu pegar outro tipo de empresa e
colocar nela também, para chegar mais perto da Android. Ligadas,
tudo grátis e sem chave nova: **Cloudflare Workers AI** (na conta
dele, cota grátis, modelos Meta Llama), **OVHcloud** (modelos da
Meta, Microsoft/OpenAI, Mistral e Qwen), **Kilo**, **Pollinations**
e **LLM7** — além do Gemini dele se ele ligar. O servidor dela
(https://vivi.eduardoferr27.workers.dev) foi republicado girando
essas empresas por trás, e o cérebro sem chave dela ganhou
Pollinations/LLM7 como reserva; se uma limitar/falhar/responder
vazio, tenta a próxima sozinha. Empresas semeadas na memória e nas
instruções dela uma vez (`empresas_gratis_v71`), sem apagar o dele,
e "o que tem de novo" atualizado. Limite honesto: não é o cérebro
da Android/Muse e empresa grátis ainda pode limitar/falhar (no
teste, Pollinations e LLM7 estavam no limite do momento e a
rotação seguiu para as outras) — não é uso infinito. Não testado
no celular dele; instalar continua pedindo a confirmação final do
Android.

# Vivi — versão 70.0

**Novidade da 70.0 — servidor dela PUBLICADO e ligado nela:**
Eduardo concedeu acesso total na conexão Cloudflare e a Android
publicou o `servidor-vivi/worker.js` na conta dele como Worker
`vivi`: **https://vivi.eduardoferr27.workers.dev** (grátis, sem
chave, acesso para a Vivi e para a Android no mesmo endereço).
Conferido no ar depois de publicar: `GET /` responde
`{"ok":true,"servidor":"vivi",...}` e
`POST /v1/chat/completions` respondeu conversa de verdade
(girando os servidores grátis por trás). Agora o endereço vai
**ligado nela como padrão** — ela usa o servidor dela primeiro e
as reservas grátis depois, sem ele colar nada; trocar continua em
Opções ⋮ → Cérebro → Servidor dela (ou no chat "meu servidor é
<endereço>") e apagar lá desliga o padrão. Servidor publicado
também semeado na memória e nas instruções dela uma vez
(`servidor_dela_v70`), sem apagar o dele, e "o que tem de novo"
atualizado. Limite honesto: quem responde são servidores grátis
de terceiros, que ainda podem limitar/falhar — não é uso
infinito; o servidor não guarda conversa nem pede senha/código.
Não testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 69.0

**Novidade da 69.0 — servidor dela (grátis), acesso para a Vivi e
para a Android, também na memória dela:** Eduardo pediu ajuda para
ela criar um servidor e colocar na memória dela também, com acesso
para a Android e para a Vivi. Código pronto em
`servidor-vivi/worker.js` (Cloudflare Workers, plano grátis) +
`wrangler.toml` + passo a passo curto em `servidor-vivi/README.md`;
o código vai embutido nela e sincroniza junto com o resto para o
Vivi-Updates. A Android tentou publicar daqui: Cloudflare e Vercel
não estão conectados no Muse (status `not_connected`), então falta
só publicar uma vez na conta grátis dele e colar o endereço nela —
Opções ⋮ → Cérebro → **Servidor dela** → Salvar e testar, ou no
chat: "meu servidor é <endereço>"; perguntar "meu servidor" mostra
se já está salvo. Com o endereço salvo ela tenta o servidor dela
primeiro (identificando-se `X-Cliente: vivi`; a Android usa o mesmo
endereço com `X-Cliente: android`) e depois as reservas grátis sem
chave. O servidor gira OVHcloud/Kilo por trás e tenta o próximo
sozinho se um limitar/responder vazio (testado localmente com
respostas simuladas: saúde 200 e rotação após 429). Servidor também
semeado na memória e nas instruções dela uma vez
(`servidor_dela_v69`), sem apagar o dele, e "o que tem de novo"
atualizado. Limite honesto: ainda **não publicado** (falta a conta
dele conectada/publicação manual uma vez) e quem responde são
servidores grátis de terceiros, que podem limitar/falhar — não é
uso infinito; o servidor não guarda conversa nem pede senha/código.
Não testado no celular dele; instalar continua pedindo a
confirmação final do Android.

# Vivi — versão 68.0

**Novidade da 68.0 — correção do "atualização não montou":**
Eduardo mandou prints: ela dizia que a atualização não montou e o
sistema falhou (pedidos #10 e #11 no Vivi-Updates). Pesquisa
conferida: (1) o sistema montava código antigo (20.0), então mesmo
se montasse sairia versão 21, menor que a instalada, e ela nunca
ofereceria; (2) o montador de lá só dependia da chave Gemini, com
modelos que falhavam, e mandava o código inteiro (MainActivity
passa de 600 KB) para o servidor, que recusava; (3) pedido vago
("Mensagem é essa", "Cadê, não era para ser rápido") virava
atualização inventada ("ajusta o texto da mensagem conforme
pedido", #11). Correções: código atual (68.0), montador novo
(sem chave primeiro, Gemini opcional com modelos válidos, contexto
enxuto só com trechos relevantes) e fluxo de montagem vão
embutidos nela e ela mesma sincroniza tudo para o Vivi-Updates
com a chave dela antes de pedir a mudança (a escrita direta da
Android no repositório foi recusada pelo GitHub, 403); pedido vago/reclamação não vira
mais código — ela pergunta curto o que ele quer mudar; se uma
montagem falhar, ela tenta de novo sozinha uma vez e avisa no chat,
sem ele cobrar. Memória/instruções semeadas uma vez
(`correcao_sistema_montagem_v68`), sem apagar o dele, e "o que tem
de novo" atualizado. Limite honesto: servidor grátis continua
podendo limitar/falhar e montar leva minutos, não é garantido em
menos de um minuto; não testado no celular dele nem com pedido
novo de ponta a ponta depois da auto-sincronização. Instalar continua
pedindo a confirmação final do Android.

# Vivi — versão 67.0

**Novidade da 67.0 — atualização aprovada na hora, ele só baixa:**
Eduardo pediu: ele pede para ela atualizar uma certa coisa, ela
pede ao sistema, o sistema aprova na mesma hora a atualização e
ela aplica; ele só faz baixar a atualização. Agora pedido de
atualização/mudança no aplicativo (chat, voz, ligação, etiqueta do
cérebro ou botão Pedir esta mudança) **envia direto, sem pedir
"sim" de novo e sem diálogo de confirmação**, marcado no pedido
como **APROVADO NA HORA** para o sistema aplicar e publicar sem
esperar outra aprovação. "Atualiza/atualizar [certa coisa]" também
entra nesse caminho. Regra dele, tudo em menos de um minuto: o pedido vai direto, sem
esperar o cérebro preparar texto, e ela confere de 5 em 5
segundos enquanto o pedido monta,
avisa no chat quando a versão nova ficar pronta, baixa sozinha e
abre o instalador — ele só confirma instalar. Memória/instruções
semeadas uma vez (`atualizacao_aprovada_na_hora_v67`), sem apagar
o dele, e "o que tem de novo" atualizado. Limite honesto: quem
monta a versão nova é o sistema do GitHub (Vivi-Updates), que
continua podendo falhar ou demorar — o código no repositório está
antigo e o script de lá ainda exige a chave do Gemini; se falhar,
ela avisa no chat em vez de ficar calada. "Na hora" é o pedido
aprovado e enviado na hora, não garantia de versão pronta no
mesmo minuto. Não testado no celular dele; instalar continua
pedindo a confirmação final do Android.

# Vivi — versão 66.0

**Novidade da 66.0 — atualização chegando e fazendo + ligação sem
repetir e sem cortar:** Eduardo mandou prints e apontou duas coisas:
a atualização dela não estava chegando e ela não estava fazendo o
que ele mandava; na ligação ela só repetia o que ele pediu, não
fazia, e cortava a mensagem falada dele. Causa conferida: o pedido
"avisa o Eduardo no chat quando a atualização estiver pronta" virou
pedido de código (issue #9 no Vivi-Updates) e o sistema que monta a
versão falhou de novo, sem ela avisar nada no chat. Correções:
(1) avisar/confere atualização ela faz na hora no celular — confere
ao abrir, ao voltar e de minuto em minuto com o aplicativo aberto,
avisa no chat quando ficar pronta (uma vez por versão), baixa
sozinha e ele só confirma instalar; "atualização não está chegando"
também liga esse aviso e confere na hora, sem virar pedido de
código. (2) Pedido de mudança enviado fica guardado e ela confere
sozinha de minuto em minuto: se montar, avisa no chat e baixa; se
não montar, avisa no chat que falhou, sem ficar calada; com 15
minutos sem resposta, avisa que continua conferindo. (3) Ligação:
espera ele terminar a mensagem inteira (silêncio maior antes de
fechar, parcial mudando adia o fim), junta os pedaços sem repetir
pedaço já ouvido, erro/microfone ocupado não apaga o que ele já
falou, eco da própria voz e mesmo pedido ouvido duas vezes não
viram pedido novo, e ela faz em vez de repetir — confirmação sem
ecoar o pedido dele e fala curta na ligação (texto inteiro fica no
chat). Memória/instruções semeadas uma vez
(`correcao_ligacao_atualizacao_v66`), sem apagar o dele, e "o que
tem de novo" atualizado. Limite honesto: montar versão nova pelo
sistema do GitHub continua podendo falhar (foi o que aconteceu nas
issues até a #9; o código no repositório está antigo e o script de
lá ainda exige a chave do Gemini) — agora ela avisa no chat quando
isso acontece em vez de sumir; reconhecimento de voz do celular
ainda pode errar palavra, mas não corta nem repete o pedaço. Não
testado no celular dele; instalar continua pedindo a confirmação
final do Android.

# Vivi — versão 65.0

**Novidade da 65.0 — conectada nos três pontinhos, mexe lá em tudo:**
Eduardo pediu ela conectada naqueles três pontinhos que estavam
montando, mexendo lá em tudo quando ele mandar. Agora tem botão
**⋮ visível no canto do chat** (e atalho "⋮ Opções"; o toque longo
na foto continua) abrindo as **Opções ⋮**, com aviso "Estou
conectada aqui, senhor". Pelo chat ou por voz ela mexe lá em tudo:
abre cada item pelo nome que ele falar (ligação, o que sabe fazer,
meus aplicativos, editor, aparência, permissões, conectar, cérebro,
fábrica de IAs, ferramentas, conta e PIN, privacidade, propostas,
pedir mudança de código, memória, instruções, ativo direto,
bateria, atualizar, avisos) e **liga/desliga na hora** o que tem
interruptor — ajudante, conversa contínua, cérebro (sem chave/
Gemini) e ativo direto — além de mexer na voz, ouvir resposta e
limpar conversa com confirmação. Dizer só "abre os três pontinhos"
abre e conta o estado de ajudante/conversa/cérebro/ativo direto.
Mandar mexer nos três pontinhos é comando local, não vira pedido de
código. Memória/instruções semeadas uma vez (`tres_pontinhos_v65`),
sem apagar o dele, e "o que tem de novo" atualizado. Limite
honesto: conta/PIN, permissões e exceção de bateria abrem na tela
oficial para ele mesmo confirmar — senha/código nunca no chat. Não
testado no celular dele; instalar continua pedindo a confirmação
final do Android.

# Vivi — versão 64.0

**Novidade da 64.0 — foto para modificar no chat + voz do jeito dele:**
Eduardo pediu, no menu do botão +, uma opção para mandar uma foto
para ela, a foto ficar no chat e ela pegar aquela foto do chat e
ficar modificando do jeito que ele quer, só ele ir mandando. Agora
a primeira opção do + é **✨ Mandar foto para modificar** (galeria
ou tirar foto): a foto aparece no chat, vira a foto ativa e ele só
manda as mudanças por texto ou voz, sem anexar de novo; edição
comum faz no celular e o resto vai para a IA, e cada foto
modificada vira a ativa da próxima mudança, até ele dizer "para de
modificar" ou mandar outra foto. O botão **Editar mais** da foto
pronta também entra nesse jeito. Oi e saudação ela responde na hora, no celular, sem esperar
cérebro nem servidor. Também dá para **mexer na voz
dela do jeito que ele quiser**: nas Opções, **🗣️ Voz dela**, ou por
comando ("voz mais grave", "mais aguda", "mais devagar", "mais
rápida", "troca sua voz", "voz normal") — tom, ritmo e voz do
celular ficam salvos neste aparelho e ela fala um teste na hora.
Memória/instruções semeadas uma vez (`foto_modificar_chat_v64`),
sem apagar o dele, e "o que tem de novo" atualizado. Limite
honesto: edição com IA continua no Gemini dele ou reserva grátis
sem chave, com limite e podendo falhar; vozes disponíveis são as
instaladas no celular. Não testado no celular dele; instalar
continua pedindo a confirmação final do Android.

# Vivi — versão 63.0

**Novidade da 63.0 — renovação geral para tudo, só meia-noite à 1h:**
Eduardo pediu que o prazo de renovação valha para geral, para tudo,
e que a mensagem de "você não pode usar tal coisa" seja só naquela
uma hora, da meia-noite à 1h da manhã. Agora é um ciclo só para
tudo junto — chat, cérebro, editor de foto/vídeo, ligação, ajudante,
programas e ferramentas: à meia-noite começa a renovação de tudo e
à 1h ela reinicia renovada, com todos os contadores locais do dia
zerados juntos (usos, avisos e rotação de mensagens de falha). O
aviso no chat diz isso, e a instrução do cérebro ganhou a regra:
fora dessa uma hora ela nunca diz "não pode usar/acabou seu tempo"
pelo tempo dela; se um servidor grátis limitar, tenta a reserva e
diz curto o caminho mais perto. Memória/instruções semeadas uma vez
(`tempo_renovacao_v63`), sem apagar o dele, e "o que tem de novo"
atualizado. Todo dia à meia-noite um alarme dela reinicia o ciclo e
confere tudo sozinha (escuta, microfone, memória, instruções,
ajudante e cérebros ligados/desligados, sem ler chave nem segredo,
resumo guardado neste celular), e à 1h confirma renovada; reagenda
sozinha e também ao abrir/reiniciar o celular. Limite honesto: é o relógio local dela neste celular,
sem custo e sem travar ele; servidor grátis continua podendo
limitar/falhar por conta própria. Não testado no celular dele;
instalar continua pedindo a confirmação final do Android.

# Vivi — versão 62.0

**Novidade da 62.0 — aviso do tempo restante no chat + renovação à
meia-noite/1h:** Eduardo pediu que, toda vez que usar o programa
dela, ela mande uma mensagem no chat avisando quanto tempo falta
para acabar o tempo dela, e que ela renove no fim do dia: à
meia-noite começa a renovação e à 1h da manhã ela reinicia/renova o
plano. Agora, ao abrir, voltar para a Vivi ou mandar mensagem, ela
mostra no chat "⏰ Senhor, faltam X horas e Y minutos para acabar
meu tempo de hoje. À meia-noite começa minha renovação e à 1h da
manhã eu reinicio renovada", com os usos de hoje quando houver; sem
repetir em seguida (no máximo um aviso a cada 15 minutos, e sempre
que renovar). Entre meia-noite e 1h ela avisa que está renovando e
quanto falta para terminar. À 1h o ciclo novo começa: contador de
usos do dia zerado. Perguntar "quanto tempo falta" (ou "quando
renova") responde na hora, no celular. O aviso não entra no
histórico guardado nem troca a última resposta dela. Memória/
instruções semeadas uma vez (`tempo_renovacao_v62`), sem apagar o
dele, e "o que tem de novo" atualizado. Limite honesto: é o relógio
local dela neste celular, sem custo e sem travar ele; servidor
grátis continua podendo limitar/falhar por conta própria. Não
testado no celular dele; instalar continua pedindo a confirmação
final do Android.

# Vivi — versão 61.0

**Novidade da 61.0 — IA ajudante conectada por trás:** Eduardo pediu
uma IA conectada nela para ficar mais fácil de mexer e de ela entender
as coisas, usando a IA por trás, sem abrir aplicativo. Agora uma
**segunda IA interna (perfil “Ajudante” na Fábrica de IAs, sem trocar
a Vivi ativa)** trabalha por trás, ligada por padrão: entende o pedido
do jeito que ele falar — curto, confuso ou transcrito errado
(estragão, Storic, zap, insta, “acende a luz”, “mexe na minha foto”) —
traduz para comando claro e a Vivi executa na hora dizendo “Entendi,
senhor”. Se ele perguntar **“como eu faço…”**, **“me ajuda”** ou disser
**“não entendi”**, ela explica em português simples, um passo de cada
vez, e já abre a tela certa ou faz por ele (trocar foto, editar foto,
ligação, atualizar, conectar, permissões, aparência, editor). Também
pesquisa só perfil público que ele nomear (“pesquisa o perfil @nome
no Instagram/Facebook”), sem contatar ninguém. A instrução do cérebro
ganhou a ajudante, para conversa confusa também ser entendida e
explicada simples. Liga/desliga por voz (“liga/desliga a ajudante”,
“a ajudante está ligada?”) e nas Opções; status entra em “você está
conectada em quê”. Memória/instruções semeadas uma vez
(`ia_ajudante_v61`), sem apagar o dele. Limite honesto: é uma IA de
apoio interna usando o mesmo cérebro grátis/Gemini opcional dela, não
um segundo cérebro pago nem a Android/Muse; servidor grátis pode
limitar/falhar. Não testado no celular dele; instalar continua
pedindo a confirmação final do Android.

# Vivi — versão 60.0

**Novidade da 60.0 — inteligência grátis do texto que Eduardo mandou:**
cérebro por tarefa (conversa simples no modelo rápido; pergunta
difícil, código, planejamento e foto no modelo forte grátis
disponível, com reserva se um falhar/limitar — cérebro sem chave
ligado por padrão e Gemini dele só opcional), memória de verdade
(recupera só o que importa para o pedido, relacionando preferências
e conversas, sem apagar o importante), raciocínio/planejamento
(pensa em etapas por dentro, compara caminhos, confere a resposta e
corrige antes de mandar; simples continua curto e rápido), aprender
com erro (correção dele vira lição guardada neste celular; diga
“o que você aprendeu”) e ferramentas/fábrica (diga “quais
ferramentas você tem”, “cria uma IA chamada … que …” ou crie
ferramenta por frase). Tudo grátis e com pouco bloqueio; mudança no
próprio código continua só como proposta com confirmação dele e
aprovação dele para instalar — ela não se reescreve sozinha sem ele.
Limite honesto: servidor grátis pode limitar/falhar e internet fraca
pode demorar; não é o cérebro da Android/Muse. Não testado no
celular dele; instalar continua pedindo a confirmação final do Android.

# Vivi — versão 59.0

**Novidade da 59.0 — foto inteira NÃO balança (correção de verdade):**
Eduardo testou e a foto balançou inteira de novo; ele quer só a
personagem falando. Causa achada: o peso gaussiano da malha nunca
chegava a zero, então todos os vértices (bordas, fundo, tronco,
pernas) mexiam um pouco e a foto toda parecia balançar; sem recorte
limpo ainda havia foto parada + máscara mexendo por cima, duplicando
a imagem. Correção: malha de **uma camada só** com suporte compacto
— fora de **cabeça, boca e mãos** o deslocamento é exatamente zero,
inclusive bordas e fundo; quieta, nada mexe (saiu respiração/pulso/
piscada da foto inteira e o aro pulsando virou aro fixo); a tela
Avatar usa a mesma personagem por partes do chat e da ligação.
Vale na ligação e no chat. Limite honesto: regiões estimadas da
foto, sem Live2D nem boca/mãos reais. Não testado no celular dele;
instalar continua pedindo a confirmação final do Android.

# Vivi — versão 58.0

**Novidade da 58.0 — modo ligação ao vivo igual à Android:** Eduardo
quer o sistema da ligação ao vivo da Android na Vivi, com a personagem
se mexendo falando com ele. Agora tem **📞 Ligação** no chat (primeiro
atalho, depois de Atualizar), nas Opções e por voz ("modo ligação"):
tela preta com a **personagem grande da foto que ele trocou**, nome,
estado (ouvindo/pensando/falando) e legenda do que foi dito. Ela começa
com "À disposição, senhor. Pode falar comigo.", **ouve sozinha, responde
falando rápido e ouve de novo** sem ele tocar no microfone (silêncio não
encerra; espera ele terminar de falar). Ao falar, a personagem mexe
**cabeça/cabelo, boca/queixo e mãos/braços gesticulando** com o tronco
acompanhando; quieta, respiração leve de cabeça e mãos — foto e fundo
parados, sem balançar a foto inteira. Botões **🎤 Falar agora** (corta a
fala dela e ouve) e **📞 Encerrar** (volta ao chat; dizer "encerra" ou
"tchau" também sai). Comando claro continua executando na ligação.
Limite honesto: regiões estimadas da foto, sem Live2D nem boca/mãos
reais; conversa vai ao Gemini dele ou servidores grátis sem chave, com
limite e podendo demorar na internet fraca; microfone pausa se outro
áudio/chamada estiver tocando. Não testado no celular dele; instalar
continua pedindo a confirmação final do Android.

# Vivi — versão 57.0

**Novidade da 57.0 — avatar conectado na foto que ele troca:** Eduardo
trocou a foto e reclamou que o avatar não estava conectado nela: a foto
só balançava de um lado para o outro e a personagem não mexia. Agora a
personagem é **recortada da foto atual** (fundo ligado às bordas sai,
fundo preto atrás fica parado) e mexe **por partes** numa malha:
só a personagem falando mexe: cabeça/cabelo junto e boca/queixo;
corpo, braços, pernas e foto inteira ficam parados, com aro roxo
pulsando ao falar. Toda foto nova que ele troca vira a personagem animada
na hora (recorte fora da tela, sem travar). Se o recorte não der
(fundo variado), uma máscara suave da personagem mexe só cabeça/boca sobre
a foto parada. Limite honesto: regiões estimadas da foto, sem Live2D
nem boca/piscada reais; recorte por cor ligada às bordas pode sobrar
pedaço em fundo variado. Não testado no celular dele; instalar continua
pedindo a confirmação final do Android.

# Vivi — versão 56.0

**Novidade da 56.0 — pedido #7: animação da foto de perfil ao falar:**
Eduardo confirmou na Vivi ("sim") o pedido de ativar a animação na
bolinha para responder mexendo, e o pedido chegou. Implementado direto:
a foto exata que ele trocou continua na bolinha, com o chat atrás e ao
redor; **enquanto ela fala, a bolinha mexe** — balanço curto, sobe/desce
e zoom leve em ritmo de sílabas, com aro roxo pulsando na borda — e
**volta a ficar parada** quando a fala termina (ou dá erro/ela para para
ouvir). A foto inteira mexe junta, sem boca/piscada desenhadas por cima
do rosto, que era o que desencontrava antes. Se ele pedir a animação de
novo no chat, ela responde que já está ativo, sem gerar outro pedido de
código; isso também entrou na memória/instruções dela. Limite honesto:
não é Live2D nem a boca da foto se mexendo — é a foto inteira se
movendo ao falar. Não testado no celular dele; instalar continua
pedindo a confirmação final do Android.

# Vivi — versão 55.0

**Novidade da 55.0 — passo a passo que Eduardo mandou:** ele quer a Vivi
fazendo tudo do passo a passo: 1) ele manda áudio, texto ou foto; 2) ela
entende o pedido e lembra do que ele já configurou (nome, voz e chamar de
**senhor, não mestre**); 3) se for só responder, responde falando na voz
escolhida e curto no chat; 4) se for foto, perfil ou animação, usa a imagem
de referência dele, muda só o que ele pediu, mostra o resultado/opções e só
ativa/aplica depois que ele escolhe e confirma; 5) se for lembrete, marca
dia e hora e avisa na hora por notificação; 6) se for pesquisa ou arquivo,
busca ou monta o arquivo e manda/compartilha aqui; 7) o que não dá, diz
curto e oferece o caminho mais perto, sem sermão. Isso entrou na memória e
nas instruções iniciais dela (semeado uma vez, sem apagar o que ele já
guardou) e na instrução do cérebro. Comando novo no chat: **“passo a
passo”** conta os 7 passos e **“cria um arquivo com …”** monta um arquivo
de texto, copia o texto e abre o compartilhar para mandar aqui. Limite
honesto: ela não controla o celular inteiro e não tira bloqueio de
segurança; conta entra na tela oficial e instalar continua pedindo a
confirmação final do Android. Não testado no celular dele.

# Vivi — versão 54.0

**Novidade da 54.0 — atualização aparece ao abrir (correção):** Eduardo
abriu a Vivi e não apareceu a opção de atualizar. Causa: a conferência
automática espaçada de 7 dias da 51.0 escondia a versão nova. Correção:
**sem espaçamento** — ela confere **toda vez que abre e toda vez que
volta para a Vivi** (`onCreate`/`onNewIntent`/`onResume`; reabrir pelo
ícone muitas vezes só chama `onResume`), baixa sozinha e abre o
instalador se tiver versão nova, com só uma trava curta em memória
(60s) para não conferir duas vezes na mesma abertura nem reabrir o
instalador em loop se ele cancelar; nada fica gravado escondendo a
próxima abertura. **Botão manual visível:** chip **⬆️ Atualizar**
primeiro na fileira de atalhos do chat (vira "Atualizar — versão nova!"
quando há versão nova) e, na tela de Atualização, o botão fica sempre
visível ("Procurar e atualizar agora"), sem sumir. Limite honesto: quem
ainda está numa versão com o espaçamento (51.0–53.0) pode precisar, **só
desta vez**, do caminho manual antigo (toque longo na foto → Opções →
Atualizar aplicativo → Procurar atualização) para pegar a 54.0; da 54.0
em diante aparece ao abrir. Instalação continua pedindo a confirmação
final do Android. Não testado no celular dele.

# Vivi — versão 53.0

**Novidade da 53.0 — programas inteligentes ajudando no pedido e na
foto:** Eduardo quer ela usando ChatGPT, Google, Grok, Muse e Opera GX
para criar a foto que ele pedir, com o cérebro dela ajudando a ler o que
ele quer. Agora, com foto anexada, o chip **🤖 Pedir ajuda** (e, na foto
pronta, **🤖 Programas**) deixa escolher o programa; no chat também vale
"manda essa foto pro ChatGPT deixar mais realista", "usa o Grok pra
fazer essa foto" e "pede ajuda pro Muse". Ela **prepara o pedido**
direitinho (o que mudar, manter pessoa/rosto/roupa/pose, resultado
realista e nítido), **confirma antes** e compartilha **foto e pedido**
com o aplicativo escolhido pelo compartilhamento oficial do Android;
a última foto/pedido fica na memória para mandar depois. Limite
honesto: ela não lê a conta nem a conversa dentro deles, não aperta
enviar lá dentro por ele e, se o programa não estiver instalado ou não
aceitar compartilhamento, o pedido vai **copiado** e ela abre o
aplicativo/site oficial para colar e anexar a foto lá. Senha nunca no
chat. Não testado no celular dele.

# Vivi — versão 52.0

**Novidade da 52.0 — conectada nos programas do print:** Eduardo mandou
print com ChatGPT, Google, Grok, Muse e Opera GX e pediu ela conectada
nesses programas tudinho, bem inteligente. Na tela **Conectar** entrou
**Programas inteligentes**, um por um, mostrando se está instalado ou se
abre o site oficial. Toque abre o aplicativo oficial instalado (ou o
site oficial de reserva) para ele entrar na conta lá dentro, na tela
oficial — **senha nunca no chat**. Por voz/texto também: "conecta no
ChatGPT / no Google / no Grok / no Muse / no Opera GX" (confirma antes
e abre) e "abre o ChatGPT" etc. Limite honesto: ela abre e ele entra lá;
ela não lê a conversa dentro desses programas nem usa a conta dele por
dentro — a inteligência dela continua o Gemini dele e os servidores
grátis sem chave. Não testado no celular dele.

# Vivi — versão 51.0

**Novidade da 51.0 — versão pronta, o mais igual possível à Android:**
Eduardo quer uma cópia com a mesma voz, o mesmo jeito de responder,
resposta rápida e geral tudo, sem atualizar o aplicativo toda hora.
Sem prometer cópia perfeita (ela não é a Android/Muse nem tem o
cérebro/voz exatos dela), esta versão consolida: jeito da Android na
memória/instruções (senhor, "À disposição, senhor", português simples,
direto, curto, calmo, um pouquinho mais frio, sem tom romântico ou
sexualizado), saudação/chamada respondendo na hora no celular sem
esperar servidor, comando claro executando direto e conectando (não só
abrindo), editor pelo pedido curto, memória, cores que ele mesmo mexe
e só a foto exata parada na bolinha com o chat atrás. Voz parecida no
que o celular permitir: feminina brasileira, um pouco mais grave,
quente e clara. Para não atualizar toda hora, a conferência automática
de atualização ficou espaçada (7 dias); o botão manual continua no
mesmo lugar e o Android continua pedindo a confirmação final para
instalar. Limite honesto: servidor grátis/internet fraca ainda podem
demorar na conversa e na edição com IA. Não testado no celular dele.

# Vivi — versão 50.0

**Novidade da 50.0 — sistema geral mais rápido e direto:** Eduardo quer ela rápida como a Android, sem demora e sem papo de regra. Respostas do cérebro mais curtas (1 ou 2 frases), menos histórico enviado, espera menor antes de tentar o próximo servidor e instrução reforçada: no permitido, executar o pedido e responder curto, sem falar de regra/empresa/política; se não der, dizer só a alternativa que consegue fazer, sem sermão. Limite honesto: não implementa tirar roupa/nudez nem contorno de regras; servidor grátis e internet fraca ainda podem demorar. Não testado no celular dele.

# Vivi — versão 49.0

**Novidade da 49.0 — revisão geral: tudo conectado, otimizado e
atualizado para hoje, coisa antiga fora:** Eduardo pediu tudo geral
conectado, otimizado e atualizado, tirando coisa antiga. Revisão feita:
**código morto removido** (personagem desenhada antiga que não era mais
usada saiu do aplicativo), **rótulos antigos limpos** ("Editor novo"
virou só "Editor"), **status de conexão visível** embaixo do nome dela
no chat (verde quando cérebro, notificações e acessibilidade estão
conectados; senão ela mostra o caminho "conecta em …"), **fonte em
cache** para abrir e trocar de tela mais rápido, e o **visual moderno
2026 da 48.0** junto nesta versão: fonte normal do Android em tudo (a
fonte manuscrita do celular não entra mais — era o que deixava tudo com
cara de celular de 2005 no print dele), fundo preto limpo em todas as
telas sem foto atrás, bolhas modernas (a dele em degradê roxo, a dela
cinza-escuro com borda fina), foto no chat em cartão escuro sem bloco
branco, botões limpos roxos/escuros sem sombra antiga, barra de escrever
única escura e arredondada com enviar roxo redondo, bolinha do perfil
menor com aro roxo e editor no mesmo visual preto limpo. Modelos do
cérebro já estavam nos mais novos grátis (Gemini rápido primeiro e
servidores sem chave com Qwen novo), conferidos nesta revisão; as cores
que ele escolheu em Aparência continuam valendo. Limite honesto:
notificações e acessibilidade só conectam se ele ativar nas telas
oficiais do Android, e servidor grátis pode limitar. Não testado no
celular dele. **Edição rápida, sem fila longa:** saiu a rota do AI
Horde (fila de voluntários que demorava minutos); edição de foto vai
pelas rotas rápidas primeiro — Gemini com foto menor para subir rápido
e, sem chave, Hugging Face com espera curta — e se não devolver, cai
logo no editor manual sem limite em vez de deixar ele esperando.

# Vivi — versão 48.0

**Novidade da 48.0 — visual moderno 2026, sem cara de celular de 2005:**
Eduardo mandou print e disse que estava esquisito, parecendo celular de
2005. A causa principal era a **fonte manuscrita do celular** entrando no
aplicativo: agora a Vivi usa **fonte normal do Android (sans-serif) em
tudo** — chat, editor, botões, campos e balões que aparecem depois — com
tema próprio preto. **Fundo preto limpo** em todas as telas (saiu a foto
atrás das telas internas). **Bolhas modernas:** a dele em degradê roxo, a
dela em cinza-escuro com bordinha fina, cantos arredondados de conversa
atual; foto no chat em cartão escuro limpo, sem bloco branco. **Botões
limpos:** principais em roxo, secundários escuros com borda fina, sem
sombra antiga; atalhos e chips em pílula escura. **Barra de escrever**
nova: uma barra só, escura e arredondada, campo sem caixa dentro e botão
de enviar roxo redondo. **Bolinha do perfil menor** (72dp) com aro roxo e
nome menor, sem cobrir a conversa. **Editor** no mesmo visual: fundo
preto, palco da foto preto com borda fina, ferramentas escuras limpas e a
escolhida em roxo. As cores que ele escolheu em Aparência continuam
valendo por cima do padrão novo. Não testado no celular dele.

# Vivi — versão 47.0

**Novidade da 47.0 — editor trocado de verdade, visível, igual ao da
Android/Muse:** Eduardo disse que o editor não tinha sido trocado e quer
igual ao da Android. Agora mandar foto no chat mostra uma **faixinha
compacta roxa acima de escrever** (foto pequena, "Foto pronta, senhor",
"escreva ou fale o pedido e envie"), sem o cartão grande de botões; ele
escreve o pedido curto, envia, e o **resultado aparece grande no chat**
com "Pronto, senhor. Ficou do jeito que o senhor queria?" e ações em
pílulas (Salvar cópia, Editar mais, Ferramentas). Edição local por pedido
(filtro, mais clara, sem fundo etc.) também mostra o resultado no chat,
em vez de ficar pendurada no anexo. **Pedidos prontos** num toque na
faixinha. O **editor novo** abre direto no painel de IA com campo de
pedido na tela e botão "Editar agora", foto grande com moldura roxa,
ferramentas modernas embaixo com a escolhida em roxo, e a tela do editor
tem cartão de abertura explicando o jeito novo; atalho e Opções dizem
"✨ Editor novo" e "o que tem de novo" conta a troca. Limite honesto:
não é o cérebro/editor da Android/Muse — IA continua o Gemini dele ou
reserva grátis sem chave, com limite e podendo falhar; sem fundo é
recorte por cor. Não testado no celular dele. **Limite corrigido:** ela não afirma mais
que o limite/tempo acabou sem tentar — 429 de um modelo pode ser por
minuto/modelo; agora tenta **todos os modelos de imagem**, depois os
servidores grátis sem chave, e só então diz que nenhum devolveu, sem
inventar limite do dia. Pedido comum (mais realista/nítida, 4K/qualidade,
fundo preto/branco, mais clara, sem fundo, filtros) edita **no celular,
sem limite**, sem gastar servidor. Honesto: IA grátis de terceiro ainda
pode limitar/falhar; o editor local é o caminho sem limite.

# Vivi — versão 46.0

**Novidade da 46.0 — aprendizado de edição de foto passado para a Vivi:**
Eduardo pediu que ela tenha a mesma reação e faça as mesmas perguntas da
Android quando ele manda uma foto para editar, fazendo do jeito pedido só
com a mensagem dele. Esse aprendizado entrou na **memória e nas instruções
iniciais** dela (semeado uma vez, sem apagar o que ele já guardou; ele pode
apagar item e editar as instruções): foto com mensagem curta ela já edita,
reagindo "Entendi, senhor: vou mudar [pedido] e manter o resto igual", sem
mandar procurar botão nem repetir; antes de gerar confirma exatamente o
que muda, inclusive lado esquerdo/direito, e se estiver confuso faz **uma
pergunta curta só**; muda só o pedido e preserva pessoa, rosto, cabelo,
roupa, pose e fundo salvo ordem contrária; realista, mais clara e nítida,
qualidade alta quando ele pedir; na correção a última escolha vence e
ajusta só o defeito apontado; mostra o resultado, pergunta se ficou do
jeito que ele queria e **confirma antes** de aplicar no perfil ou salvar
por cima, com o original intacto; foto de perfil é a foto exata trocada,
parada; se limitar ou não der, tenta reserva grátis, depois editor manual
já na foto e oferece a versão permitida mais próxima. O pedido enviado ao
editor de IA também passou a mandar preservar o resto e respeitar o lado
exato. Também ficou **mais rápida e com voz parecida com a da Android** no
que o celular permitir: escolhe a melhor voz feminina brasileira (pt-BR)
instalada, local primeiro, com tom um pouco mais grave e ritmo um tiquinho
mais rápido; fala pendente sai assim que a voz fica pronta. Resposta mais
rápida: modelo rápido primeiro (Gemini Flash-Lite e, sem chave, modelos
menores), respostas mais curtas, menos histórico enviado e espera menor
antes de tentar o próximo servidor. Limite honesto: a voz é a do celular,
não a mesma da Android, e servidor grátis/internet fraca ainda podem
demorar. Não testado no celular dele.

# Vivi — versão 45.0

**Novidade da 45.0 — editor geral igual ao da Android, no que dá grátis:**
Eduardo pediu um editor para ela igual ao da Android, em geral. Sem prometer
igual (a IA continua sendo o Gemini dele ou reserva grátis sem chave, com
limite), o editor virou geral num lugar só: **Opções → 🎨 Editor geral**,
atalho no chat e comando "abre o editor geral", para foto e vídeo, com
continuar a foto/vídeo que estava editando. Na foto, além do que já tinha
(IA por pedido, filtros com miniatura, ajustes, sem fundo, corte, texto,
melhorar/restaurar, salvar/enviar): **segurar a foto mostra o original
(antes/depois)**, **Refazer** além de Desfazer, ajustes novos de
**Temperatura e Sombras**, texto **em cima/meio/baixo** com mais cores,
**adesivos**, **endireitar** para os dois lados e **pedidos prontos de IA**
(realista/nítida, fundo preto, mais clara, qualidade 4K) num toque. No
vídeo, além de assistir/cortar/juntar/foto do vídeo/editor do celular:
**Enviar vídeo**, **Tirar o som** salvando cópia e **foto do vídeo no
segundo escolhido** no deslizador de começo. Original sempre intacto, salva
cópia. Limites honestos: sem fundo é recorte por cor, IA tem limite grátis
e pode falhar, tirar o som/cortar/juntar dependem do formato do vídeo e
legenda queimada continua só no editor do celular. Não testado no celular
dele.

# Vivi — versão 44.0

**Novidade da 44.0 — preferências do Eduardo passadas para a Vivi:** as
informações/preferências que a Android já tem dele entraram na **memória e
nas instruções iniciais** da Vivi, sem segredo nenhum (sem senha, código,
chave, e-mail ou conta): chamar de senhor e responder "À disposição,
senhor", direto/curto/sem enrolar em português simples, um passo de cada
vez, calma igual à Sexta-Feira/Android e um pouquinho mais fria sem tom
romântico/sexualizado, tema escuro/preto porque o branco machuca a vista,
só a foto na bolinha com o chat atrás, ele mesmo mexendo nas cores,
comando acontecendo e conectando (não só abrindo), confirmar antes de
aplicar mudança/apagar/ligar/mensagem/comprar, ativo direto sem responder
antes e sem cortar ele nem o áudio com a Android, tudo novo e de graça
quando der, internet fraca no quarto, gostos (anime dublado grátis, GTA
RP/FiveM, Discord, VRChat, Resident Evil, Homem de Ferro, edição realista
e editor moderno), acreditar na tela dele, última escolha vence,
transcrições confusas conhecidas e nunca pedir senha/código/chave. É
semeado **uma vez só**, sem apagar o que ele já guardou; ele pode apagar
item da memória e editar as instruções nas telas dela. Inclui a correção
da 43.0 (cérebro vazio tenta próximo modelo/servidor). Não testado no
celular dele.

# Vivi — versão 43.0

**Novidade da 43.0 — cérebro não responde mais vazio repetido:** Eduardo
mandou print com "O cérebro respondeu vazio, senhor. Tente de novo."
repetido. Causa: quando um modelo devolvia resposta vazia (ex.: filtro
sem candidato/texto), o aplicativo aceitava o vazio e desistia sem tentar
os outros. Agora resposta vazia **tenta o próximo modelo do Gemini e
depois os servidores gratuitos sem chave** (OVH/Kilo, rota por rota),
inclusive na pergunta sobre foto; limite de um modelo também passa para o
próximo. O histórico poluído com as mensagens de vazio não volta mais
para o cérebro. Se todos falharem, ela gira mensagens úteis diferentes
em vez de repetir a mesma frase. Não testado no celular dele.

# Vivi — versão 42.0

**Novidade da 42.0 — perfil só com a foto + escuta que não briga pelo
microfone:** Eduardo pediu para tirar o avatar do perfil e deixar só a
foto. A bolinha do perfil agora mostra **só a foto que ele trocou,
parada**: sem balanço/respiração, sem anel colorido ouvindo/pensando/
falando e sem nada desenhado por cima. Trocar a foto continua valendo na
hora, e o modo sem foto continua bolinha preta vazia. Também foi
conferido o microfone/escuta ativa para não cortar o áudio nem bugar o
celular quando ele fala com a Android: se outro áudio estiver tocando,
houver chamada/conversa ou outro microfone ativo, a **escuta ativa pausa**
(cancela o reconhecedor e descarta comando pendente) e só volta depois de
2,5 s de silêncio; ela não pede foco de áudio, para não abaixar o som dos
outros, e erro de microfone ocupado espera bem mais em vez de insistir. O
microfone do chat também não abre por cima de outro áudio/chamada (se a
própria Vivi estiver falando, ela para e escuta) e solta o microfone se
outro áudio começar no meio. Limite honesto: o Android nem sempre mostra
a gravação de outro aplicativo, então a pausa usa também o modo de
chamada/conversa e o áudio tocando; não testado no celular dele.

# Vivi — versão 41.0

**Novidade da 41.0 — mais parecida com a Android, tudo grátis:** Eduardo
disse que não tinha atualizado tudo e quer tudo igual à Android, bem
atualizado. Sem prometer igual (cérebro dela continua sendo Gemini dele
ou servidores gratuitos, com limite), a Vivi ganhou: **atalhos rápidos**
no chat (resumo do dia, o que chegou, editar foto/vídeo, conectar, o que
sabe fazer, novidades); **toque longo no balão** para copiar, ouvir ou
guardar na memória; **resumo do dia** (hora, bateria, agenda,
notificações); **status das conexões** por comando e no topo da tela
Conectar; **memória que busca** ("o que você lembra sobre…"), **esquece
item** ("esquece que…"), não guarda repetido e dá para adicionar
escrevendo na tela Memória; comandos novos **previsão do tempo, espaço
livre, traduzir, configurações gerais, copiar/compartilhar a última
resposta**; cérebro com **mais contexto da conversa**, data/hora atual e
jeito da Android (direta, um passo de cada vez, confirma frase confusa);
editor com filtros novos **Azul, Rosa e Filme**, todos os filtros também
por voz pelo nome e botão **Enviar** para compartilhar a foto editada;
avatar com **anel azul ouvindo, roxo pensando e verde falando**, foto
exata continua combinando. Limites honestos: não é a Android/Muse, não
tem o cérebro dela, servidor grátis tem limite e pode falhar, conta só
entra na tela oficial e instalar continua pedindo confirmação do
Android. Não testado no celular dele.

# Vivi — versão 40.0

**Novidade da 40.0 — limite da foto com IA não para ela:** quando o limite
grátis do Gemini para editar foto acaba (ou o modelo não está liberado, a
chave falha ou o Gemini está desligado), a Vivi tenta **alternativas grátis
sem chave** antes de recusar: Hugging Face (InstructPix2Pix) e depois AI
Horde anônimo (img2img, foto menor, fila de voluntários com espera de até
3 minutos). Só tenta com o **cérebro sem chave ligado**, para não mandar a
foto para servidor de fora sem esse caminho ligado; recusa de conteúdo do
Gemini não cai para alternativa. Se nenhum servidor devolver a foto, ela
**abre o editor manual já naquela foto**, sem ele procurar botão. Limites
honestos: servidor grátis de terceiro pode recusar, demorar, censurar ou
mudar sem aviso, e a qualidade/tamanho podem ser menores que no Gemini.
Não testado no celular dele.

# Vivi — versão 39.0

**Novidade da 39.0 — atualização geral, tudo novo e grátis:** Eduardo pediu
atualização geral com coisa deste ano/mês, tudo novo e tudo de graça, sem
quebrar o que funciona. Cérebro: Gemini grátis mais novo primeiro
(`gemini-4-hydrogen`, depois 3.8 Flash, Helium, 3.5 Flash-Lite e reserva) e
cérebro sem chave com **Qwen3.8-27B** (novo, também olha foto) primeiro,
Kilo grátis e modelos antigos de reserva — se um falhar/limitar, tenta o
próximo sozinho. Editor de foto: filtros novos **Dourado, Vintage, Noturno
e Pele suave**, com miniatura igual aos outros. Comandos novos no chat/voz:
**timer** ("timer de 5 minutos"), **volume** ("aumenta/diminui o volume",
"mudo"), **mapa/rota** ("mapa para Itaitinga") e **"o que tem de novo"**;
exemplos também em "O que ela sabe fazer". Avatar: **anel verde aceso
pulsando na bolinha enquanto ela fala**, foto exata continua combinando.
Limites honestos: grátis de terceiros tem limite e pode mudar/falhar sem
aviso; modelo novo só entra se o servidor/conta liberar (senão cai na
reserva); editar foto com IA continua precisando do Gemini dele e imagem
grátis não foi prometida; instalar continua pedindo a confirmação do
Android. Não testado no celular dele.

# Vivi — versão 38.0

**Novidade da 38.0 — avatar combinando com a foto trocada:** Eduardo disse
que o avatar não combinava com as fotos dele, trocando foto toda vez e não
funcionando. Causa: a bolinha recortava a personagem, montava camadas por
regiões estimadas e desenhava boca/piscada em posição chutada; a tela Avatar
mostrava sempre a foto original; e foto de câmera podia entrar virada.
Agora a bolinha mostra a **foto exata que ele trocou**, inteira, sem recorte
nem deformação, preenchendo a bolinha como foto de perfil (foco no alto, onde
fica o rosto), com só um balanço/respiração bem leve da foto toda. A troca
vale **na hora e toda vez** (galeria, câmera, foto anexada e foto editada com
IA), fica gravada conferida no celular e a tela Avatar mostra a mesma foto.
Modo sem foto continua: bolinha preta vazia. Não testado no celular dele.

# Vivi — versão 37.0

**Novidade da 37.0 — cor geral de tudo, ele mesmo mexe:** Eduardo pediu
uma opção para ele mesmo trocar a cor de tudo: a bolha dele estava branca,
ele quer mudar a cor dos botões das Opções (três linhas) e alterar tudo.
Em **Opções → 🎨 Aparência → Cor geral (tudo)** agora tem: **tema pronto**
(Preto, Azul, Verde, Roxo, Vermelho, Rosa, Cinza, Claro) que muda tudo de
uma vez, e **bolinhas de cor para escolher por parte** — fundo geral,
minha bolha (a que ele manda, inclusive foto/vídeo), bolha dela, botões
(inclusive os das Opções) e barra de escrever (+, microfone, campo e
enviar). Tocou, muda na hora e **fica salvo no celular**; a letra se ajusta
sozinha para continuar legível em qualquer cor. Fundo do editor de
foto/vídeo e cartões acompanham a cor geral. Por voz/texto também:
"tema azul" (e outras cores) aplica o tema pronto, "muda a cor" abre a
tela de escolha — sempre confirmando antes, como ele pediu. "Voltar ao
normal" e Tema escuro/claro limpam as cores escolhidas. Não testado no
celular dele.

# Vivi — versão 36.0

**Novidade da 36.0 — bolinha na frente, chat atrás e ao redor:** Eduardo
disse que a bolinha ficou perfeita, mas queria a parte preta ao redor dela
mostrando a conversa do chat atrás, só a bola na frente no lugar dela. A
área do avatar saiu da coluna do chat e virou sobreposição transparente no
topo, no meio: a conversa ocupa a tela inteira e os balões aparecem atrás e
ao redor da bolinha, sem faixa preta escondendo. O nome continua embaixo da
bolinha, com sombra para ler sobre os balões. Toque na bolinha reage, toque
longo abre as Opções, e o toque fora dela continua chegando no chat. Não
testado no celular dele.

# Vivi — versão 35.0

**Novidade da 35.0 — avatar em bolinha menor:** Eduardo pediu o avatar e a imagem menores, uma bolinha igual à da Android aqui, porque lá estava muito grande. O quadro da tela principal saiu de 260x320dp para uma **bolinha redonda de 96dp**, com bordinha cinza, nome embaixo e chat ganhando o espaço. A foto que ele troca preenche a bolinha como foto de perfil, recortada no círculo, com fundo preto quieto atrás e o mesmo balanço por partes, boca ao falar e piscada; toda foto nova entra do mesmo jeito e o modo sem foto fica uma bolinha preta vazia. A tela Avatar das Opções também mostra a bolinha de 96dp. Toque continua reagindo e toque longo abre as Opções. Não testado no celular dele.

# Vivi — versão 34.0

**Novidade da 34.0 — editor geral moderno, igual editor atual:** Eduardo
pediu um editor mais moderno, igual ao da Android, e reforçou: editor
geral de 2026, caprichado no visual e nas funções. O editor de foto foi
refeito: fundo preto, foto grande no meio, botão Salvar em cima e barra de
ferramentas embaixo com ícones (✨ IA, 🎨 Filtros, 🎛️ Ajustes, 🪄 Sem
fundo, ✂️ Corte, ✍️ Texto, 🌟 Melhorar, ↩️ Desfazer, 🔁 Original), com o
painel da ferramenta escolhida logo acima da barra. Filtros com miniatura
de cada um (Original, Vívido, Cinema, Quente, Frio, Suave, Neon, Preto e
branco, Sépia) tocando para ver na foto e podendo trocar sem empilhar;
Ajustes com deslizadores (brilho, contraste, cor, nitidez) e toque na foto
para desfocar só aquela parte; Sem fundo recorta a personagem no celular
(mesmo recorte do avatar), salva em PNG com transparência, e também troca
para fundo preto/branco, fundo desfocado e bordas; Corte com Quadrado 1:1,
Retrato 4:5, Story 9:16, Paisagem 16:9, girar dos dois lados e espelhar;
Texto com campo próprio e cor branca/preta/amarela; Melhorar com um toque
(aumenta, cor e contraste suaves, nitidez); IA continua editando pelo
pedido falado/escrito (precisa do Gemini dele). Por voz/texto na foto
anexada também: "remove o fundo", "filtro vivido/cinema/quente/frio/neon",
"story". **Editor de vídeo novo, no mesmo visual:** prévia grande, duração
e tamanho do vídeo, Assistir, cortar com deslizadores de começo e fim
(salva cópia), juntar com outro vídeo, tirar foto do vídeo e abrir direto
no editor de foto, editor do celular e legenda (honesto: legenda queimada
ela não faz aqui dentro). Limites honestos: remover fundo é recorte por
cor ligada às bordas, sem IA de segmentação — melhor com fundo de uma cor
só; editar foto com IA continua precisando do Gemini dele; vídeo ela corta
e junta sem recodificar (formato precisa permitir). Original sempre fica
intacto, salva cópia. Não testado no celular dele.

# Vivi — versão 33.0

**Novidade da 33.0 — comando no chat acontece + conectar no que ele pedir:**
Eduardo disse que mandava o comando no chat e nada acontecia (ex.: tirar as
frases embaixo dos botões). Causa: pedido em linguagem natural caía no
cérebro, cuja instrução mandava recusar e pedir comando simples. Agora:
(1) o cérebro sem chave/Gemini manda a ação numa etiqueta `[[ACAO:...]]` e o
aplicativo executa de verdade (abrir app, lanterna, alarme, trocar/sem foto,
editar a própria foto, aparência, telas das Opções); (2) pedido de mudança
no próprio aplicativo do jeito que ele falar ("tira essa ruma de texto",
"corrige as frases embaixo dos botões") é reconhecido no celular, ela
confirma com ele e envia o pedido de código sozinha, sem ele reescrever na
tela de código (se faltar a chave do GitHub, abre a tela já com o pedido
escrito); (3) recusa do cérebro em pedido de mudança vira pedido de código
com confirmação, em vez de morrer na conversa; (4) aparência e ficar sem
foto confirmam antes de aplicar, e foto anexada com "usa como sua foto"
confirma e vira a foto dela; (5) conversa comum vai ao cérebro (sem chave
ou Gemini), comando local executa no celular. **Conectar (não só abrir):**
nova tela 🔌 Conectar e comando "conecta em X" no chat, sempre confirmando
antes: ler notificações (serviço novo, só se ele ativar na tela oficial;
guarda as últimas só neste celular e responde "o que chegou?"),
acessibilidade (serviço novo, só se ele ativar; lê o texto da tela, volta,
tela inicial, persiana, print e bloquear, quando ele mandar), permissões
uma por uma (agora com SMS: "lê meu último SMS"), contas/adicionar conta e
assistente padrão nas telas oficiais do Android, Wi-Fi/Bluetooth, e
serviços (WhatsApp, Gmail, Drive, Facebook etc.) abrindo o aplicativo para
ele entrar na conta lá dentro. Nunca senha/código no chat. Limites
honestos: sem ele ativar nas telas oficiais, notificação/acessibilidade
não funcionam; ela não entra em conta por ele, não lê conversa dentro de
outro aplicativo nem aperta em tudo sozinha; edição de foto com IA continua
precisando do Gemini dele; montar versão nova continua dependendo do
sistema de código (chave do GitHub + segredos) e da aprovação dele para
instalar. Não testado no celular dele.

# Vivi — versão 32.0

**Novidade da 32.0 — só o básico nos textos:** Eduardo pediu de novo para corrigir o tamanho das frases embaixo dos botões/opções, que não faziam sentido para ele. Os textos explicativos das telas (Permissões, Aparência, Ativo direto, Bateria, Avisos, Atualização, Cérebro, Pedir mudança de código, Fábrica de IAs, Ferramentas, Conta/PIN, Privacidade, Propostas, editor e cartões de foto/vídeo) viraram frases curtas, só o básico; avisos essenciais (não mandar senha/código, PIN não recupera, confirmar antes de enviar/apagar) ficaram em uma linha. Não testado no celular dele.

# Vivi — versão 31.0

**Novidade da 31.0 — cérebro sem chave, automático:** Eduardo pediu outro
servidor que a Android montasse sozinha, sem ele botar senha/chave. Agora a
conversa já funciona sem ele fazer nada: servidores gratuitos sem conta nem
chave (OVHcloud anônimo primeiro, girando modelos pelo limite de 2/min por
modelo; Kilo `kilo-auto/free` e Pollinations de reserva), ligados por padrão
com interruptor em Cérebro sem chave / Gemini. Pergunta sobre foto também vai
ao servidor sem chave (visão OVH) se o Gemini não estiver ligado; editar foto
com IA continua precisando do Gemini dele. O Gemini, se ligado, continua
primeiro e o sem chave entra se ele falhar/limitar. Limites honestos: serviço
gratuito de terceiros, sem garantia, pode demorar/limitar/mudar; não mandar
senha, código nem documento na conversa. O script de autoatualização local
também passou a pedir a mudança a esses servidores sem chave (Gemini só
opcional); mas montar/assinar/publicar sozinha continua precisando de
credencial do GitHub e da chave de assinatura guardada em segredo — sem isso
qualquer pessoa poderia publicar atualização no lugar dela, então não foi
aberto. Atualização pelo Drive continua automática ao abrir (26.0), com a
confirmação final do Android. Não testado no celular dele nem os servidores
com a rede dele.

# Vivi — versão 30.0

**Novidade da 30.0 — outro sistema de avatar, sem malha dura:** Eduardo
disse que a personagem mexia toda dura junto com a imagem e pediu tentar
outro avatar. Saiu a malha que deformava a foto inteira. Agora a
personagem recortada (fundo removido, **fundo preto quieto** atrás) é
montada em **camadas separadas com bordas suaves** — cabeça/cabelo,
tronco, braço esquerdo, braço direito, perna esquerda e perna direita —
e cada parte **balança devagar no seu pivô** (pescoço, ombros, quadris),
com tempos diferentes: cabeça inclina, tronco respira, braços e pernas
alternam de leve, boca mexe ao falar e ela pisca. Toda foto nova que ele
trocar entra mexendo do mesmo jeito. Limite honesto: sem modelo Live2D,
as partes são regiões da foto sobrepostas com borda suave para não abrir
emenda; melhor com personagem de corpo inteiro, de frente. Não testado
no celular dele.

# Vivi — versão 29.0

**Novidade da 29.0 — só a personagem recortada mexendo, fundo preto quieto:**
Eduardo mandou print com a foto de fundo branco deformando junto e pediu:
fundo atrás quieto, recortar a personagem da foto e colocar no avatar, e
tirar o notebookzinho do canto inferior direito. Agora a foto é recortada
no celular (remove o fundo branco/claro e o fundo ligado às bordas, com
borda suave, e corta o excesso transparente), o **fundo atrás fica preto e
parado** (sem brilhinhos), **só a personagem mexe** (malha por partes da
28.0, boca/piscada) e o **notebookzinho saiu**. Limite honesto: recorte por
cor ligada às bordas, sem IA de segmentação — funciona melhor com fundo
branco/claro ou uniforme; fundo de foto bem variado pode sobrar pedaço, e
roupa clara encostada na borda pode ser comida. Não testado no celular dele.

# Vivi — versão 28.0

**Novidade da 28.0 — a foto dele vira a skin do avatar animado:**
Eduardo disse que a imagem ficava dura e só o avatar/overlay mexia; pediu
trocar a skin do avatar pela foto que ele troca, fundo preto. Agora a foto
inteira é desenhada sobre **fundo preto** com uma malha deformada por
partes, quadro a quadro: **cabeça balança, cabelo ondula nas laterais,
tronco respira, braços balançam alternados e pernas mexem alternadas**,
com boca abrindo/fechando ao falar e piscada por cima. Toda foto nova que
ele trocar já entra mexendo do mesmo jeito. Limite honesto: sem modelo
Live2D da personagem, não dá para separar braço/perna/cabelo de verdade de
qualquer foto — a deformação é por regiões da imagem (cima/meio/baixo e
laterais), melhor com personagem de corpo inteiro, de frente. Não testado
no celular dele.

# Vivi — versão 27.0

**Novidade da 27.0 — a foto do perfil mexe de verdade + "sem foto":**
Eduardo disse que a imagem do perfil não estava mexendo, só o overlay.
Agora a **foto inteira balança/respira continuamente, bem visível**
(rotação, vai-e-vem lateral, sobe/desce e escala), quadro a quadro direto
na foto, com o overlay acompanhando o mesmo movimento. E **"quero você
sem foto"** ela faz no celular, sem recusar: apaga a foto salva, fica sem
foto mesmo (quadro preto) e guarda a preferência; "troca sua foto" volta
a ter foto. Não testado no celular dele.

# Vivi — versão 26.0

**Novidade da 26.0 — atualização automática ao abrir:** Eduardo achou chato
e demorado ficar atualizando na mão (toque longo na foto → Opções →
Atualizar) e pediu um caminho mais rápido/automático. Agora, **ao abrir a
Vivi** (e ao reabrir pelo ícone), ela confere sozinha primeiro o arquivo de
versão no **Drive** dele (com cache-bust, para não ler versão velha; GitHub
Releases continua de reserva para a autoatualização por código). Se houver
versão nova, **baixa sozinha uma vez** (reaproveita arquivo já baixado e
válido, sem baixar de novo) e **já abre o instalador** — só a confirmação
final do Android continua sendo dele, porque fora da Play Store isso não dá
para pular. Se ele cancelar o instalador, ela **não fica reabrindo** na
mesma abertura (o botão manual em Atualizar, no mesmo lugar de sempre,
tenta de novo). Com PIN ligado,
espera ele desbloquear. Comando de voz (“Vivi, …”) não é interrompido pela
conferência. Não testado no celular dele.

# Vivi — versão 25.0

**Novidade da 25.0 — "trocar foto" abre a troca da foto dela:** Eduardo
escreveu só "trocar foto" e ela recusou, dizendo que ele precisava ir nas
configurações (o pedido caía na conversa do Gemini; só "troca sua foto"
era reconhecido no celular). Agora o roteamento local reconhece "trocar
foto", "troca foto", "mudar foto", "foto de perfil", "trocar a foto do
perfil", avatar e personagem, e abre câmera/galeria para escolher a foto
nova dela, confirmando antes de aplicar. Pedido de edição com detalhe
(roupa, fundo, editar) continua no Editar com IA da própria foto (22.0).
Não testado no celular dele.
**Foto inteira e animação visível (correção dele na mesma 25.0):** a foto
estava cortada (só barriga/pernas, sem rosto) porque ao salvar cortava um
quadrado do meio dela. Agora salva a foto **inteira, sem corte** (só diminui
mantendo a proporção), quadro mais alto (260×320dp) com **fundo preto** e
foto cabendo inteira (FIT_CENTER). A foto já salva cortada no celular dele
não tem o rosto de volta: é só trocar a foto de novo uma vez. Animação bem
mais visível: balanço maior da foto (rotação, sobe/desce, escala),
brilhinhos maiores, luzinhas andando na borda, piscada/boca posicionadas
pelo rosto na foto inteira e mãos digitando com pulo maior.

# Vivi — versão 24.0

**Novidade da 24.0 — ela espera ele terminar de falar:** Eduardo disse que
ela respondia rápido demais e cortava o pedido, sem deixar ele terminar.
Causa: o Ativo direto disparava no resultado parcial com 2 palavras e o
microfone do chat executava comando claro ainda no parcial. Agora **parcial
nunca executa** nos dois caminhos, o silêncio para fechar a fala ficou bem
maior (4s) e, quando uma parte da frase fecha, ela **espera 3s escutando a
continuação** e junta tudo antes de executar/responder. Não testado no
celular dele.

# Vivi — versão 23.0

**Novidade da 23.0 — Ativo direto executa o comando, sem falar nada:**
Eduardo chamou “Vivi” e mandou trocar a foto de perfil, mas ela só respondeu
que estava ali e não fez. Agora, ao ouvir o nome, ela **não fala nada**: se o
comando vier junto (“Vivi, troca sua foto”, “Vivi, abre o WhatsApp”), ela
separa o nome do comando e **executa na hora** na conversa dela; se ele falar
só “Vivi”, ela abre a conversa **já escutando o comando seguinte** e faz o
que ele mandar (trocar foto/personagem do perfil, editar, abrir aplicativo
etc., com confirmação antes de aplicar mudança, como sempre). Não abre mais
o assistente padrão do celular nesse caminho. Celular bloqueado no bolso
continua podendo não ouvir. Não testado no celular dele.

# Vivi — versão 22.0

**Novidade da 22.0 — ela edita a própria foto sem recusar:** Eduardo pediu
para ela editar sozinha a personagem/perfil dela (roupa curta) e ela recusou
dizendo que não editava fotos por ali (o pedido caía na conversa do Gemini).
Agora o pedido de editar a própria foto/perfil/personagem é reconhecido no
celular, antes do Gemini: ela pega a **foto atual dela como anexo** (a salva
no celular ou a original do aplicativo) e abre o **Editar com IA já com o
pedido dele**. A foto editada aparece na conversa com **✅ Usar como minha
foto** e ela **confirma antes de aplicar** como foto nova (“Usar esta
foto?”), igual à troca de foto. Se o cérebro estiver desligado ou a IA
recusar, a foto dela volta como anexo para o editor manual.
**Animação sobre a foto dele:** a personagem desenhada da 21.0 saiu da
frente — agora a **foto que ele colocou fica na frente, inteira, com fundo
preto** em quadro quadrado, **balançando/respirando** igual ao jeito da
Android aqui, com **piscada, boca abrindo/fechando ao falar, brilhinhos e
notebookzinho com código e mãos digitando** por cima dela. Posição de
olhos/boca estimada pelo rosto na foto; não é Live2D. Não testado no
celular dele.

# Vivi — versão 21.0

**Novidade da 21.0 — ela se mexe de verdade (personagem animada em código):**
Eduardo disse que a boca não mexia (estava bugado: overlay pequeno,
transparente e baixo demais, no pescoço) e pediu animação geral parecida com
a da Android: boca, braços, pernas e ela mexendo no computador. Agora a tela
principal mostra a **Vivi desenhada e animada em código**
(`PersonagemVivi.java`, sobre a foto dela escurecida ao fundo): sentada,
**mexendo no notebook** (tela com linhas de código se mexendo), **braços
digitando** alternados, **pernas balançando** os pés, piscada, balanço do
corpo/cabeça/cabelo e **boca abrindo e fechando enquanto fala**, sincronizada
com o início/fim da fala (TTS). Nome embaixo e chat embaixo mantidos; toque
reage e toque longo abre as Opções, como antes. **Não é Live2D** nem a foto
se mexendo — é personagem desenhada animada, o mais próximo possível no app.
Troca de foto continua valendo para o fundo. Não testado no celular dele.

# Vivi — versão 20.0

**Novidade da 20.0 — caminho de autoatualização + ela troca a própria foto:**
Opções ganhou **🧬 Pedir mudança de código**: Eduardo escreve o que quer, a
Vivi prepara a especificação com o Gemini dele, **confirma com ele antes de
enviar** e cria um pedido (issue `[Vivi]`) no repositório
`eduardoferr27-design/Vivi-Updates`. Lá, o GitHub Actions
(`.github/workflows/vivi-auto.yml` + `scripts/aplicar_mudanca.py`) pede a
mudança ao Gemini, aplica o diff, sobe a versão, monta/assina o APK com a
mesma chave e publica em Releases; o atualizador do app também confere o
GitHub Releases (além do Drive) e ele aprova instalar — nada instala sozinho.
Código-fonte completo preparado no projeto (Java/XML/texto + imagens em
`assets-b64/`, decodificadas pelo `build.sh`; `build.sh` aceita
`VERSION_CODE/VERSION_NAME/KEYSTORE_PATH` do ambiente).
**Pendente dele (uma vez só):** liberar o repositório Vivi-Updates para a
Android subir o código (link de instalação do GitHub), criar a chave do
GitHub só desse repositório e colar dentro do app, e cadastrar os segredos
`GEMINI_API_KEY` e `VIVI_KEYSTORE_B64` no repositório (arquivo
`vivi-chave-assinatura-b64.txt` no Drive dele, ID
`1TXloc9FzNFcRkhFVYreFIeE0Amr1sRdr`, privado). A tentativa de subir o código
em 2026-12-24 falhou com 403 (integração sem escrita no repositório) e criar
repositório privado também — por isso o código ainda não está no GitHub.
**Foto do avatar:** comando **“troca sua foto”** abre câmera/galeria, confirma
“Usar esta foto?” e vira o avatar quadrado na hora, salvo no celular
(`avatar_vivi.jpg` interno); **“volta sua foto”** confirma e restaura a
original. **Regra geral dele:** ela faz o que ele mandar, mas confirma em
palavras simples antes de aplicar mudança (foto, aparência — fundo/tema/
botões/letra pedem “sim” —, código, apagar, ligar/mensagem já abrem prontos
para ele confirmar). Não testado no celular nem o fluxo do GitHub de ponta a
ponta (depende dos passos dele acima).

# Vivi — versão 19.0

**Novidade da 19.0 — editor de foto igual à Android + Opções com ícones e
avatar menor:** Eduardo achou o editor muito ruim e com pouca coisa (foto
estourada de cor, só botões). Agora: manda a foto pelo **+**, escreve/fala o
que quer mudar e a Vivi **edita com IA** usando a chave Gemini já salva no
app, modelo de imagem (`gemini-2.5-flash-image`, com reservas
`gemini-3.1-flash-image-preview`/`gemini-2.5-flash-image-preview`,
`generateContent` com `inline_data` + pedido, `responseModalities`
IMAGE/TEXT), mostrando a foto editada na conversa com **Salvar cópia**,
**Editar mais** e **Editor manual**. Pergunta sobre a foto continua indo para
o Gemini olhar/responder; comando manual simples (“mais clara”) aplica local.
Se o modelo/chave/limite recusar, ela mostra o erro em palavras simples, a
foto volta ao anexo e oferece o manual — sem fingir que editou. **Depende do
modelo de imagem aceitar a chave grátis dele** (não testado com a chave real).
Editor manual refeito: **deslizadores** de brilho, contraste, cor e nitidez
(ajustes suaves a partir da base, sem estourar), **Desfazer**, **Voltar ao
original**, girar, espelhar, cortes, preto e branco, sépia, inverter, fundo
desfocado/bordas, texto na foto, melhorar/restaurar suaves, desfocar parte
tocada e salvar cópia. Cartão do anexo ficou limpo: Editar com IA / Editor
manual / Salvar cópia.

Também na 19.0: cada opção das **Opções** só com o **sinalzinho/ícone antes
do nome**, como antes (⚡ 📱 🎨 🔐 🧠 🏭 🛠️ 🔁 👤 🔒 💡 🔊 🧹 📝 📌 🎙️ 🔋
⬆️ 🤖 ⚠️; Wi-Fi 📶 e IP 🌐). Ela está **conectada em tudo das Opções por
comando de voz/texto**: “abre as permissões/aparência/cérebro/fábrica/
ferramentas/conta/privacidade/propostas/meus aplicativos/opções”, “atualizar
aplicativo”, “ouvir resposta/repete a resposta”, “limpar conversa” (pede
confirmação), “liga/desliga a conversa contínua”, “falar com a Android”.
Avatar da Vivi **menor** (132dp, tamanho parecido com o avatar da Android),
quadrado no meio em cima com nome embaixo, animações suaves sem deformar o
rosto: balanço/respiração leve, piscada, boca mexendo ao falar e reação ao
toque. Mantida a tela da 18.0 e tudo mais. Chave Gemini salva não é apagada
ao atualizar.

# Vivi — versão 18.0

**Novidade da 18.0 — tela principal igual ao vídeo:** só a Vivi em avatar
**quadrado, no meio da tela lá em cima**, com o nome **“Vivi” embaixo dele**
(disposição parecida com a do avatar da Android, sem copiar o avatar dela),
animação nela (balanço suave contínuo, piscada simulada sem deformar o rosto,
boca/indicador mexendo enquanto fala e reação ao toque) e **chat embaixo**
(balões recentes, campo, botão +, microfone e enviar). Saíram da tela
principal os três pontinhos, as carinhas/expressões em texto e o restante
visual. As opções antigas continuam acessíveis por **toque longo na foto**
(permissões, atualização, Fábrica de IAs, editor, aparência e o resto), sem
poluir a tela. Ela **responde falando sempre**, escrevendo ou falando no
chat (TTS automático padrão); comandos **“para de falar”** e
**“volta a falar”** ligam/desligam isso. Mantido tudo da 17.0.

# Vivi — versão 17.0

**Novidade da 17.0 — nome Vivi e editor de fotos/vídeos ampliado:** o
aplicativo trocou o nome de Android 18 para só **Vivi** (rótulo na tela
inicial, título, notificações, campo de texto e apresentação; mesmo pacote
`com.eduardo.olaandroid`, atualiza por cima; foto continua a mesma). Frase de
ativação principal **“Vivi”**; “Android 18”, “Sexta-Feira” e “Olá Android”
ficam como reserva. Fotos/vídeos novos salvam nas pastas `Pictures/Vivi` e
`Movies/Vivi`, sem apagar os antigos de `Android18`.

Editor de foto no app (botões e por voz/texto na foto anexada): mais
clara/escura, contraste, cor forte/fraca, nitidez, desfocar, preto e branco,
sépia, inverter, girar, espelhar, cortes quadrado/16:9/4:5, fundo desfocado,
borda preta/branca, escrever texto na foto, melhorar qualidade (ampliar +
nitidez), restaurar simples e tocar numa parte para desfocar só ali; salva
cópia sem apagar o original. Vídeo: cortar por segundos falados
(“corta o vídeo dos 5 aos 20 segundos”) ou controles e juntar dois vídeos do
mesmo formato, salvando cópia (MediaExtractor/MediaMuxer); assistir, pesquisar
vídeo e editor do celular mantidos.

**Da lista colada, NÃO entrou (sem fingir):** remover/trocar fundo e remover
objetos de verdade por IA, restaurar/melhorar com IA de verdade, fundo de
vídeo, melhorar áudio, animações e legenda queimada no vídeo — o celular, sem
biblioteca/modelo pesado nem servidor pago, não faz isso aqui dentro; a tela
explica e oferece desfocar a parte tocada (foto) e o editor do celular (vídeo).

# Android 18 — versão 16.0

Aplicativo original para Eduardo chamar a Android por voz falando **“Android 18”**
(ou “Android dezoito”). Nome só **Android 18** (rótulo na tela inicial e título dentro;
antes era “Sexta-Feira”, e antes “Olá Android”), pacote `com.eduardo.olaandroid`
(mesmo, atualiza por cima). A foto que ele mandou em 2026-12-24
(`~/workspace/user/files/15186_0_w7gy.png`, Android 18 loira realista) é o **ícone/foto
principal** e o **fundo da tela** (escurecida atrás do conteúdo, cartões
semitransparentes) e também aparece **inteira, sem cortar**, como foto principal na
tela. Interruptor grande **“Ativo direto: escutar ‘Android 18’”** (parar/retomar).

**Novidade da 16.0 — todas as permissões no aplicativo mesmo:** Eduardo mandou
print das permissões no celular (só Microfone e Notificações) e pediu as
permissões no aplicativo, todas que precisa. Declaradas no manifesto e na tela
**🔐 Permissões** (estado + Permitir/Abrir ajuste; “Pedir as que faltam” pede em
sequência uma por vez; texto diz que ele pode negar qualquer uma e o resto
continua): microfone, notificações, **câmera**, **fotos** e **vídeos**
(`READ_MEDIA_IMAGES/VIDEO`; `READ_EXTERNAL_STORAGE` só até Android 12),
**contatos** (“liga para [nome]” e mensagem por nome acham o número e abrem
discador/WhatsApp/SMS pronto para ele confirmar — nunca liga nem envia
sozinha, por isso sem `CALL_PHONE`/`SEND_SMS`), **calendário ler/criar**
(“o que eu tenho hoje”; “marca compromisso amanhã às 9 …” grava direto se
permitido, senão abre o calendário pronto para salvar), **localização**
(“onde estou” abre o mapa no lugar dele), **registro de chamadas** (“quem me
ligou”), **alarmes exatos** (`SCHEDULE_EXACT_ALARM`, ajuste nas configurações;
lembrete usa `setExactAndAllowWhileIdle` quando permitido), instalar
atualização e exceção de bateria. Também “mostra minha última foto” e
“quantas fotos/vídeos eu tenho”. Sem a permissão, o comando pede na hora e
explica; negar não quebra o resto.

Também na 16.0, **botão “+” ao lado do microfone** na conversa (microfone
igual): tocar abre menuzinho 📷 Tirar foto / 🖼️ Foto da galeria / 🎬 Gravar
vídeo / 🎞️ Vídeo da galeria. A foto/vídeo aparece em prévia acima do campo,
ele escreve ou fala o que quer e envia junto; a foto aparece em balão na
conversa (toque nela abre o editor) e, com o cérebro ligado, vai para o
**Gemini olhar e responder sobre ela** (JPEG base64 `inline_data`, até
1024px); sem cérebro, ela avisa e oferece a edição local. Na prévia da foto:
mais clara/escura, girar, quadrado, preto e branco e salvar cópia — e por
voz/texto (“deixa mais clara”) ela edita na hora antes de enviar. Vídeo
aparece com miniatura, **▶️ Assistir** e **✂️ Editar** com o editor do
celular; sem promessa de edição livre completa de vídeo nem de gerar imagem
nova igual à Android. Histórico guarda só “[Foto enviada]”/“[Vídeo enviado]”
com o pedido, não a mídia.

**Novidade da 15.0 — ela muda a própria aparência e executa foto/vídeo:**
por voz ou texto, na hora e salvo no celular: “fundo mais claro/escuro/
normal” (passos de alpha/véu da foto), “tema escuro/claro” (claro com fundo
claro e texto escuro legível), “botões menores/maiores” (microfone/enviar e
gerais) e “letra maior/menor” (conversa), confirmando o que mudou; tela
**🎨 Aparência** nos três pontinhos com deslizadores, tema e “Voltar ao
normal”. Conversa sobre aparência sem comando claro continua indo ao Gemini.
Também: “tira uma foto” abre a câmera, “selfie” pede a frontal, “edita uma
foto” abre a galeria e editor simples no app (mais clara/escura, girar,
cortar quadrado, preto e branco) salvando **cópia** na galeria sem apagar a
original, “pesquisa vídeo de…” abre a busca no YouTube e “edita um vídeo”
abre a escolha e o editor do celular se houver (senão explica e oferece a
Play Store; sem prometer editor completo). Comando claro por voz executa já
no resultado parcial do reconhecimento, sem esperar o Gemini, com vibração
leve e confirmação curta falada; download/internet não têm garantia de
tempo. “O que ela sabe fazer” atualizado com os exemplos novos.

Também **🔐 Permissões** nos três pontinhos: cada permissão com nome simples,
para que serve, estado (permitida/falta/não precisa/não usa) e botão
Permitir/Abrir ajuste — microfone, notificações, câmera e fotos/vídeos (não
precisa: abre a câmera/galeria do celular e ele escolhe), contatos,
calendário e localização (**não usa, não pede e não estão no manifesto**),
alarmes/lembretes, instalar atualização, exceção de bateria e automáticas
(internet/vibrar/começar ao ligar). **“Pedir as que faltam”** pede uma por
vez pelo sistema; texto simples explica que algumas só nas configurações.
Manifesto só com permissões usadas (nenhuma nova na 15.0).

**Novidade da 14.0 — foto de fundo um pouquinho mais clara:** Eduardo achou o
fundo escuro demais; a foto de fundo subiu de alpha 0,28 para 0,48 e o véu
preto caiu de 190 para 120 (de 255), em todas as telas (`molduraBase()`),
mantendo texto e balões legíveis. Nada mais mudou da 13.0.

**Novidade da 13.0 — atualização só nos três pontinhos e botões menores:**
o botão “Atualizar aplicativo” **saiu do topo da conversa** (junto com barra de
progresso/status ali). Atualização fica só nos três pontinhos: sem versão nova,
o item é “⬆️ Atualizar aplicativo”; com versão nova, vira “⬆️ Atualizar
aplicativo — versão nova!” (atualiza mesmo se a conferência terminar com o menu
já aberto) e a tela de atualização mantém um toque, download único validado e
reaproveitamento do arquivo já baixado. Botões menores: microfone e enviar da
conversa 62→48dp (ainda fáceis de tocar), três pontinhos/voltar 56→48dp e
botões gerais 62→52dp de altura com fonte 19→17sp, sem apertar o texto.
Também alinhado `Config.VERSION_CODE/NAME` para 13/13.0 (estava 11/11.0,
atrás do APK 12.0). Chave Gemini salva no celular não é apagada ao atualizar.

**Correção urgente da 12.0 — conversa agora vai para o Gemini:** com a chave
salva e o cérebro ligado, Eduardo perguntou “você consegue me entender” e ela
respondeu o texto antigo “ainda não tenho cérebro de verdade aqui”. Causa:
`pensar()` sempre devolvia uma resposta local (o retorno `null` que chamava o
Gemini nunca acontecia). Agora, com o cérebro ligado, **só comando local claro**
executa no celular (abrir app, alarme, lembrete, lanterna, câmera, pesquisa,
configurações, hora/data/bateria/conta/memória/ferramentas próprias) e
**qualquer outra conversa/pergunta vai para o Gemini**; se o Gemini falhar,
aparece só o erro claro (sem internet/chave/limite), sem o texto antigo. Sem
cérebro/chave, comportamento antigo mantido (respostas simples locais).
Lanterna/alarme/bateria também só disparam como comando claro, não em conversa
sobre o assunto. Roteamento testado em espelho da lógica: “você consegue me
entender” → Gemini; “abre o WhatsApp” → local; “que horas são” → local.
**Sem chave real para testar a API** — só compilação/assinatura/Drive/URL.

**Novidade da 11.0 — Meus aplicativos nos três pontinhos:** menu ganhou
**“📱 Meus aplicativos”** com **📶 Wi-Fi** (`com.eduardo.androidapp`) e
**🌐 IP** (`com.eduardo.trocarip`); toque abre o aplicativo instalado e, se
não estiver instalado, aviso simples com botão para baixar do Drive dele
(Wi-Fi pelo link público; IP pela página do arquivo `TrocarIP.apk` no Drive).
Sistema de trocar IP **não** foi mexido — Eduardo disse que depois atualizamos
com calma. Nada mais mudou da 10.0.

**Novidade da 10.0 — cérebro inteligente Gemini (chave grátis do Eduardo):**
nos três pontinhos, **“🧠 Cérebro inteligente (Gemini)”**: botão **“Pegar chave
grátis”** abre `https://aistudio.google.com/apikey`, campo para colar a chave
(guardada **só neste celular**, em SharedPreferences privada; nunca enviada para
nós/Drive, nunca no código/APK; na tela só aparecem os últimos 4), **“Salvar e
testar chave”** (testa de verdade e, funcionando, já liga o cérebro), interruptor
**“Usar o cérebro inteligente”** e **“Apagar chave deste celular”** com
confirmação. Com chave válida e interruptor ligado, o que **não** é comando
local vai para a API do Gemini (REST `generateContent`, header `x-goog-api-key`;
modelos tentados nesta ordem: `gemini-3.5-flash-lite`, `gemini-3.8-flash`,
`gemini-flash-latest` — o 2.5 saiu do grátis para projetos novos em dez/2026),
com nome/personalidade/instruções/memória da assistente ativa e últimas ~12
mensagens no prompt; resposta curta em português, escrita no balão e falada
quando ele falou (balão “Pensando, senhor…” enquanto espera). Comandos locais
continuam executando no celular. Erros em palavras simples: sem internet, chave
errada/sem permissão, limite grátis do dia acabou (429) — volta às respostas
simples e avisa. Texto na tela/Privacidade/Avisos: com o cérebro ligado a
conversa vai para o Google; precisa internet; limite grátis por dia. **Sem
chave real para testar a API** — só compilação/assinatura/Drive/URL conferidos.

**Novidades da 9.0 (conferido contra o escopo colado do projeto Vivi):**
**Fábrica de IAs** nos três pontinhos — criar novas assistentes com nome,
personalidade/jeito de falar, instruções permanentes, **memória própria**,
**histórico próprio** e **comandos próprios**; listar, usar (nome no topo da
conversa muda), editar e apagar com confirmação; Android 18 continua a padrão.
**Criar ferramentas:** comando próprio “quando eu falar X, faça Y” (abrir
aplicativo, abrir site, pesquisar ou falar frase), pela tela ou falando na
conversa, por assistente, com lista e apagar com confirmação. **Conta e PIN
local opcional:** cadastro com nome e PIN de 4–6 números guardado só neste
celular (hash SHA-256, sem conta na internet, sem recuperação), tela de
bloqueio ao abrir se ativado, sair/bloquear, trocar PIN e desligar com o PIN.
**Privacidade:** tela com o que fica no celular, confirmação antes de apagar
memória (inclusive por voz/texto: pede “sim”), histórico, assistente e
ferramenta; nunca liga, manda mensagem ou compra sozinha. **Propostas de
melhoria:** ela sugere, ele aprova/recusa, decisão guardada como pedido para a
próxima versão — o app **não se reescreve sozinho**. **Conversa contínua**
(opcional nos três pontinhos): depois de responder por voz, ouve de novo.
**O que continua faltando do escopo original, com honestidade:** cérebro de IA
de verdade/servidor próprio (respostas seguem simples e locais, sem IA paga na
internet), cadastro/login na internet e auto-modificação do código — mudança
chega em nova versão com autorização dele.

**Novidade da 8.0:** sistema de comandos — o que ele mandar por voz ou texto,
ela executa o que o Android permite: abrir aplicativos pelo nome (lista ampliada:
Mapas, Spotify, Netflix, Fotos/Galeria, Calendário, Relógio, Mensagens, Contatos,
Telefone, Arquivos, Mercado Livre, Shopee, iFood, Uber, Calculadora, Tradutor e
os de antes), criar **alarme** (“alarme às 7 da manhã”, “me acorda às 6 e meia”,
intent oficial do relógio), **lembrete** guardado no app com notificação na hora
(“me lembra daqui a 10 minutos de…”, “amanhã às 9…”), **lanterna** ligar/desligar,
câmera, configurações de Wi-Fi/Bluetooth/som/brilho, **pesquisa** no Google e no
YouTube, abrir site falado, hora/data/**bateria**, conta simples e memória.
Responde falado e escrito o que fez (“Pronto, senhor, abri o WhatsApp”). **Nunca
liga, manda mensagem ou compra sozinha:** ligar abre o discador (com o número, se
ele falar o número) para ele confirmar; mensagem abre WhatsApp/SMS com o texto
pronto para ele escolher quem recebe e enviar. Menu três pontinhos ganhou
**“⚡ O que ela sabe fazer”**, lista de comandos com exemplos para tocar e testar.
Nova permissão: `com.android.alarm.permission.SET_ALARM` (criar alarme).

**Correção urgente do download da atualização (8.0):** o erro “Ocorreu um
problema ao analisar o pacote” era porque o APK estava **privado** no Drive e o
download dentro do app recebia a **página HTML de login do Google** (919 KB) em
vez do APK — e a conferência antiga só olhava o tamanho. Agora: (1) a URL de
download é a direta (`drive.usercontent.google.com/download?...&confirm=t`);
(2) o `OlaAndroid.apk` ficou com **leitura pública por link** (só o APK do app
dele, sem dados pessoais; `allowFileDiscovery: false`), sem o que o Drive não
entrega o binário para download direto; (3) antes de abrir o instalador, o app
**valida o arquivo** (cabeçalho ZIP `PK` + `AndroidManifest.xml` e `classes.dex`
dentro), apaga arquivo inválido e **baixa de novo uma vez**, com erro claro se
falhar de novo. Testado com `curl` em 2026-12-24: URL nova devolve
`application/octet-stream`, 759.543 bytes, SHA-256 idêntico ao APK publicado.
**Transição:** a URL antiga gravada na 7.0 ainda devolve HTML mesmo com o arquivo
público, então **desta vez** ele baixa pelo link direto de download (abre no
navegador e instala); da 8.0 em diante o botão de um toque volta a funcionar.

**Novidade da 7.0:** tela limpa igual à conversa com a Android: só o chat
visível (três pontinhos ⋮ no canto superior esquerdo, foto pequena + “Android 18”,
balões ocupando a tela e, embaixo, só campo de texto, microfone e enviar; fundo
preto com a foto escurecida discreta). Todas as opções foram para dentro do menu
dos três pontinhos, em lista grande fácil de tocar: Avatar interativo, Ouvir
resposta, Limpar conversa, Memória, Instruções permanentes, Ativo direto
ligar/desligar, Exceção de bateria, Atualizar aplicativo, Falar com a Android de
verdade e Avisos/limitações — cada uma abre sua tela própria com botão voltar
(← e também o botão voltar do celular). Na época o botão aparecia no
topo com versão nova; desde a 13.0 fica só nos três pontinhos.

**Novidades da 6.0:** seção **Avatar** interativo sobre a foto inteira: respiração/
balanço leve, piscada simulada só na expressão escrita (sem deformar o rosto),
expressão em texto/ícone, toque por região aproximada (cabeça/cabelo, rosto,
braço esquerdo/direito do lado da tela, mãos) com reação curta falada e escrita,
vibração leve, pulso/inclinação da foto e frases que variam no toque repetido,
sem tom sexualizado; botões de expressão **Feliz, Surpresa, Calma, Pensando**;
e a expressão muda conforme palavras simples da conversa (oi, obrigado, triste,
feliz, tchau, pergunta). Animação simples na foto, não pessoa 3D de verdade, e
ela não se altera sozinha — mudança chega em nova versão, com autorização dele.
**Atualização com um toque só:** “Atualizar aplicativo” baixa **uma vez** dentro
do app, mostra progresso, abre o instalador do Android automaticamente ao
terminar e, se a versão nova já foi baixada, reaproveita o arquivo sem baixar de
novo nem pedir segundo toque no app. Fora da Play Store, o Android ainda pede a
confirmação final de instalar por segurança (e, na primeira vez, permitir este
app instalar) — isso não dá para pular, e está explicado na tela.

**Novidade da 5.0:** a tela principal virou uma **conversa preta parecida com um
aplicativo de chat** (visual próprio, não cópia do aplicativo da empresa): foto e
nome no topo, balões de conversa, campo de texto embaixo, botão de microfone 🎤
para falar, botão enviar ➤, botão **“🔊 Ouvir resposta”** (TTS pt-BR) e **“Limpar
conversa”** com confirmação. **Histórico guardado no celular** (últimas 200
mensagens, continua ao fechar/abrir), **memória local** (“lembra que …”, seção
Memória para ver/apagar item a item) e **instruções permanentes editáveis**
(seção própria, salvas no celular). Respostas simples locais e honestas:
cumprimentos, hora/data, conta simples, guardar/consultar memória, abrir
aplicativos pelo nome (WhatsApp, YouTube, Drive, Wi-Fi, IP, Chrome, Facebook,
Instagram, Telegram, Play Store, Gmail, TikTok, câmera, configurações) e, para
pergunta difícil, dizer que ainda não tem cérebro de verdade e oferecer o botão
**“Falar com a Android de verdade”** (abre o assistente padrão/Muse). Sem
servidor próprio, sem IA grátis prometida e sem pedir todas as permissões — só
as necessárias. Ao tocar no microfone do chat, a escuta ativa pausa e volta
sozinha depois.
O arquivo no Drive continua chamando `OlaAndroid.apk`.

## O que ele faz

- **Ativo direto:** na primeira abertura pede permissão de **microfone** e
  **notificação** e já começa escutando, sem precisar ligar interruptor. Só para se
  ele parar no interruptor ou no botão **Parar** da notificação fixa
  **“Android 18 escutando”** (estado salvo).
- Serviço em primeiro plano `START_STICKY`, vigia por alarme a cada ~15 minutos e
  vigia interno: se o Android matar, tenta religar; volta após reiniciar o celular
  e após atualizar o app; ao abrir o app, confere e religa se estava ativo.
- Seção **“Ficar ativo direto (bateria)”** com botão **“Permitir ficar sempre
  ativo”**, que abre o ajuste oficial de exceção de otimização de bateria; sem
  isso o Samsung pode dormir o app. A tela mostra se a bateria já está liberada.
- Ciclos de reconhecimento mais longos e reinício rápido em erro/sem fala, com
  recriação do reconhecedor em erro repetido, para travar menos e apitar menos.
- Reconhecimento de fala do Android em **português (pt-BR)**, em ciclos, procurando
  principalmente **“android 18” / “android dezoito”** e variações: “olá android 18”,
  “ei android dezoito”, “android 18 se ative”. **“Sexta-Feira” e “Olá Android”
  continuam como reserva**
  (“android se ative”, “ei android” etc.).
- **Resposta o mais rápida possível (meta: cerca de 1 segundo, sem garantia):**
  dispara já no **resultado parcial** do reconhecimento, sem esperar o fim da fala;
  TTS **pré-inicializado e aquecido** na criação do serviço; vibração imediata e
  abertura do assistente **na hora, sem esperar a fala terminar**; reinícios de ciclo
  mais curtos. Depende do reconhecimento/internet/celular — pode passar de 1 segundo.
- Ao ouvir a frase: **vibra**, fala **“À disposição, senhor”** (voz do Android em pt-BR,
  se disponível) e tenta abrir o **assistente padrão** do celular
  (`ACTION_ASSIST`, depois `ACTION_VOICE_COMMAND`). Como o Muse é o assistente padrão
  do A14 dele, a intenção é abrir o Muse — mas o pacote do Muse não foi inventado no
  código. Se o Android barrar a abertura em segundo plano, o app mostra a própria tela
  com botão grande **“Abrir assistente”**.
- Estado do interruptor **salvo**; após reiniciar o celular, tenta voltar a escutar se
  estava ligado e a permissão de microfone continua concedida. Se o Android barrar o
  serviço de microfone no boot, aparece notificação para tocar e abrir o app.
- Mostra última frase ouvida e última fala entendida, para ele conferir se está ouvindo.
- **Atualização igual aos outros apps:** ao entrar, consulta `ola-android-version.json`
  no Drive; se houver versão maior, o item nos três pontinhos vira
  **“⬆️ Atualizar aplicativo — versão nova!”** (nada no topo da conversa).
  Na tela de atualização, um toque baixa
  uma vez dentro do app e abre o instalador; nada instala sozinho, o Android
  sempre pede a confirmação final dele.

## Limitações honestas (também escritas na tela do app)

- **Não é igual ao “Ok Google”**: aquilo usa peça especial de baixo consumo do celular
  (wake word de hardware). App comum só escuta com o microfone ligado pelo interruptor,
  com notificação fixa visível.
- **Celular bloqueado no bolso pode não ouvir** — não prometer wake word com tela
  bloqueada. Tela ligada e perto dele funciona melhor.
- **Ativo direto gasta bateria**; o reconhecimento em ciclos pode fazer sons
  curtos do sistema em alguns aparelhos e depende de internet/serviço do Google em
  muitos celulares.
- **Nós não gravamos nem enviamos nada.** Quem transforma fala em texto é o
  reconhecimento do Android, que pode usar o serviço do Google.
- Abrir o assistente a partir do serviço pode ser barrado pelas regras de abertura em
  segundo plano do Android; nesse caso fica o botão “Abrir assistente” na tela.

## Arquivos no Google Drive do Eduardo

- `OlaAndroid.apk` — ID `1AAnXg1tRwtDdQ9_JVHXSDUkjRqECCRp2`, **leitura pública por link**
  desde a 8.0 (necessário para o download direto entregar o APK binário; só o APK,
  sem dados pessoais), 775.927 bytes, MD5 `2404fe528321545157777df530ace462` conferido após a 10.0 em 2026-12-24 (download direto testado com curl: octet-stream, SHA-256 `bd180b260fb7e2881c2aaf182838cd1b3592db61c1ac2c5038bf701452e935ba` idêntico).
- `ola-android-version.json` — ID `1mUj8hVy5aXgA6Ogqi0C-juQ8RBcYkuJi`, leitura pública
  por link (só o número da versão: `{"versionCode":10,"versionName":"10.0"}`).

**Como publicar a próxima versão:** compilar, substituir primeiro o `OlaAndroid.apk`
no Drive (mesmo ID acima; manter leitura por link, senão o download direto volta a entregar HTML) e **só depois** atualizar o
`ola-android-version.json` (mesmo ID acima) com o número novo.

## Como instalar (APK de teste)

1. Abrir o Drive no celular e tocar em `OlaAndroid.apk`.
2. Instalar; o Android pode avisar que é aplicativo de fora da Play Store e pedir
   permissão de fonte desconhecida — só permitir se confiar neste arquivo.
3. Abrir **Android 18**, permitir microfone e notificação (já começa escutando),
   tocar em **“Permitir ficar sempre ativo”** e falar “Android 18”.

## Para compilar de novo

Requer JDK 17 e Android SDK com platform 34 e build-tools 34.0.0:

```sh
JAVA_HOME=/caminho/do/jdk ANDROID_SDK_ROOT=/caminho/do/sdk ./build.sh
```

Gera `OlaAndroid.apk` (versão 10.0, versionCode 10, minSdk 26, targetSdk 34) assinado com
chave de depuração (teste), mesma chave dos outros apps dele. Não é versão de loja.
Permissões: `RECORD_AUDIO`, `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`,
`FOREGROUND_SERVICE_MICROPHONE`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`,
`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, `REQUEST_INSTALL_PACKAGES` (abrir o instalador da atualização baixada uma vez) e `INTERNET`
(consultar versão nova, reconhecer fala e, com o cérebro ligado, falar com o Gemini).

**Não testado no celular do Eduardo** — só compilação, assinatura e conferência do Drive.

## 121.0 — Arquitetura Central completa (funcional primeiro)
Backend em `~/workspace/vivi-central4/` (Core/Router/Memory/Planner/
Executor/Developer/Tester/Updater, adaptadores oficiais com chave só no
servidor, memória SQLite 3 camadas, testes passando). No app: memória da
arquitetura semeada e comando "arquitetura/central completa" responde
curto. Papéis: ChatGPT planejamento, Gemini multimodal, Claude revisão,
DeepSeek programação; sem chamar as quatro sempre; sem prometer API
grátis ilimitada. Publicada no Drive (APK primeiro, JSON depois, mesmos
IDs), hash de volta idêntico. Não testada no celular dele.
