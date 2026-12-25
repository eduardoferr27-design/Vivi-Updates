#!/usr/bin/env python3
"""Pede a mudança ao Gemini (chave do Eduardo, segredo do repositório),
aplica o diff unificado, sobe a versão. Sem chave, falha com aviso claro."""
import json, os, re, subprocess, sys, urllib.request

pedido = os.environ.get("PEDIDO", "").strip()
chave = os.environ.get("GEMINI_API_KEY", "").strip()
if not pedido:
    print("Sem pedido."); sys.exit(1)
if not chave:
    print("Falta o segredo GEMINI_API_KEY no repositório."); sys.exit(2)

arquivos = []
for raiz, _, nomes in os.walk("app/src/main/java"):
    for n in nomes:
        if n.endswith(".java"):
            arquivos.append(os.path.join(raiz, n))
contexto = ""
for a in sorted(arquivos):
    contexto += f"\n===== {a} =====\n" + open(a, encoding="utf-8").read()

prompt = (
    "Você mantém o aplicativo Android Vivi (Java puro, sem Gradle, pacote "
    "com.eduardo.olaandroid). Aplique SOMENTE a mudança pedida, do jeito mais "
    "simples, sem quebrar o resto, textos em português simples chamando o dono "
    "de senhor. Antes de aplicar mudança de foto/aparência/código/apagar/"
    "ligar/mensagem, o app confirma com ele e só faz depois do sim.\n\n"
    f"PEDIDO:\n{pedido}\n\nCÓDIGO ATUAL:{contexto}\n\n"
    "Responda SOMENTE com um diff unificado (git apply) válido, caminhos "
    "começando com a/ e b/, sem explicação e sem cercas de código."
)
corpo = json.dumps({"contents": [{"parts": [{"text": prompt}]}],
                    "generationConfig": {"temperature": 0.2, "maxOutputTokens": 65536}}).encode()
ultimo = None
for modelo in ("gemini-3.8-flash", "gemini-3.5-flash-lite", "gemini-flash-latest"):
    req = urllib.request.Request(
        f"https://generativelanguage.googleapis.com/v1beta/models/{modelo}:generateContent",
        data=corpo, headers={"Content-Type": "application/json", "x-goog-api-key": chave})
    try:
        with urllib.request.urlopen(req, timeout=300) as r:
            dados = json.load(r)
        texto = dados["candidates"][0]["content"]["parts"][0]["text"]
        break
    except Exception as e:
        detalhe = ""
        try:
            detalhe = e.read().decode()[:500]
        except Exception:
            pass
        ultimo = f"{modelo}: {e} {detalhe}"
        print(ultimo)
else:
    print(f"Gemini não respondeu: {ultimo}"); sys.exit(3)

texto = texto.strip()
texto = re.sub(r"^```(?:diff)?\s*|\s*```$", "", texto)
open("/tmp/mudanca.diff", "w", encoding="utf-8").write(texto + "\n")
r = subprocess.run(["git", "apply", "--3way", "--whitespace=nowarn", "/tmp/mudanca.diff"])
if r.returncode != 0:
    r = subprocess.run(["patch", "-p1", "--forward", "-i", "/tmp/mudanca.diff"])
if r.returncode != 0:
    print("O diff não aplicou."); sys.exit(4)

# Sobe a versão (Config.java é a fonte)
cfg = "app/src/main/java/com/eduardo/olaandroid/Config.java"
s = open(cfg, encoding="utf-8").read()
m = re.search(r"VERSION_CODE = (\d+)", s)
novo = int(m.group(1)) + 1
s = re.sub(r"VERSION_CODE = \d+", f"VERSION_CODE = {novo}", s)
s = re.sub(r'VERSION_NAME = "[^"]+"', f'VERSION_NAME = "{novo}.0"', s)
open(cfg, "w", encoding="utf-8").write(s)
with open(os.environ["GITHUB_OUTPUT"], "a") as f:
    f.write(f"versao={novo}\n")
print(f"Mudança aplicada. Nova versão: {novo}.0")
