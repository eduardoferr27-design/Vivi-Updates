#!/usr/bin/env python3
"""144: Criador de Atualizacoes Rapidas da Vivi.

Analisa o que mudou (hash de conteudo), agrupa por componente,
mantem cache incremental para o build.sh reaproveitar etapas,
registra historico de versoes e so confirma versao validada.
Falha em qualquer etapa: nada e registrado e o APK anterior fica.
"""
import hashlib, json, os, shutil, subprocess, sys, tempfile, time, zipfile

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(RAIZ, "build-cache")
MANIFESTO = os.path.join(CACHE, "manifesto.json")
HISTORICO = os.path.join(RAIZ, "historico-versoes.json")

COMPONENTES = [
    ("java", ("app/src/main/java/",)),
    ("recursos", ("app/src/main/res/", "assets-b64/")),
    ("manifest", ("app/src/main/AndroidManifest.xml",)),
    ("assets", ("app/src/main/assets/",)),
    ("scripts", ("scripts/", "build.sh")),
    ("servidor", ("servidor-vivi/", "worker.mjs")),
    ("testes", ("tests/",)),
    ("versao", ("ola-android-version.json",)),
    ("docs", ("LEIA-ME.md", "README.md")),
]
IGNORAR = ("build/", "build-cache/", "app/src/main/assets/codigo/",
           ".git/", "__pycache__/")
EXTS = (".java", ".kt", ".xml", ".py", ".sh", ".json", ".md", ".mjs",
        ".js", ".txt", ".b64", ".properties", ".gradle", ".kts")


def _hash(caminho):
    h = hashlib.sha256()
    with open(caminho, "rb") as f:
        for bloco in iter(lambda: f.read(1024 * 1024), b""):
            h.update(bloco)
    return h.hexdigest()


def arquivos():
    achados = {}
    for base, dirs, nomes in os.walk(RAIZ):
        rel_base = os.path.relpath(base, RAIZ).replace(os.sep, "/")
        dirs[:] = [d for d in dirs
                   if not any((rel_base + "/" + d + "/").startswith(i)
                              or (d + "/") == i for i in IGNORAR)
                   and not d.startswith("verify")]
        for nome in nomes:
            rel = (nome if rel_base == "." else rel_base + "/" + nome)
            if any(rel.startswith(i) for i in IGNORAR):
                continue
            if nome.endswith(EXTS) or nome == "build.sh":
                achados[rel] = _hash(os.path.join(RAIZ, rel))
    return achados


def componente(rel):
    for nome, prefixos in COMPONENTES:
        if any(rel == p or rel.startswith(p) for p in prefixos):
            return nome
    return "outros"


def analisar():
    atual = arquivos()
    anterior = ler_json(MANIFESTO, {}).get("arquivos", {})
    alterados = sorted(r for r, h in atual.items()
                       if anterior.get(r) != h)
    removidos = sorted(r for r in anterior if r not in atual)
    comps = {}
    for rel in alterados + removidos:
        comps.setdefault(componente(rel), []).append(rel)
    # Plano: so reconstroi componente alterado; APK final sempre
    # remontado/assinado/validado (Android exige APK completo).
    plano = {
        "recursos": "recursos" in comps or "manifest" in comps,
        "link": bool(comps.keys() & {"recursos", "manifest", "assets",
                                     "versao", "docs", "scripts"}),
        "java": "java" in comps or "recursos" in comps
                or "manifest" in comps,
        "dex": "java" in comps or "recursos" in comps
               or "manifest" in comps,
        "apk_final": True,
    }
    return {"alterados": alterados, "removidos": removidos,
            "componentes": comps, "plano": plano, "arquivos": atual}


def gravar_manifesto(atual):
    gravar_json_atomico(MANIFESTO,
                        {"arquivos": atual, "quando": int(time.time())})


