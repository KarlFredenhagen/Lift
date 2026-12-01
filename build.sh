#!/usr/bin/env bash
# Builds Stuetz.apk without Gradle, using the plain Android build tools.
# Ubuntu/Debian: apt-get install aapt apksigner zipalign android-sdk-platform-23 dalvik-exchange
set -euo pipefail
cd "$(dirname "$0")"

VERSION_CODE=${VERSION_CODE:-1}
VERSION_NAME=${VERSION_NAME:-1.0}
ANDROID_JAR=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
OUT=build

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/gen"

aapt2 compile --dir app/res -o "$OUT/res.zip"
aapt2 link "$OUT/res.zip" -o "$OUT/base.apk" -I "$ANDROID_JAR" \
  --manifest app/AndroidManifest.xml --java "$OUT/gen" \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME"

javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d "$OUT/classes" $(find app/src "$OUT/gen" -name '*.java')
dalvik-exchange --dex --min-sdk-version=26 --output="$OUT/classes.dex" "$OUT/classes"

cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT" && zip -q unsigned.apk classes.dex)
zipalign -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
apksigner sign --ks keystore/stuetz.jks --ks-pass pass:stuetz-app \
  --key-pass pass:stuetz-app --ks-key-alias stuetz \
  --v4-signing-enabled false --out Stuetz.apk "$OUT/aligned.apk"
apksigner verify Stuetz.apk
echo "Built Stuetz.apk ($(du -h Stuetz.apk | cut -f1))"
