#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
case "$(uname -s)" in
  Darwin) platform=darwin ;;
  Linux) platform=linux ;;
  *) echo "Usa scarica-adb.ps1 su Windows." >&2; exit 1 ;;
esac
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
curl -fL "https://dl.google.com/android/repository/platform-tools-latest-$platform.zip" -o "$tmp/adb.zip"
unzip -qo "$tmp/adb.zip" -d .
./platform-tools/adb version
