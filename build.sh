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
# 68.0: embute o código-fonte atual para ela sincronizar sozinha
# com o Vivi-Updates (a causa do "não montou" era código antigo lá).
rm -rf app/src/main/assets/codigo
mkdir -p app/src/main/assets/codigo
# 78.0: o workflow NAO entra nos assets — o Android tira a pasta
# oculta .github do APK e o indice mandava sincronizar um arquivo
# que nao estava la (erro do print dele). O workflow que ja esta
# no Vivi-Updates chama o script novo sincronizado.
for f in build.sh ola-android-version.json LEIA-ME.md \
    R*-RELATORIO.md RELATORIO-VIVI-V01-R*.md README.md \
    scripts/aplicar_mudanca.py scripts/sanitizar_prompt.py \
    app/src/main/AndroidManifest.xml; do
  mkdir -p "app/src/main/assets/codigo/$(dirname "$f")"
  cp "$f" "app/src/main/assets/codigo/$f"
done
for d in servidor-vivi app/src/main/java app/src/main/res/drawable \
    app/src/main/res/mipmap-anydpi-v26 app/src/main/res/values \
    app/src/main/res/xml assets-b64; do
  mkdir -p "app/src/main/assets/codigo/$d"
  cp -r "$d"/. "app/src/main/assets/codigo/$d"/
done
find app/src/main/assets/codigo -type f | sed 's|app/src/main/assets/codigo/||' | sort > app/src/main/assets/codigo/indice.txt
rm -rf build && mkdir -p build/compiled build/classes build/dex
"$BT/aapt2" compile --dir app/src/main/res -o build/compiled/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" --manifest app/src/main/AndroidManifest.xml \
  -A app/src/main/assets --java build/gen --min-sdk-version 26 --target-sdk-version 34 --version-code ${VERSION_CODE:-138} --version-name ${VERSION_NAME:-138.0} \
  build/compiled/res.zip
find app/src/main/java build/gen -name '*.java' > build/sources.txt
"$JAVA_HOME/bin/javac" -g:none -encoding UTF-8 -source 17 -target 17 -cp "$ANDROID_JAR" -d build/classes @build/sources.txt
"$BT/d8" --release --lib "$ANDROID_JAR" --min-api 26 --output build/dex $(find build/classes -name '*.class')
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
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KS_PASS" --ks-key-alias "$KS_ALIAS" --key-pass "pass:$KEY_PASS" \
  --out OlaAndroid.apk build/aligned.apk
"$BT/apksigner" verify --verbose OlaAndroid.apk
# 137: validar pacote, versao e DEX do APK final antes de publicar.
BADGING=$("$BT/aapt2" dump badging OlaAndroid.apk)
echo "$BADGING" | head -1
echo "$BADGING" | grep -q "package: name='com.eduardo.olaandroid'" || {
  echo "Pacote errado no APK final; recusando publicar." >&2; exit 1; }
echo "$BADGING" | grep -q "versionCode='${VERSION_CODE:-138}'" || {
  echo "versionCode errado no APK final; recusando publicar." >&2; exit 1; }
echo "$BADGING" | grep -q "versionName='${VERSION_NAME:-138.0}'" || {
  echo "versionName errado no APK final; recusando publicar." >&2; exit 1; }
for d in $DEXS; do
  unzip -l OlaAndroid.apk "$d" >/dev/null || {
    echo "DEX $d fora do APK final; recusando publicar." >&2; exit 1; }
done
echo "APK pronto: $(pwd)/OlaAndroid.apk"
