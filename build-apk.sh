#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
VERSION_NAME="${VERSION_NAME:-1.0}"
VERSION_CODE="${VERSION_CODE:-1}"
export VERSION_NAME VERSION_CODE
chmod +x ./gradlew
echo "Baue Backdisplay v${VERSION_NAME} (Code ${VERSION_CODE})..."
./gradlew :app:assembleDebug --no-daemon
OUT="Backdisplay_v${VERSION_NAME}.apk"
cp app/build/outputs/apk/debug/app-debug.apk "$OUT"
echo "Fertig: $OUT"
ls -lh "$OUT"
