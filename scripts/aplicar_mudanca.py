#!/usr/bin/env python3
"""82.0: montador da autoatualização da Vivi.

Por que ela não montava sozinha (conferido em 2026-12-25):
sincronização, pedido, tentativa de correção e alerta para a
Android funcionavam (#16/#17/#18 botões; #19/#20/#21 Conectada,
já com o montador reforçado da 80.0 sincronizado às 15:50 UTC).
Quem falhava era a edição do servidor grátis: o trecho
"procurar" devolvido pelo modelo não casava o código exato.
O pedido dele nem sempre cita o texto visível ("tira aquele
nome embaixo do seu nome" não diz "Conectada"), então o trecho
certo ia enterrado num contexto grande e sem número de linha,
e a correção repetia o mesmo prompt enorme.

82.0:
- receitas determinísticas primeiro, sem depender de modelo,
  para mudança simples de tela: tirar/esconder/mostrar elemento
  pelo texto visível ou sinônimo conhecido (status Conectada
  embaixo do nome, fileira de botões/chips), trocar texto
  citado e letra maior/menor;
- contexto focado e numerado: sinônimos expandem a busca
  (perfil/status -> Conectada; botões -> Atualizar/Opções/
  Ligação/Resumo/chip), trechos exatos com número de linha;
- edição por procurar/substituir OU por linha_inicio/linha_fim
  ancorada na primeira linha esperada, validada (arquivo,
  faixa, chaves balanceadas, sem mexer em versão);
- se não casar, correção focada: erro + trecho real mais
  próximo numerado + tentativa anterior, duas rodadas em
  todas as rotas grátis, antes de desistir;
- motivo real no registro (::error::), sem culpar segredo.
Servidores gratuitos sem chave primeiro; Gemini só se o
segredo existir. Nenhum segredo é impresso.
"""
import concurrent.futures, difflib, http.client, json, os, re, subprocess, sys, time
import unicodedata, urllib.request
from sanitizar_prompt import sanitizar_prompt

pedido = os.environ.get("PEDIDO", "").strip()
chave = os.environ.get("GEMINI_API_KEY", "").strip()
if not pedido:
    print("Sem pedido."); sys.exit(1)

m = re.search(r"Pedido do Eduardo:\s*(.+)", pedido, re.S)
pedido_limpo = (m.group(1).split("Especificação preparada")[0].strip()
                if m else pedido)
# A correção automática cola o erro anterior no pedido; a
# mudança pedida é a primeira frase.
pedido_mudanca = re.split(r"\.\s*Corrija o erro da montagem anterior",
                          pedido_limpo)[0].strip()

def _norm(x):
    return "".join(c for c in unicodedata.normalize("NFKD", x.lower())
                   if not unicodedata.combining(c))

PN = _norm(pedido_mudanca)
arquivos = []
for raiz, _, nomes in os.walk("app/src/main/java"):
    for n in nomes:
        if n.endswith(".java"):
            arquivos.append(os.path.join(raiz, n))
arquivos.sort()
MAIN = "app/src/main/java/com/eduardo/olaandroid/MainActivity.java"

def ler(arq):
    return open(arq, encoding="utf-8").read()

def gravar(arq, texto):
    open(arq, "w", encoding="utf-8").write(texto)

def balanceado(texto):
    # Chaves fora de string/comentário de linha, de forma simples.
    sem = re.sub(r'"(?:\\.|[^"\\])*"', '""', texto)
    sem = re.sub(r"//[^\n]*", "", sem)
    return sem.count("{") - sem.count("}")

def validar(arq, antes, depois):
    if antes == depois:
        return "sem mudança"
    if arq != MAIN:
        return "edição bloqueada: somente MainActivity.java é editável automaticamente"
    va = re.search(r"VERSION_CODE = \d+", antes)
    vd = re.search(r"VERSION_CODE = \d+", depois)
    if va and vd and va.group(0) != vd.group(0):
        return "edição tentou mexer na versão"
    if balanceado(antes) != balanceado(depois):
        return "chaves desbalanceadas depois da edição"
    # A atualização visual não pode remover os pontos de autenticação.
    for marcador in ("AutenticacaoVivi.aplicar(",
                     "AutenticacaoVivi.enrolar(",
                     'setRequestProperty("Authorization"'):
        if depois.count(marcador) < antes.count(marcador):
            return f"edição bloqueada: tentou remover proteção {marcador}"
    return ""

