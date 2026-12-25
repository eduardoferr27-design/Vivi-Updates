#!/usr/bin/env python3
"""80.0: montador da autoatualização da Vivi.

Causa conferida em 2026-12-25 (pedidos #14/#15): o repositório
continuava com código 20.0 e montador antigo, que só chamava modelos
Gemini inexistentes (gemini-3.8-flash etc.) com o código inteiro e
falhava em segundos. Este montador:
- contexto enxuto (só trechos relevantes, teto ~100 mil caracteres);
- servidores gratuitos sem chave primeiro (servidor dela, Kilo,
  OVHcloud, Pollinations, LLM7); Gemini só se o segredo existir,
  com modelos válidos;
- se o diff não aplicar, pede uma correção do diff ao mesmo tipo de
  servidor (segunda chance) antes de desistir;
- 80.0: causa conferida dos pedidos #16/#17 (tirar os botões do
  chat): a edição do primeiro servidor grátis não casou o trecho
  exato, nem corrigida — não foi segredo (nem chegou na assinatura).
  Agora tenta TODAS as rotas grátis até uma edição aplicar (não só
  a primeira que responde), casa trecho com folga de espaços/
  indentação quando for único, e o motivo real sai no registro
  (::error::), sem culpar segredo genérico;
- sobe a versão em Config.java, build.sh e ola-android-version.json.
Nenhum segredo é impresso.
"""
import http.client, json, os, re, subprocess, sys, unicodedata, urllib.request

pedido = os.environ.get("PEDIDO", "").strip()
chave = os.environ.get("GEMINI_API_KEY", "").strip()
if not pedido:
    print("Sem pedido."); sys.exit(1)

# Tira o cabeçalho padrão da issue para o modelo focar na mudança.
m = re.search(r"Pedido do Eduardo:\s*(.+)", pedido, re.S)
if m:
    pedido_limpo = m.group(1).split("Especificação preparada")[0].strip()
else:
    pedido_limpo = pedido

def _norm(x):
    return "".join(c for c in unicodedata.normalize("NFKD", x.lower())
                   if not unicodedata.combining(c))

_palavras = [w for w in re.findall(r"[a-z]{4,}", _norm(pedido_limpo))
             if w not in ("quero", "voce", "para", "essa", "esse", "isso",
                          "atualizacao", "aplicativo", "senhor", "fazer",
                          "antes", "depois", "quando", "comando", "comandos")]

arquivos = []
for raiz, _, nomes in os.walk("app/src/main/java"):
    for n in nomes:
        if n.endswith(".java"):
            arquivos.append(os.path.join(raiz, n))

def trechos(texto_arq, teto):
    # 78.0: janelas pontuadas pelas palavras do pedido (mais
    # palavras diferentes = mais relevante) em vez de cortar no
    # meio: antes o trecho certo, no fim do arquivo grande, ficava
    # fora do teto e o diff nascia errado.
    linhas = texto_arq.splitlines()
    janelas = []
    for i, linha in enumerate(linhas):
        nl = _norm(linha)
        pontos = sum(1 for w in _palavras if w in nl)
        if pontos:
            janelas.append((pontos, i))
    janelas.sort(key=lambda x: (-x[0], x[1]))
    marcados = set(range(min(60, len(linhas))))
    usados = sum(len(linhas[i]) + 1 for i in marcados)
    for pontos, i in janelas:
        janela = range(max(0, i - 14), min(len(linhas), i + 15))
        custo = sum(len(linhas[j]) + 1 for j in janela
                    if j not in marcados)
        if usados + custo > teto and marcados:
            continue
        marcados.update(janela)
        usados += custo
        if usados >= teto:
            break
    partes, inicio, anterior = [], None, None
    for i in sorted(marcados) + [None]:
        if inicio is None:
            inicio = anterior = i; continue
        if i is None or i > anterior + 1:
            partes.append("\n".join(linhas[inicio:anterior + 1]))
            inicio = i
        anterior = i if i is not None else anterior
    return "\n...\n".join(partes)[:teto]

