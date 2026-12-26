#!/usr/bin/env bash
set -euo pipefail
# Compilação manual, sem Gradle. Requer JDK 17 e Android SDK (platform 34 + build-tools 34).
JAVA_HOME="${JAVA_HOME:-$HOME/workspace/.android-toolchain/jdk}"
ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-$HOME/workspace/.android-toolchain/sdk}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_SDK_ROOT/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_SDK_ROOT/platforms/android-34/android.jar"
cd "$(dirname "$0")"
if [ -d assets-b64 ]; then
  for f in $(find assets-b64 -name '*.b64'); do
    rel="${f#assets-b64/}"
    dest="app/src/main/res/${rel%.b64}"
    mkdir -p "$(dirname "$dest")"
    base64 -d "$f" > "$dest"
  done
fi
# 68.0/142: embute o codigo atual (sincronizacao incremental:
# so copia arquivo alterado) para ela sincronizar sozinha.
python3 scripts/criador_rapido.py sincronizar-assets
python3 scripts/criador_rapido.py analisar > build-cache-analise.json.tmp || true
mkdir -p build-cache
mv build-cache-analise.json.tmp build-cache/analise.json 2>/dev/null || true
# 142: cache incremental — etapa so roda se o conteudo dela mudou.
# APK final sempre remontado, assinado e validado por inteiro.
rm -rf build && mkdir -p build/compiled build/dex build-cache/classes build-cache/dex
CACHE=build-cache
HASH_RES=$(python3 scripts/criador_rapido.py hash app/src/main/res)
if [ -f "$CACHE/res.zip" ] && [ "$(cat "$CACHE/res.hash" 2>/dev/null)" = "$HASH_RES" ]; then
  echo "cache: recursos sem mudanca, reaproveitando"
else
  "$BT/aapt2" compile --dir app/src/main/res -o "$CACHE/res.zip.tmp"
  mv "$CACHE/res.zip.tmp" "$CACHE/res.zip"
  echo "$HASH_RES" > "$CACHE/res.hash"
fi
cp "$CACHE/res.zip" build/compiled/res.zip
HASH_LINK=$(python3 scripts/criador_rapido.py hash app/src/main/AndroidManifest.xml app/src/main/assets build/compiled/res.zip)
HASH_LINK="$HASH_LINK-${VERSION_CODE:-143}-${VERSION_NAME:-143.0}"
if [ -f "$CACHE/unsigned.apk" ] && [ -d "$CACHE/gen" ] && [ "$(cat "$CACHE/link.hash" 2>/dev/null)" = "$HASH_LINK" ]; then
  echo "cache: link sem mudanca, reaproveitando"
else
  rm -rf "$CACHE/gen"
  "$BT/aapt2" link -o "$CACHE/unsigned.apk.tmp" -I "$ANDROID_JAR" --manifest app/src/main/AndroidManifest.xml \
    -A app/src/main/assets --java "$CACHE/gen" --min-sdk-version 26 --target-sdk-version 34 --version-code ${VERSION_CODE:-143} --version-name ${VERSION_NAME:-143.0} \
    build/compiled/res.zip
  mv "$CACHE/unsigned.apk.tmp" "$CACHE/unsigned.apk"
  echo "$HASH_LINK" > "$CACHE/link.hash"
fi
cp "$CACHE/unsigned.apk" build/unsigned.apk
# javac incremental: compila so .java alterado (hash por arquivo);
# R.java alterado ou arquivo removido forca compilacao completa.
python3 - <<'PYEOF'
import hashlib, json, os
cache="build-cache"; manifesto=os.path.join(cache,"java.json")
anterior={}
if os.path.exists(manifesto):
    try: anterior=json.load(open(manifesto))
    except Exception: anterior={}
fontes=[]
for base in ("app/src/main/java", os.path.join(cache,"gen")):
    for raiz,_,nomes in os.walk(base):
        for n in nomes:
            if n.endswith(".java"): fontes.append(os.path.join(raiz,n))
atual={f: hashlib.sha256(open(f,"rb").read()).hexdigest() for f in fontes}
alterados=[f for f in fontes if anterior.get(f)!=atual[f]]
removidos=[f for f in anterior if f not in atual]
completa = bool(removidos) or any("/gen/" in f for f in alterados) \
    or not os.path.isdir(os.path.join(cache,"classes")) \
    or not any(n.endswith(".class") for _,_,ns in os.walk(os.path.join(cache,"classes")) for n in ns)
with open(os.path.join(cache,"java-alterados.txt"),"w") as f:
    f.write("\n".join(fontes if completa else alterados))
with open(os.path.join(cache,"java-completa"),"w") as f:
    f.write("1" if completa else "0")
json.dump(atual, open(manifesto+".tmp","w"))
os.replace(manifesto+".tmp", manifesto)
print(f"java: {'completa' if completa else 'incremental'} "
      f"({len(fontes) if completa else len(alterados)} de {len(fontes)} arquivos)")
PYEOF
if [ "$(cat "$CACHE/java-completa")" = "1" ]; then
  rm -rf "$CACHE/classes" && mkdir -p "$CACHE/classes"
