#!/bin/bash
# Manual build for Muse Clone Kaguya (no Gradle).
#
# Requirements:
#   - JDK 17 (JAVA_HOME, default ~/jdk17)
#   - Android SDK with build-tools 28.0.3 and platform android-28
#     (ANDROID_HOME, default ~/android-sdk)
#   - Python 3 with Pillow (for gen.py: manifest + icons + background)
#
# Signing is optional and uses YOUR OWN keystore via environment variables.
# No keystore or password is included in this repository:
#   KEYSTORE_PATH=/path/to/your.keystore KEYSTORE_PASSWORD=... \
#   KEY_ALIAS=... KEY_PASSWORD=... bash build-rebuild.sh
# Without them the script stops after producing out/app-aligned.apk (unsigned).
set -e
export JAVA_HOME="${JAVA_HOME:-$HOME/jdk17}"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="${ANDROID_HOME:-$HOME/android-sdk}"
BT="$SDK/build-tools/28.0.3"
ANDROID_JAR="$SDK/platforms/android-28/android.jar"
HERE="$(cd "$(dirname "$0")" && pwd)"
APP_DIR="$HERE/app/src/main"
OUT="$HERE/out"
FINAL="$HERE/Muse Clone Kaguya-v1.3.0.apk"

python3 "$HERE/gen.py"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "== 1. R.java =="
"$BT/aapt" package -f -m -J "$OUT/gen" -M "$APP_DIR/AndroidManifest.xml" \
    -S "$APP_DIR/res" -I "$ANDROID_JAR"

echo "== 2. Compile Java =="
find "$APP_DIR/java" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -nowarn -bootclasspath "$ANDROID_JAR" \
    -d "$OUT/classes" @"$OUT/sources.txt"

echo "== 3. DEX =="
"$BT/d8" --release --lib "$ANDROID_JAR" --output "$OUT/dex" \
    $(find "$OUT/classes" -name '*.class')

echo "== 4. Package =="
"$BT/aapt" package -f -M "$APP_DIR/AndroidManifest.xml" -S "$APP_DIR/res" \
    -I "$ANDROID_JAR" -F "$OUT/app-unsigned.apk"
(cd "$OUT/dex" && "$BT/aapt" add "$OUT/app-unsigned.apk" classes.dex >/dev/null)

echo "== 5. Zipalign =="
"$BT/zipalign" -f 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"

if [ -z "$KEYSTORE_PATH" ]; then
    echo "== 6. Sign skipped (KEYSTORE_PATH not set) =="
    echo "Unsigned APK: $OUT/app-aligned.apk"
    echo "Set KEYSTORE_PATH/KEYSTORE_PASSWORD (and KEY_ALIAS/KEY_PASSWORD if needed) to sign."
    exit 0
fi

echo "== 6. Sign =="
"$BT/apksigner" sign --ks "$KEYSTORE_PATH" \
    --ks-pass "pass:$KEYSTORE_PASSWORD" \
    ${KEY_ALIAS:+--ks-key-alias "$KEY_ALIAS"} \
    ${KEY_PASSWORD:+--key-pass "pass:$KEY_PASSWORD"} \
    --out "$FINAL" "$OUT/app-aligned.apk"

echo "== 7. Verify =="
"$BT/apksigner" verify --print-certs "$FINAL" | head -3
"$BT/aapt" dump badging "$FINAL" | head -5
ls -lh "$FINAL"