# ------------------------------------------------------------------
# Receitas determinísticas (mudança simples de tela, sem modelo)
# ------------------------------------------------------------------
REMOVER = any(v in PN for v in ("tira", "tirar", "tire", "remove", "remover",
                                "remova", "esconde", "esconder", "esconda",
                                "apaga", "apague", "some",
                                "sumir", "sem "))
MOSTRAR = any(v in PN for v in ("mostra", "mostrar", "volta", "voltar",
                                "coloca de volta", "exibe", "exibir"))

def comentar_linha(linhas, i, motivo):
    indent = linhas[i][:len(linhas[i]) - len(linhas[i].lstrip())]
    linhas[i] = f"{indent}// {motivo}\n"

def receita_status_perfil():
    """Tirar o texto de status (Conectada) embaixo do nome."""
    if not REMOVER:
        return None
    if not any(v in PN for v in ("conectada", "status", "perfil",
                                 "embaixo do", "abaixo do")):
        return None
    if not os.path.exists(MAIN):
        return None
    antes = ler(MAIN)
    # 82.0: status opcional por preferencia local.
    if "KEY_MOSTRAR_STATUS82, true" in antes:
        depois = antes.replace("KEY_MOSTRAR_STATUS82, true",
                               "KEY_MOSTRAR_STATUS82, false", 1)
        if not validar(MAIN, antes, depois):
            gravar(MAIN, depois)
            return "receita determinística: status do perfil fora (preferência)"
    linhas = antes.splitlines(keepends=True)
    variaveis = set()
    mexeu = []
    for i, linha in enumerate(linhas):
        if "Conectada" not in linha or len(linha) > 160:
            continue
        if linha.strip().startswith("//"):
            continue
        if "MEMORIA" in linha or "INSTRUCOES" in linha:
            continue
        if not re.search(r'setText\(|texto\(|TextView|=\s*"', linha):
            continue
        v = re.search(r"(\w+)\.setText\(", linha)
        if v:
            variaveis.add(v.group(1))
        v = re.search(r"(\w+)\s*=\s*(?:texto|new TextView)", linha)
        if v:
            variaveis.add(v.group(1))
        comentar_linha(linhas, i,
                       "status embaixo do nome removido a pedido dele")
        mexeu.append(i + 1)
    if not mexeu:
        return None
    for i, linha in enumerate(linhas):
        for v in variaveis:
            if re.search(rf"\.addView\(\s*{re.escape(v)}\b", linha):
                comentar_linha(linhas, i,
                               "status embaixo do nome removido")
                mexeu.append(i + 1)
    depois = "".join(linhas)
    erro = validar(MAIN, antes, depois)
    if erro:
        return None
    gravar(MAIN, depois)
    return f"receita determinística: status do perfil fora (linhas {mexeu})"

def receita_fileira_botoes():
    """Tirar a fileira de botões/chips do chat."""
    if not REMOVER:
        return None
    if not any(v in PN for v in ("botao", "botoes", "chip", "fileira")):
        return None
    if not os.path.exists(MAIN):
        return None
    antes = ler(MAIN)
    if "KEY_MOSTRAR_FILEIRA82, true" in antes:
        depois = antes.replace("KEY_MOSTRAR_FILEIRA82, true",
                               "KEY_MOSTRAR_FILEIRA82, false", 1)
        if not validar(MAIN, antes, depois):
            gravar(MAIN, depois)
            return "receita determinística: fileira de botões fora (preferência)"
    linhas = antes.splitlines(keepends=True)
    # Variáveis que parecem a fileira: nome com fileira/chips/
    # botoes, ou linha que cria chip com rótulo conhecido.
    variaveis = set()
    for linha in linhas:
        v = re.search(r"(\w*(?:[Ff]ileira|[Bb]otoesChat|[Cc]hipsChat)\w*)\s*=",
                      linha)
        if v and "LinearLayout" in linha:
            variaveis.add(v.group(1))
    mexeu = []
    for i, linha in enumerate(linhas):
        for v in variaveis:
            if re.search(rf"\.addView\(\s*{re.escape(v)}\b", linha) \
                    and not linha.strip().startswith("//"):
                comentar_linha(linhas, i,
                               "fileira de botões removida a pedido dele")
                mexeu.append(i + 1)
    if not mexeu:
        return None
    depois = "".join(linhas)
    if validar(MAIN, antes, depois):
        return None
    gravar(MAIN, depois)
    return f"receita determinística: fileira de botões fora (linhas {mexeu})"