fi
if [ -s "$CACHE/java-alterados.txt" ]; then
  # Remove .class antigo do arquivo alterado (inclui classes internas).
  while IFS= read -r f; do
    nome=$(basename "$f" .java)
    find "$CACHE/classes" -name "$nome.class" -o -name "$nome\$*.class" | xargs -r rm -f
  done < "$CACHE/java-alterados.txt"
  "$JAVA_HOME/bin/javac" -g:none -encoding UTF-8 -source 17 -target 17 \
    -cp "$ANDROID_JAR:$CACHE/classes" -d "$CACHE/classes" @"$CACHE/java-alterados.txt"
else
  echo "cache: java sem mudanca, reaproveitando classes"
fi
HASH_DEX=$(python3 scripts/criador_rapido.py hash build-cache/classes)
if ls "$CACHE"/dex/classes*.dex >/dev/null 2>&1 && [ "$(cat "$CACHE/dex.hash" 2>/dev/null)" = "$HASH_DEX" ]; then
  echo "cache: dex sem mudanca, reaproveitando"
else
  rm -rf "$CACHE/dex" && mkdir -p "$CACHE/dex"
  "$BT/d8" --release --lib "$ANDROID_JAR" --min-api 26 --output "$CACHE/dex" $(find "$CACHE/classes" -name '*.class')
  echo "$HASH_DEX" > "$CACHE/dex.hash"
fi
cp "$CACHE"/dex/classes*.dex build/dex/
cp build/unsigned.apk build/with-dex.apk
DEXS=$(cd build/dex && ls classes*.dex 2>/dev/null || true)
if [ -z "$DEXS" ]; then echo "Nenhum DEX gerado; recusando publicar." >&2; exit 1; fi
# 137: TODOS os DEX (classes.dex, classes2.dex, ...), nao so o primeiro.
(cd build/dex && zip -q ../with-dex.apk $DEXS)
"$BT/zipalign" -f 4 build/with-dex.apk build/aligned.apk
KS="${KEYSTORE_PATH:-debug.keystore}"
KS_PASS="${KEYSTORE_PASSWORD:-android}"
KS_ALIAS="${KEY_ALIAS:-androiddebugkey}"
KEY_PASS="${KEY_PASSWORD:-android}"
if [ -n "${KEYSTORE_PATH:-}" ] && [ ! -f "$KS" ]; then
  echo "Keystore informado em KEYSTORE_PATH não existe; recusando gerar outra chave." >&2
  exit 1
fi
if [ ! -f "$KS" ]; then
  # 137: nunca gerar chave nova — assinatura diferente quebra a atualizacao.
  echo "Keystore permanente ausente ($KS); recusando gerar chave nova." >&2
  exit 1
fi
# Confirma arquivo, senha e alias antes de assinar. Não imprime credenciais.
"$JAVA_HOME/bin/keytool" -list -keystore "$KS" -storepass "$KS_PASS" -alias "$KS_ALIAS" >/dev/null
# 142: assina/valida em arquivo temporario; o APK anterior so e
# trocado depois de tudo passar (falha = versao funcional preservada).
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KS_PASS" --ks-key-alias "$KS_ALIAS" --key-pass "pass:$KEY_PASS" \
  --out build/OlaAndroid-novo.apk build/aligned.apk
"$BT/apksigner" verify --verbose build/OlaAndroid-novo.apk
# 137: validar pacote, versao e DEX do APK final antes de publicar.
BADGING=$("$BT/aapt2" dump badging build/OlaAndroid-novo.apk)
echo "$BADGING" | head -1
echo "$BADGING" | grep -q "package: name='com.eduardo.olaandroid'" || {
  echo "Pacote errado no APK final; recusando publicar." >&2; exit 1; }
echo "$BADGING" | grep -q "versionCode='${VERSION_CODE:-143}'" || {
  echo "versionCode errado no APK final; recusando publicar." >&2; exit 1; }
echo "$BADGING" | grep -q "versionName='${VERSION_NAME:-143.0}'" || {
  echo "versionName errado no APK final; recusando publicar." >&2; exit 1; }
for d in $DEXS; do
  unzip -l build/OlaAndroid-novo.apk "$d" >/dev/null || {
    echo "DEX $d fora do APK final; recusando publicar." >&2; exit 1; }
done
# Compatibilidade: pacote/versao ja conferidos acima; versao tem
# que ser maior que a ultima registrada no historico.
if [ -f OlaAndroid.apk ]; then cp OlaAndroid.apk build-cache/OlaAndroid-anterior.apk; fi
mv build/OlaAndroid-novo.apk OlaAndroid.apk
python3 scripts/criador_rapido.py registrar "${VERSION_CODE:-143}" "${VERSION_NAME:-143.0}" OlaAndroid.apk || {
  echo "Registro no historico falhou; revertendo para o APK anterior." >&2
  if [ -f build-cache/OlaAndroid-anterior.apk ]; then mv build-cache/OlaAndroid-anterior.apk OlaAndroid.apk; fi
  exit 1
}
echo "APK pronto: $(pwd)/OlaAndroid.apk"