def sincronizar_assets():
    """Espelha o codigo em assets/codigo copiando so o que mudou."""
    destino = os.path.join(RAIZ, "app/src/main/assets/codigo")
    fontes = ["build.sh", "ola-android-version.json", "LEIA-ME.md",
              "historico-versoes.json", "README.md",
              "scripts/aplicar_mudanca.py", "scripts/sanitizar_prompt.py",
              "scripts/criador_rapido.py",
              "app/src/main/AndroidManifest.xml"]
    import glob
    fontes += sorted(os.path.relpath(p, RAIZ) for p in
                     glob.glob(os.path.join(RAIZ, "R*-RELATORIO.md")) +
                     glob.glob(os.path.join(RAIZ,
                                            "RELATORIO-VIVI-V01-R*.md")))
    for d in ["servidor-vivi", "app/src/main/java",
              "app/src/main/res/drawable",
              "app/src/main/res/mipmap-anydpi-v26",
              "app/src/main/res/values", "app/src/main/res/xml",
              "assets-b64"]:
        for base, dirs, nomes in os.walk(os.path.join(RAIZ, d)):
            dirs[:] = [x for x in dirs if x != "__pycache__"]
            for nome in nomes:
                fontes.append(os.path.relpath(
                    os.path.join(base, nome), RAIZ))
    desejados = set()
    copiados = 0
    for rel in fontes:
        origem = os.path.join(RAIZ, rel)
        if not os.path.isfile(origem):
            continue
        desejados.add(rel)
        alvo = os.path.join(destino, rel)
        if (not os.path.exists(alvo)
                or _hash(origem) != _hash(alvo)):
            os.makedirs(os.path.dirname(alvo), exist_ok=True)
            shutil.copy2(origem, alvo)
            copiados += 1
    removidos = 0
    for base, dirs, nomes in os.walk(destino):
        for nome in nomes:
            rel = os.path.relpath(os.path.join(base, nome), destino)
            if rel != "indice.txt" and rel not in desejados:
                os.remove(os.path.join(base, nome))
                removidos += 1
    os.makedirs(destino, exist_ok=True)
    with open(os.path.join(destino, "indice.txt"), "w") as f:
        f.write("\n".join(sorted(desejados)) + "\n")
    print(f"assets: {copiados} copiados, {removidos} removidos, "
          f"{len(desejados)} no indice")
    return copiados


def hash_arvore(*caminhos):
    h = hashlib.sha256()
    for caminho in caminhos:
        completo = os.path.join(RAIZ, caminho)
        if os.path.isfile(completo):
            h.update(caminho.encode()); h.update(_hash(completo).encode())
        elif os.path.isdir(completo):
            for base, dirs, nomes in os.walk(completo):
                dirs[:] = [d for d in dirs if d != "__pycache__"]
                for nome in sorted(nomes):
                    rel = os.path.relpath(os.path.join(base, nome), RAIZ)
                    h.update(rel.encode())
                    h.update(_hash(os.path.join(base, nome)).encode())
    return h.hexdigest()


def ler_json(caminho, padrao):
    try:
        with open(caminho, encoding="utf-8") as f:
            return json.load(f)
    except Exception:
        return padrao


def gravar_json_atomico(caminho, dados, indent=1):
    """144: escrita atomica (tmp + fsync + replace): queda no meio
    nunca deixa historico/manifesto truncado."""
    pasta = os.path.dirname(caminho) or "."
    os.makedirs(pasta, exist_ok=True)
    fd, tmp = tempfile.mkstemp(dir=pasta, prefix=os.path.basename(caminho),
                               suffix=".tmp")
    try:
        with os.fdopen(fd, "w", encoding="utf-8") as f:
            json.dump(dados, f, ensure_ascii=False, indent=indent)
            f.flush(); os.fsync(f.fileno())
        os.replace(tmp, caminho)
    except Exception:
        if os.path.exists(tmp):
            os.remove(tmp)
        raise


def validar_apk(apk):
    """144: integridade do APK (ZIP, manifest, DEX, assinatura).
    Pacote/versao/identidade continuam conferidos no build.sh e no
    apkValido() do aplicativo; aqui e a prova estrutural."""
    caminho = apk if os.path.isabs(apk) else os.path.join(RAIZ, apk)
    if not os.path.isfile(caminho) or os.path.getsize(caminho) < 1024:
        raise SystemExit("APK ausente ou invalido; recusando registrar.")
    with zipfile.ZipFile(caminho) as z:
        if z.testzip():
            raise SystemExit("APK corrompido; recusando registrar.")
        nomes = set(z.namelist())
    if "AndroidManifest.xml" not in nomes:
        raise SystemExit("Manifest ausente no APK; recusando.")
    if not any(n.startswith("classes") and n.endswith(".dex")
               for n in nomes):
        raise SystemExit("DEX ausente no APK; recusando.")
    assinante = shutil.which("apksigner") or os.path.join(
        os.path.expanduser("~/workspace/.android-toolchain/sdk"),
        "build-tools/34.0.0/apksigner")
    if os.path.exists(assinante):
        env = dict(os.environ)
        jdk = os.path.expanduser("~/workspace/.android-toolchain/jdk/bin")
        if os.path.isdir(jdk):
            env["PATH"] = jdk + os.pathsep + env.get("PATH", "")
        r = subprocess.run([assinante, "verify", "--verbose", caminho],
                           capture_output=True, text=True, env=env)
        if r.returncode:
            raise SystemExit("Assinatura do APK invalida; recusando.")
        assinatura = "assinatura verificada"
    else:
        assinatura = "estrutura verificada; assinatura nao verificada"
    return {"sha256": _hash(caminho),
            "tamanho": os.path.getsize(caminho),
            "assinatura": assinatura}