def receita_texto_citado():
    """Trocar texto citado e esconder/mostrar pelo texto visível."""
    # "muda o texto X para Y" / 'troca "X" por "Y"'
    m = re.search(r'(?:texto|nome|rotulo)\s+["“]?(.+?)["”]?\s+'
                  r'(?:para|por)\s+["“]?(.+?)["”]?\.?$',
                  pedido_mudanca, re.I)
    if m and any(v in PN for v in ("muda", "troca", "renomeia")):
        velho, novo = m.group(1).strip(), m.group(2).strip()
        for arq in arquivos:
            antes = ler(arq)
            if antes.count(f'"{velho}"') == 1:
                depois = antes.replace(f'"{velho}"', f'"{novo}"', 1)
                if not validar(arq, antes, depois):
                    gravar(arq, depois)
                    return f'receita determinística: texto "{velho}" -> "{novo}"'
        return None
    if not (REMOVER or MOSTRAR):
        return None
    citados = re.findall(r'["“]([^"”]{2,40})["”]', pedido_mudanca)
    for termo in citados:
        for arq in arquivos:
            antes = ler(arq)
            linhas = antes.splitlines(keepends=True)
            for i, linha in enumerate(linhas):
                if termo not in linha or len(linha) > 200:
                    continue
                v = re.search(r"(\w+)\.setText\(", linha)
                if not v:
                    continue
                indent = linha[:len(linha) - len(linha.lstrip())]
                vis = "View.VISIBLE" if MOSTRAR and not REMOVER \
                    else "View.GONE"
                linhas.insert(i + 1,
                              f"{indent}{v.group(1)}.setVisibility({vis});\n")
                depois = "".join(linhas)
                if not validar(arq, antes, depois):
                    gravar(arq, depois)
                    return (f'receita determinística: "{termo}" '
                            f'{"mostrado" if vis.endswith("VISIBLE") else "escondido"}')
    return None

def receita_letra():
    if "letra" not in PN:
        return None
    maior = any(v in PN for v in ("maior", "aumenta", "grande"))
    menor = any(v in PN for v in ("menor", "diminui", "pequena"))
    if maior == menor or not os.path.exists(MAIN):
        return None
    antes = ler(MAIN)
    m = re.search(r"(tamanhoLetraConversa\(\) \{ return )(\d+)", antes)
    if not m:
        return None
    base = int(m.group(2)) + (1 if maior else -1)
    if not 11 <= base <= 22:
        return None
    depois = antes[:m.start(2)] + str(base) + antes[m.end(2):]
    if validar(MAIN, antes, depois):
        return None
    gravar(MAIN, depois)
    return f"receita determinística: letra {'maior' if maior else 'menor'}"

def tentar_receitas():
    for receita in (receita_status_perfil, receita_fileira_botoes,
                    receita_texto_citado, receita_letra):
        try:
            feito = receita()
        except Exception as e:
            print(f"Receita {receita.__name__} falhou: {e}")
            feito = None
        if feito:
            print(feito)
            return True
    return False

# ------------------------------------------------------------------
# Contexto focado e numerado para o modelo
# ------------------------------------------------------------------
SINONIMOS = {
    "perfil": ["conectada", "status", "nome", "avatar"],
    "embaixo": ["conectada", "status"],
    "nome": ["conectada", "status", "nomeativa"],
    "botao": ["atualizar", "opcoes", "ligacao", "resumo", "chip",
              "fileira"],
    "botoes": ["atualizar", "opcoes", "ligacao", "resumo", "chip",
               "fileira"],
    "chip": ["atualizar", "resumo", "fileira"],
    "letra": ["settextsize", "tamanholetra"],
    "cor": ["settextcolor", "setbackgroundcolor", "color."],
    "fundo": ["setbackground", "fundo"],
    "foto": ["avatar", "foto"],
    "voz": ["tts", "falar", "voz"],
    "brilho": ["brilho", "brightness"],
    "atualizar": ["atualizacao", "versao"],
}
PARADAS = {"quero", "voce", "para", "essa", "esse", "isso", "aquela",
           "aquele", "atualizacao", "aplicativo", "senhor", "fazer",
           "antes", "depois", "quando", "comando", "comandos",
           "tira", "tirar", "muda", "mudar", "coloca", "colocar"}
_palavras = [w for w in re.findall(r"[a-z]{3,}", PN)
             if w not in PARADAS]
