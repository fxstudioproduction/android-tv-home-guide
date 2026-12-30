#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/source"
sdk="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
bt="$sdk/build-tools/34.0.0"
jar="$sdk/platforms/android-34/android.jar"
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp/classes" "$tmp/dex"
javac --release 8 -cp "$jar" -d "$tmp/classes" ./*.java
"$bt/d8" --lib "$jar" --output "$tmp/dex" "$tmp/classes"/local/tvhome/homeguard/*.class
"$bt/aapt" package -f -M AndroidManifest.xml -I "$jar" -F "$tmp/app.apk"
zip -q -j "$tmp/app.apk" "$tmp/dex/classes.dex"
"$bt/zipalign" -f 4 "$tmp/app.apk" "$tmp/aligned.apk"
"$bt/apksigner" sign --ks "${TVHOME_KEYSTORE:-../../../source/tvhome-signing.jks}" --ks-key-alias local --out ../HomeGuard.apk "$tmp/aligned.apk"