def build(versao_codigo, versao_nome):
    """144: compila pelo build.sh real (incremental, mesma chave,
    valida pacote/versao/DEX/assinatura e registra no historico);
    se qualquer etapa falhar, restaura o APK anterior."""
    alvo = os.path.join(RAIZ, "OlaAndroid.apk")
    backup = None
    if os.path.exists(alvo):
        fd, backup = tempfile.mkstemp(suffix=".apk", dir=RAIZ)
        os.close(fd); shutil.copy2(alvo, backup)
    try:
        analise = analisar()
        print(f"build: {len(analise['alterados'])} arquivos alterados, "
              f"componentes {sorted(analise['componentes'])}")
        env = dict(os.environ, VERSION_CODE=str(versao_codigo),
                   VERSION_NAME=str(versao_nome))
        r = subprocess.run(["bash", os.path.join(RAIZ, "build.sh")],
                           cwd=RAIZ, env=env)
        if r.returncode != 0:
            raise SystemExit("Falha na compilacao; nada publicado.")
        validacao = validar_apk(alvo)
        print(f"build: APK validado ({validacao['assinatura']}, "
              f"{validacao['tamanho']} bytes)")
        return validacao
    except BaseException:
        if backup and os.path.exists(backup):
            shutil.copy2(backup, alvo)
            print("build: APK anterior restaurado.")
        raise
    finally:
        if backup and os.path.exists(backup):
            os.remove(backup)


def registrar(versao_codigo, versao_nome, apk):
    validacao = validar_apk(apk)  # 144: so registra APK provado
    analise = analisar()
    historico = ler_json(HISTORICO, [])
    if not isinstance(historico, list):
        raise SystemExit("Historico invalido; recusando registrar.")
    if historico and int(versao_codigo) < historico[-1]["versionCode"]:
        raise SystemExit("Versao menor que a anterior; recusando.")
    if historico and int(versao_codigo) == historico[-1]["versionCode"]:
        historico.pop()  # remontagem da mesma versao substitui o registro
    entrada = {
        "versionCode": int(versao_codigo), "versionName": versao_nome,
        "quando": int(time.time()),
        "apk_sha256": validacao["sha256"],
        "apk_tamanho": validacao["tamanho"],
        "validacao": validacao["assinatura"],
        "componentes_alterados": sorted(analise["componentes"]),
        "arquivos_alterados": analise["alterados"],
        "validado": True,
    }
    historico.append(entrada)
    gravar_json_atomico(HISTORICO, historico)
    gravar_manifesto(analise["arquivos"])
    print(f"historico: {versao_nome} registrada "
          f"({len(analise['alterados'])} arquivos alterados)")
    return entrada


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "analisar"
    if cmd == "analisar":
        a = analisar()
        print(json.dumps({k: a[k] for k in
                          ("alterados", "removidos", "componentes",
                           "plano")}, ensure_ascii=False, indent=1))
    elif cmd == "sincronizar-assets":
        sincronizar_assets()
    elif cmd == "hash":
        print(hash_arvore(*sys.argv[2:]))
    elif cmd == "registrar":
        registrar(sys.argv[2], sys.argv[3], sys.argv[4])
    elif cmd == "validar":
        print(json.dumps(validar_apk(sys.argv[2]),
                         ensure_ascii=False, indent=1))
    elif cmd == "build":
        build(sys.argv[2], sys.argv[3])
    else:
        raise SystemExit(f"comando desconhecido: {cmd}")