_termos = list(dict.fromkeys(
    _palavras + [s for w in _palavras for s in SINONIMOS.get(w, [])]
    + [_norm(c) for c in re.findall(r'["“]([^"”]{2,40})["”]',
                                    pedido_mudanca)]))

def trechos_numerados(arq, teto):
    linhas = ler(arq).splitlines()
    pontos = []
    for i, linha in enumerate(linhas):
        nl = _norm(linha)
        p = sum(3 if t in ("conectada", "atualizar", "resumo") else 1
                for t in _termos if t and t in nl)
        if p:
            pontos.append((p, i))
    pontos.sort(key=lambda x: (-x[0], x[1]))
    marcados, usados = set(), 0
    for _, i in pontos:
        janela = set(range(max(0, i - 10), min(len(linhas), i + 11)))
        custo = sum(len(linhas[j]) + 8 for j in janela - marcados)
        if usados + custo > teto and marcados:
            continue
        marcados |= janela
        usados += custo
        if usados >= teto:
            break
    if not marcados:
        return ""
    partes, inicio, anterior = [], None, None
    for i in sorted(marcados) + [None]:
        if inicio is None:
            inicio = anterior = i
            continue
        if i is None or i > anterior + 1:
            partes.append("\n".join(
                f"{j + 1}| {linhas[j]}"
                for j in range(inicio, anterior + 1)))
            inicio = i
        anterior = i if i is not None else anterior
    return "\n...\n".join(partes)

def montar_contexto(teto_total=30000):
    contexto = "Arquivos Java: " + ", ".join(arquivos) + "\n"
    # MainActivity primeiro (é onde mora a tela), depois os outros.
    ordem = ([MAIN] if MAIN in arquivos else []) + \
        [a for a in arquivos if a != MAIN]
    for arq in ordem:
        if len(contexto) >= teto_total:
            break
        trecho = trechos_numerados(
            arq, 22000 if arq == MAIN else 6000)
        if trecho:
            contexto += (f"\n===== {arq} (trechos numerados; copie "
                         f"o código EXATO, sem o número) =====\n"
                         + trecho + "\n")
    return contexto[:teto_total]

PROMPT_BASE = (
    "Você mantém o aplicativo Android Vivi (Java puro, sem Gradle, "
    "pacote com.eduardo.olaandroid). Aplique SOMENTE a mudança "
    "pedida, do jeito mais simples e pequeno possível, sem quebrar "
    "o resto. Textos em português simples chamando o dono de "
    "senhor. Não remova confirmações de segurança para apagar, "
    "ligar, mandar mensagem, comprar ou trocar foto/perfil. Não "
    "mexa em versão (o sistema sobe a versão sozinho).\n\n"
    f"PEDIDO DO EDUARDO:\n{pedido_mudanca}\n\n"
    f"CÓDIGO ATUAL:{montar_contexto()}\n\n"
    "Responda SOMENTE com JSON neste formato: "
    "{\"edits\":[{\"arquivo\":\"app/src/main/java/com/eduardo/"
    "olaandroid/MainActivity.java\",\"linha_inicio\":123,"
    "\"linha_fim\":125,\"primeira_linha\":\"código exato da linha "
    "123, sem o número\",\"substituir\":\"trecho novo\"}]}. "
    "Regras: no máximo 3 edits; use os números de linha dos "
    "trechos acima; 'primeira_linha' copiada caractere por "
    "caractere; faixa de 1 a 12 linhas; 'substituir' é o trecho "
    "já com a mudança (pode ser vazio para remover linhas). "
    "Alternativa aceita: \"procurar\" com trecho exato único de "
    "1 a 6 linhas e \"substituir\". Não invente código que não "
    "está acima. Sem explicação, só o JSON."
)