contexto = "Arquivos Java: " + ", ".join(sorted(arquivos)) + "\n"
for a in sorted(arquivos):
    texto_arq = open(a, encoding="utf-8").read()
    if a.endswith("Config.java"):
        contexto += f"\n===== {a} =====\n" + texto_arq[:8000]
    elif len(texto_arq) <= 25000:
        # Arquivo pequeno só entra inteiro se tiver palavra do pedido.
        if any(w in _norm(texto_arq) for w in _palavras):
            contexto += f"\n===== {a} =====\n" + texto_arq
    else:
        contexto += (f"\n===== {a} (trechos relevantes; o diff deve usar "
                     f"contexto EXATO destes trechos) =====\n"
                     + trechos(texto_arq, 34000))
contexto = contexto[:48000]

PROMPT_BASE = (
    "Você mantém o aplicativo Android Vivi (Java puro, sem Gradle, pacote "
    "com.eduardo.olaandroid). Aplique SOMENTE a mudança pedida, do jeito mais "
    "simples e pequeno possível, sem quebrar o resto. Textos em português "
    "simples chamando o dono de senhor. Não remova confirmações de segurança "
    "para apagar, ligar, mandar mensagem, comprar ou trocar foto/perfil. "
    "Não mexa em versão (o sistema sobe a versão sozinho).\n\n"
    f"PEDIDO DO EDUARDO:\n{pedido_limpo}\n\nCÓDIGO ATUAL:{contexto}\n\n"
    "Responda SOMENTE com JSON neste formato: "
    "{\"edits\":[{\"arquivo\":\"app/src/main/java/com/eduardo/olaandroid/MainActivity.java\","
    "\"procurar\":\"trecho EXATO copiado do código acima\","
    "\"substituir\":\"trecho novo\"}]}. "
    "Regras: no máximo 3 edits; 'procurar' deve ser copiado caractere por "
    "caractere do código acima (1 a 6 linhas, trecho único) e NÃO invente "
    "código que não está acima; 'substituir' é o mesmo trecho já com a "
    "mudança. Sem explicação, sem cercas de código, só o JSON."
)

