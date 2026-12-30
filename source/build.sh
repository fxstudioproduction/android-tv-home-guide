#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
sdk="${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}"
bt="$sdk/build-tools/34.0.0"
jar="$sdk/platforms/android-34/android.jar"
mkdir -p assets
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp/classes" "$tmp/dex"
javac --release 8 -cp "$jar" -d "$tmp/classes" Home.java FilmButton.java
"$bt/d8" --lib "$jar" --output "$tmp/dex" "$tmp/classes"/local/tvhome/launcher/*.class
"$bt/aapt" package -f -M AndroidManifest.xml -A assets -S res -I "$jar" -F "$tmp/unsigned.apk"
zip -q -j "$tmp/unsigned.apk" "$tmp/dex/classes.dex"
"$bt/zipalign" -f 4 "$tmp/unsigned.apk" "$tmp/aligned.apk"
keystore="${TVHOME_KEYSTORE:-$PWD/tvhome-signing.jks}"
if [ ! -f "$keystore" ]; then
  keytool -genkeypair -keystore "$keystore" -alias local -dname CN=TvHome -keyalg RSA -validity 10000
fi
"$bt/apksigner" sign --ks "$keystore" --ks-key-alias local --out TvHome.apk "$tmp/aligned.apk"