# 82.0: para CODIGO, melhor gratis primeiro (pedido dele: "colocar
# um pouquinho melhor... vai resolver esse tipo de coisa"), tudo
# sem chave nova e sem pagar. Servidor dela na Cloudflare gira
# Workers AI modelo grande; OVH com modelos fortes; Kilo,
# Pollinations e LLM7 de reserva. Gemini so se o segredo existir.
ROTAS = (
    ("https://vivi.eduardoferr27.workers.dev/v1/chat/completions", "vivi"),
    ("https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "gpt-oss-120b"),
    ("https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Mistral-Small-3.2-24B-Instruct-2506"),
    ("https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Meta-Llama-3_3-70B-Instruct"),
    ("https://ai-gateway.kilo.ai/api/v1/chat/completions", "kilo-auto/free"),
    ("https://vivi.eduardoferr27.workers.dev/v1/chat/completions", "vivi"),
    ("https://text.pollinations.ai/openai", "openai"),
    ("https://api.llm7.io/v1/chat/completions", "default"),
)

def _uma_rota(url, modelo, prompt):
    # Última barreira: não transmitir credenciais encontradas no código/pedido.
    prompt_rota = sanitizar_prompt(prompt)
    if "pollinations" in url and len(prompt_rota) > 14000:
        # 137: truncar SOMENTE o texto ja sanitizado, nunca o original.
        prompt_rota = prompt_rota[:7000] + "\n...\n" + prompt_rota[-6000:]
    corpo = json.dumps({
        "model": modelo, "temperature": 0.2, "max_tokens": 8000,
        "messages": [{"role": "user",
                      "content": prompt_rota}]}).encode()
    req = urllib.request.Request(
        url, data=corpo,
        headers={"Content-Type": "application/json",
                 "X-Cliente": "vivi-montador",
                 "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) "
                 "AppleWebKit/537.36 Chrome/120 Safari/537.36"})
    with urllib.request.urlopen(req, timeout=60) as r:
        try:
            bruto = r.read()
        except http.client.IncompleteRead as e:
            bruto = e.partial
        dados = json.loads(bruto.decode("utf-8", "replace"))
    return modelo, (dados["choices"][0]["message"].get("content") or "")

def _gemini(prompt):
    prompt = sanitizar_prompt(prompt)
    corpo = json.dumps({
        "contents": [{"parts": [{"text": prompt}]}],
        "generationConfig": {"temperature": 0.2,
                             "maxOutputTokens": 32768}}).encode()
    for modelo in ("gemini-2.5-flash", "gemini-2.5-flash-lite",
                   "gemini-flash-latest"):
        req = urllib.request.Request(
            "https://generativelanguage.googleapis.com/v1beta/models/"
            f"{modelo}:generateContent",
            data=corpo,
            headers={"Content-Type": "application/json",
                     "x-goog-api-key": chave})
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                dados = json.load(r)
            texto = dados["candidates"][0]["content"]["parts"][0]["text"]
            if texto and "substituir" in texto:
                return modelo, texto
        except Exception as e:
            print(f"{modelo}: {e}")
    return "gemini", ""

def candidatos(prompt):
    """82.0: corrida paralela — primeira edicao valida vence.

    Todas as rotas fortes gratis saem juntas; quem responder
    primeiro com diff e tentado primeiro, sem esperar as outras
    em fila. Gemini entra na corrida so se o segredo existir.
    """
    inicio = time.time()
    trabalhos = {}
    with concurrent.futures.ThreadPoolExecutor(
            max_workers=len(ROTAS) + 1) as ex:
        for url, modelo in ROTAS:
            trabalhos[ex.submit(_uma_rota, url, modelo, prompt)] = modelo
        if chave:
            trabalhos[ex.submit(_gemini, prompt)] = "gemini"
        for futuro in concurrent.futures.as_completed(trabalhos):
            modelo = trabalhos[futuro]
            try:
                nome, texto = futuro.result()
            except Exception as e:
                detalhe = ""
                try:
                    detalhe = e.read().decode()[:200]
                except Exception:
                    pass
                print(f"{modelo}: {e} {detalhe} "
                      f"({time.time() - inicio:.1f}s)")
                continue
            if texto and ("substituir" in texto or "+++" in texto):
                print(f"Diff recebido de {nome} "
                      f"em {time.time() - inicio:.1f}s.")
                yield texto
            else:
                print(f"{nome}: resposta sem diff "
                      f"({time.time() - inicio:.1f}s)")

def trecho_mais_proximo(arq, procurado):
    """Trecho real numerado mais parecido com o que não casou."""
    if not procurado or not os.path.exists(arq):
        return ""
    linhas = ler(arq).splitlines()
    alvo = procurado.strip().splitlines()[0].strip()
    if not alvo:
        return ""
    melhor, nota = None, 0.0
    for i, linha in enumerate(linhas):
        n = difflib.SequenceMatcher(None, alvo, linha.strip()).ratio()
        if n > nota:
            melhor, nota = i, n
    if melhor is None or nota < 0.35:
        return ""
    ini, fim = max(0, melhor - 12), min(len(linhas), melhor + 13)
    return (f"\nTrecho REAL mais próximo em {arq} "
            f"(linhas {ini + 1} a {fim}):\n" + "\n".join(
                f"{j + 1}| {linhas[j]}" for j in range(ini, fim)))

def aplicar_um_edit(ed):
    arq = str(ed.get("arquivo", "")).strip()
    substituir = str(ed.get("substituir", ""))
    if arq != MAIN:
        return False, "arquivo fora da lista segura; somente MainActivity.java pode ser alterado", ""
    if not os.path.exists(arq):
        return False, f"arquivo não existe: {arq}", ""
    antes = ler(arq)
    linhas = antes.splitlines(keepends=True)
    # Forma ancorada por linhas.
    if ed.get("linha_inicio") is not None:
        try:
            ini = int(ed["linha_inicio"]) - 1
            fim = int(ed.get("linha_fim", ed["linha_inicio"])) - 1
        except Exception:
            return False, "linha_inicio/linha_fim inválidos", ""
        if not (0 <= ini <= fim < len(linhas)) or fim - ini > 11:
            return False, (f"faixa de linhas {ini + 1}-{fim + 1} "
                           f"fora do arquivo ({len(linhas)} linhas)"), ""
        esperada = str(ed.get("primeira_linha", "")).strip()
        if esperada and linhas[ini].strip() != esperada:
            return (False,
                    f"linha {ini + 1} não é a esperada; o código real "
                    f"está no trecho abaixo",
                    trecho_mais_proximo(arq, esperada))
        indent = linhas[ini][:len(linhas[ini]) - len(linhas[ini].lstrip())]
        novas = []
        for l in substituir.strip("\n").splitlines():
            novas.append((l if l.startswith((" ", "\t"))
                          else indent + l) + "\n" if l.strip() else "\n")
        depois = "".join(linhas[:ini] + novas + linhas[fim + 1:])
    else:
        procurar = str(ed.get("procurar", ""))
        if not procurar or procurar == substituir:
            return False, "edit sem mudança", ""
        if antes.count(procurar) == 1:
            depois = antes.replace(procurar, substituir, 1)
        else:
            alvo = [l.strip() for l in procurar.strip("\n").splitlines()]
            achados = []
            if alvo and all(alvo):
                for i in range(len(linhas) - len(alvo) + 1):
                    if [l.strip() for l in linhas[i:i + len(alvo)]] == alvo:
                        achados.append(i)
            if len(achados) != 1:
                return (False,
                        f"trecho 'procurar' aparece "
                        f"{antes.count(procurar)} vez(es) exato e "
                        f"{len(achados)} com folga de espaços em {arq}; "
                        "precisa ser único",
                        trecho_mais_proximo(arq, procurar))
            i = achados[0]
            indent = linhas[i][:len(linhas[i]) - len(linhas[i].lstrip())]
            novas = [(indent + l.strip() if l.strip() else "") + "\n"
                     for l in substituir.strip("\n").splitlines()]
            depois = "".join(linhas[:i] + novas + linhas[i + len(alvo):])
    erro = validar(arq, antes, depois)
    if erro:
        return False, erro, ""
    gravar(arq, depois)
    return True, "", ""

def tentar_aplicar(texto):
    limpo = re.sub(r"^```(?:json)?\s*|\s*```$", "", texto.strip())
    i, j = limpo.find("{"), limpo.rfind("}")
    if i >= 0 and j > i and "substituir" in limpo:
        try:
            dados = json.loads(limpo[i:j + 1])
        except Exception as e:
            return False, f"JSON inválido: {e}", ""
        edits = dados.get("edits") or []
        if not edits or len(edits) > 3:
            return False, "edits vazio ou demais", ""
        # Aplica em sequência relendo o arquivo; se um falhar,
        # desfaz os anteriores deste candidato.
        backups = {}
        for ed in edits:
            arq = str(ed.get("arquivo", "")).strip()
            if arq not in backups and os.path.exists(arq):
                backups[arq] = ler(arq)
            ok, erro, perto = aplicar_um_edit(ed)
            if not ok:
                for a, conteudo in backups.items():
                    gravar(a, conteudo)
                return False, erro, perto
        return True, "", ""
    # Diffs livres foram desativados: podem alterar arquivos fora da
    # área permitida. A edição automática aceita somente JSON validado.
    return False, "diff livre bloqueado por segurança; resposta JSON de edits obrigatória", ""

def rodar_testes134():
    # 134.0: o workflow que esta no repositorio e antigo e nao
    # roda testes; o montador (que ela sincroniza) roda aqui.
    # Se a edicao quebrar um contrato, reprova e a rodada de
    # correcao tenta outra, em vez de falhar a montagem inteira.
    if not os.path.isdir("tests"):
        return "testes nao executados: pasta tests ausente (137, sem aprovacao vazia)"
    # Sem o contrato de assets embutidos: app/src/main/assets/
    # codigo so existe depois do build.sh, nao no repositorio;
    # inclui-lo reprovaria toda montagem.
    arquivos_teste = sorted(
        f"tests.{nome[:-3]}" for nome in os.listdir("tests")
        if nome.startswith("test_") and nome.endswith(".py")
        and "android_auth" not in nome)
    if not arquivos_teste:
        return "testes nao executados: nenhum teste reconhecido (137, sem aprovacao vazia)"
    try:
        r = subprocess.run(
            [sys.executable, "-m", "unittest"] + arquivos_teste,
            capture_output=True, text=True, timeout=180)
    except Exception as e:
        return f"testes nao rodaram: {e}"
    if r.returncode == 0:
        return compilar_java137()
    saida = (r.stderr or r.stdout or "").strip().splitlines()
    return "testes reprovaram: " + " | ".join(saida[-4:])

def compilar_java137():
    """137: compila o Java Android de verdade (aapt2 + javac).
    Sem SDK/JDK nao aprova: falha fechada, nada e publicado."""
    import glob, shutil, tempfile
    sdk = (os.environ.get("ANDROID_SDK_ROOT") or os.environ.get("ANDROID_HOME")
           or os.path.expanduser("~/workspace/.android-toolchain/sdk"))
    jdk = os.environ.get("JAVA_HOME") or os.path.expanduser(
        "~/workspace/.android-toolchain/jdk")
    javac = os.path.join(jdk, "bin", "javac")
    if not os.path.exists(javac):
        javac = shutil.which("javac") or ""
    bt = os.path.join(sdk, "build-tools", "34.0.0")
    jar = os.path.join(sdk, "platforms", "android-34", "android.jar")
    aapt2 = os.path.join(bt, "aapt2")
    if not (javac and os.path.exists(jar) and os.path.exists(aapt2)):
        return "compilacao Java nao executada: JDK/Android SDK ausente (137)"
    try:
        with tempfile.TemporaryDirectory() as tmp:
            subprocess.run([aapt2, "compile", "--dir", "app/src/main/res",
                            "-o", tmp + "/res.zip"], check=True,
                           capture_output=True, text=True, timeout=180)
            link = [aapt2, "link", "-o", tmp + "/u.apk", "-I", jar,
                    "--manifest", "app/src/main/AndroidManifest.xml",
                    "--java", tmp + "/gen", "--min-sdk-version", "26",
                    "--target-sdk-version", "34"]
            if os.path.isdir("app/src/main/assets"):
                link += ["-A", "app/src/main/assets"]
            link.append(tmp + "/res.zip")
            subprocess.run(link, check=True, capture_output=True,
                           text=True, timeout=180)
            fontes = glob.glob("app/src/main/java/**/*.java", recursive=True)
            fontes += glob.glob(tmp + "/gen/**/*.java", recursive=True)
            if not fontes:
                return "compilacao Java nao executada: sem fontes (137)"
            os.makedirs(tmp + "/classes")
            r = subprocess.run([javac, "-g:none", "-encoding", "UTF-8",
                                "-source", "17", "-target", "17", "-cp", jar,
                                "-d", tmp + "/classes"] + fontes,
                               capture_output=True, text=True, timeout=300)
            if r.returncode != 0:
                saida = (r.stderr or r.stdout or "").strip().splitlines()
                return "compilacao Java reprovou: " + " | ".join(saida[-4:])
    except Exception as e:
        return f"compilacao Java nao executada: {e} (137)"
    return ""


# 137: transacao — estado anterior completo para reverter tudo.
_ARQ_TRANSACAO137 = [MAIN,
    "app/src/main/java/com/eduardo/olaandroid/Config.java",
    "build.sh", "ola-android-version.json"]
_snapshot137 = {a: (ler(a) if os.path.exists(a) else None)
                for a in _ARQ_TRANSACAO137}
def _reverter137():
    for a, conteudo in _snapshot137.items():
        if conteudo is None:
            if os.path.exists(a):
                os.remove(a)
        else:
            gravar(a, conteudo)
backup_receita = ler(MAIN) if os.path.exists(MAIN) else None
ok = tentar_receitas()
if ok:
    erro_teste = rodar_testes134()
    if erro_teste:
        if backup_receita is not None:
            gravar(MAIN, backup_receita)
        print(f"Receita reprovada nos testes: {erro_teste}")
        ok = False
erro, perto, texto = "nenhum servidor devolveu diff", "", None
rodada = 0
while not ok and rodada < 3:
    if os.environ.get("VIVI_MONTADOR_SEM_REDE") == "1":
        erro = "sem rede (teste) e nenhuma receita determinística aplicou"
        break
    if rodada == 0:
        prompt = PROMPT_BASE
    else:
        # Correção focada: erro + trecho real próximo + tentativa,
        # sem repetir o contexto inteiro que confundiu o modelo.
        prompt = (
            "Você mantém o aplicativo Android Vivi (Java puro). "
            f"PEDIDO DO EDUARDO:\n{pedido_mudanca}\n\n"
            f"A tentativa anterior NÃO aplicou. Erro: {erro}\n"
            f"{perto}\n\nTentativa anterior:\n{(texto or '')[:4000]}\n\n"
            "Devolva SOMENTE o JSON corrigido no formato "
            "{\"edits\":[{\"arquivo\":\"...\",\"linha_inicio\":N,"
            "\"linha_fim\":M,\"primeira_linha\":\"código exato da "
            "linha N sem o número\",\"substituir\":\"trecho novo\"}]} "
            "usando os números de linha do trecho real acima. "
            "Faixa de 1 a 12 linhas. Não mexa em versão nem em "
            "confirmações de segurança. Só o JSON.")
        if not perto:
            prompt = PROMPT_BASE + "\n\n" + prompt
    for candidato in candidatos(prompt):
        texto = candidato
        backup_main = ler(MAIN) if os.path.exists(MAIN) else None
        ok, erro, perto = tentar_aplicar(candidato)
        if ok:
            erro_teste = rodar_testes134()
            if erro_teste:
                if backup_main is not None:
                    gravar(MAIN, backup_main)
                ok, erro = False, erro_teste
                print(f"Edicao reprovada nos testes ({erro}); "
                      "revertida, proxima rota.")
            else:
                break
        print(f"Edição não aplicou ({erro}); próxima rota.")
    rodada += 1
    if not ok:
        print(f"Rodada {rodada} sem aplicar; "
              f"{'corrigindo focado' if rodada < 3 else 'desistindo'}.")
if not ok:
    # 134.0: motivo exato gravado, sem culpar segredo generico.
    try:
        with open("motivo_montagem.txt", "w",
                  encoding="utf-8") as f:
            f.write(f"Montagem falhou: {erro}\n")
    except Exception:
        pass
    _reverter137()
    print(f"::error::Montagem falhou: {erro}")
    print(f"A edição não aplicou em nenhuma rota: {erro}")
    sys.exit(4)

# Sobe a versão em todos os lugares (Config.java é a fonte).
cfg = "app/src/main/java/com/eduardo/olaandroid/Config.java"
s = ler(cfg)
novo = int(re.search(r"VERSION_CODE = (\d+)", s).group(1)) + 1
s = re.sub(r"VERSION_CODE = \d+", f"VERSION_CODE = {novo}", s)
s = re.sub(r'VERSION_NAME = "[^"]+"', f'VERSION_NAME = "{novo}.0"', s)
gravar(cfg, s)
if os.path.exists("build.sh"):
    b = ler("build.sh")
    b = re.sub(r"VERSION_CODE:-\d+", f"VERSION_CODE:-{novo}", b)
    b = re.sub(r"VERSION_NAME:-[0-9.]+", f"VERSION_NAME:-{novo}.0", b)
    gravar("build.sh", b)
gravar("ola-android-version.json",
       json.dumps({"versionCode": novo, "versionName": f"{novo}.0"}) + "\n")
# 137: so mantem a versao nova se compilar DEPOIS do aumento.
_erro_final137 = compilar_java137()
if _erro_final137:
    _reverter137()
    try:
        with open("motivo_montagem.txt", "w", encoding="utf-8") as f:
            f.write(f"Montagem falhou: {_erro_final137}\n")
    except Exception:
        pass
    print(f"::error::Montagem falhou: {_erro_final137}")
    sys.exit(4)
saida = os.environ.get("GITHUB_OUTPUT")
if saida:
    with open(saida, "a") as f:
        f.write(f"versao={novo}\n")
print(f"Mudança aplicada. Nova versão: {novo}.0")
