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
rm -rf build && mkdir -p build/compiled build/classes build/dex
"$BT/aapt2" compile --dir app/src/main/res -o build/compiled/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" --manifest app/src/main/AndroidManifest.xml \
  --java build/gen --min-sdk-version 26 --target-sdk-version 34 --version-code ${VERSION_CODE:-20} --version-name ${VERSION_NAME:-20.0} \
  build/compiled/res.zip
find app/src/main/java build/gen -name '*.java' > build/sources.txt
"$JAVA_HOME/bin/javac" -g:none -encoding UTF-8 -source 17 -target 17 -cp "$ANDROID_JAR" -d build/classes @build/sources.txt
"$BT/d8" --release --lib "$ANDROID_JAR" --min-api 26 --output build/dex $(find build/classes -name '*.class')
cp build/unsigned.apk build/with-dex.apk
(cd build/dex && zip -q ../with-dex.apk classes.dex)
"$BT/zipalign" -f 4 build/with-dex.apk build/aligned.apk
KS="${KEYSTORE_PATH:-debug.keystore}"
if [ ! -f "$KS" ]; then
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$KS" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Teste,C=BR"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
  --out OlaAndroid.apk build/aligned.apk
"$BT/apksigner" verify --verbose OlaAndroid.apk
echo "APK pronto: $(pwd)/OlaAndroid.apk"