ROTAS = (
    ("https://vivi.eduardoferr27.workers.dev/v1/chat/completions", "vivi"),
    ("https://vivi.eduardoferr27.workers.dev/v1/chat/completions", "vivi"),
    ("https://ai-gateway.kilo.ai/api/v1/chat/completions", "kilo-auto/free"),
    ("https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "gpt-oss-120b"),
    ("https://oai.endpoints.kepler.ai.cloud.ovh.net/v1/chat/completions", "Meta-Llama-3_3-70B-Instruct"),
    ("https://text.pollinations.ai/openai", "openai"),
    ("https://api.llm7.io/v1/chat/completions", "default"),
)

def candidatos(prompt):
    """80.0: entrega o texto de CADA rota que responder, na ordem.

    Antes devolvia só a primeira resposta; se a edição dela não
    casasse o trecho exato, a correção ia para a mesma rota e
    falhava igual (#16/#17). Agora quem chama tenta aplicar cada
    candidato até um funcionar.
    """
    ultimo = None
    for url, modelo in ROTAS:
        prompt_rota = prompt
        if "pollinations" in url and len(prompt) > 14000:
            prompt_rota = prompt[:7000] + "\n...\n" + prompt[-6000:]
        corpo = json.dumps({
            "model": modelo, "temperature": 0.2, "max_tokens": 8000,
            "messages": [{"role": "user",
                          "content": prompt_rota}]}).encode()
        req = urllib.request.Request(
            url, data=corpo,
            headers={"Content-Type": "application/json",
                     "X-Cliente": "vivi-montador",
                     # Sem User-Agent de navegador o Cloudflare do
                     # servidor dela devolve 403 (erro 1010).
                     "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) "
                     "AppleWebKit/537.36 Chrome/120 Safari/537.36"})
        try:
            with urllib.request.urlopen(req, timeout=120) as r:
                try:
                    bruto = r.read()
                except http.client.IncompleteRead as e:
                    bruto = e.partial  # aproveita o que chegou
                dados = json.loads(bruto.decode("utf-8", "replace"))
            texto = (dados["choices"][0]["message"].get("content") or "")
            if texto and ("procurar" in texto or "+++" in texto):
                print(f"Diff recebido de {modelo}.")
                yield texto
            ultimo = f"{modelo}: resposta sem diff"
            print(ultimo)
        except Exception as e:
            detalhe = ""
            try:
                detalhe = e.read().decode()[:300]
            except Exception:
                pass
            ultimo = f"{modelo}: {e} {detalhe}"
            print(ultimo)
    if chave:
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
                with urllib.request.urlopen(req, timeout=120) as r:
                    dados = json.load(r)
                texto = dados["candidates"][0]["content"]["parts"][0]["text"]
                if texto and ("procurar" in texto or "+++" in texto):
                    print(f"Diff recebido de {modelo}.")
                    yield texto
                ultimo = f"{modelo}: resposta sem diff"
                print(ultimo)
            except Exception as e:
                ultimo = f"{modelo}: {e}"
                print(ultimo)
    print(f"Rotas esgotadas neste pedido: {ultimo}")

def tentar_aplicar_edits(texto):
    """Aplica edits procurar/substituir conferindo o trecho exato."""
    limpo = re.sub(r"^```(?:json)?\s*|\s*```$", "", texto.strip())
    i, j = limpo.find("{"), limpo.rfind("}")
    if i < 0 or j <= i:
        return False, "resposta sem JSON de edits"
    try:
        dados = json.loads(limpo[i:j + 1])
    except Exception as e:
        return False, f"JSON inválido: {e}"
    edits = dados.get("edits") or []
    if not edits or len(edits) > 3:
        return False, "edits vazio ou demais"
    # Confere tudo antes de mexer em qualquer arquivo.
    planos = []
    for ed in edits:
        arq = str(ed.get("arquivo", "")).strip()
        procurar = str(ed.get("procurar", ""))
        substituir = str(ed.get("substituir", ""))
        if not arq.startswith("app/src/main/java/") or ".." in arq:
            return False, f"arquivo fora do permitido: {arq}"
        if not procurar or procurar == substituir:
            return False, "edit sem mudança"
        if not os.path.exists(arq):
            return False, f"arquivo não existe: {arq}"
        conteudo = open(arq, encoding="utf-8").read()
        if conteudo.count(procurar) == 1:
            planos.append((arq, conteudo.replace(procurar, substituir, 1)))
            continue
        # 80.0: folga de espaços/indentação — casa a sequência de
        # linhas ignorando espaço no começo/fim de cada linha, se
        # for única. Foi isso que derrubou #16/#17.
        alvo = [l.strip() for l in procurar.strip("\n").splitlines()]
        linhas = conteudo.splitlines(keepends=True)
        achados = []
        if alvo and all(alvo):
            for i in range(len(linhas) - len(alvo) + 1):
                if [l.strip() for l in linhas[i:i + len(alvo)]] == alvo:
                    achados.append(i)
        if len(achados) != 1:
            return False, (f"trecho 'procurar' aparece "
                           f"{conteudo.count(procurar)} vez(es) exato e "
                           f"{len(achados)} com folga de espaços em {arq}; "
                           "precisa ser único")
        i = achados[0]
        indent = linhas[i][:len(linhas[i]) - len(linhas[i].lstrip())]
        novas = []
        for l in substituir.strip("\n").splitlines():
            novas.append((indent + l.strip() if l.strip() else "") + "\n")
        planos.append((arq, "".join(linhas[:i] + novas
                                    + linhas[i + len(alvo):])))
    for arq, novo_conteudo in planos:
        open(arq, "w", encoding="utf-8").write(novo_conteudo)
    return True, ""

def tentar_aplicar(texto):
    if "procurar" in texto:
        return tentar_aplicar_edits(texto)
    texto = texto.strip()
    texto = re.sub(r"^```(?:diff)?\s*|\s*```$", "", texto)
    # Corta qualquer conversa antes do primeiro diff.
    i = texto.find("diff --git")
    if i < 0:
        i = texto.find("--- a/")
    if i > 0:
        texto = texto[i:]
    open("/tmp/mudanca.diff", "w", encoding="utf-8").write(texto + "\n")
    for cmd in (["git", "apply", "--3way", "--whitespace=nowarn",
                 "/tmp/mudanca.diff"],
                ["git", "apply", "--unidiff-zero", "--whitespace=nowarn",
                 "/tmp/mudanca.diff"],
                ["patch", "-p1", "--forward", "--fuzz=3",
                 "-i", "/tmp/mudanca.diff"]):
        r = subprocess.run(cmd, capture_output=True, text=True)
        if r.returncode == 0:
            return True, ""
        erro = (r.stderr or r.stdout or "")[:800]
    return False, erro

ok, erro, texto = False, "nenhum servidor devolveu diff", None
for candidato in candidatos(PROMPT_BASE):
    texto = candidato
    ok, erro = tentar_aplicar(candidato)
    if ok:
        break
    print(f"Edição não aplicou ({erro}); tentando próxima rota.")
if not ok and texto:
    print("Pedindo correção uma vez, em todas as rotas.")
    correcao = (
        PROMPT_BASE
        + "\n\nA tentativa anterior NÃO aplicou. Erro:\n" + erro
        + "\n\nTentativa anterior:\n" + texto[:12000]
        + "\n\nDevolva o JSON corrigido: 'procurar' copiado "
          "caractere por caractere de um trecho único do código "
          "acima. Somente o JSON.")
    for candidato in candidatos(correcao):
        ok, erro = tentar_aplicar(candidato)
        if ok:
            break
        print(f"Correção não aplicou ({erro}); próxima rota.")
if not ok:
    # Motivo real no registro, sem culpar segredo genérico: a
    # assinatura nem foi alcançada quando a edição não aplica.
    print(f"::error::Montagem falhou: {erro}")
    print(f"A edição não aplicou em nenhuma rota: {erro}")
    sys.exit(4)

# Sobe a versão em todos os lugares (Config.java é a fonte).
cfg = "app/src/main/java/com/eduardo/olaandroid/Config.java"
s = open(cfg, encoding="utf-8").read()
novo = int(re.search(r"VERSION_CODE = (\d+)", s).group(1)) + 1
s = re.sub(r"VERSION_CODE = \d+", f"VERSION_CODE = {novo}", s)
s = re.sub(r'VERSION_NAME = "[^"]+"', f'VERSION_NAME = "{novo}.0"', s)
open(cfg, "w", encoding="utf-8").write(s)
if os.path.exists("build.sh"):
    b = open("build.sh", encoding="utf-8").read()
    b = re.sub(r"VERSION_CODE:-\d+", f"VERSION_CODE:-{novo}", b)
    b = re.sub(r"VERSION_NAME:-[0-9.]+", f"VERSION_NAME:-{novo}.0", b)
    open("build.sh", "w", encoding="utf-8").write(b)
open("ola-android-version.json", "w", encoding="utf-8").write(
    json.dumps({"versionCode": novo, "versionName": f"{novo}.0"}) + "\n")
saida = os.environ.get("GITHUB_OUTPUT")
if saida:
    with open(saida, "a") as f:
        f.write(f"versao={novo}\n")
print(f"Mudança aplicada. Nova versão: {novo}.0")
