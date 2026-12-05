#!/bin/sh
# Construit l'APK release signé et publie via FabStore (release GitHub + métadonnées serveur).
# Usage : scripts/publish-update.sh [notes]
set -e
ROOT=$(CDPATH= cd -- "$(dirname "$0")/.." && pwd)
NOTES=${1:-}
GRADLE_KTS="$ROOT/app/build.gradle.kts"
PUBLISH=/Users/fab/Dev/fabstore/server/scripts/publish.sh

VCODE=$(sed -n 's/.*versionCode = \([0-9][0-9]*\).*/\1/p' "$GRADLE_KTS" | head -1)
VNAME=$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' "$GRADLE_KTS" | head -1)
[ -n "$VCODE" ] && [ -n "$VNAME" ] || { echo "versionCode/versionName introuvables dans $GRADLE_KTS"; exit 1; }
[ -x "$PUBLISH" ] || [ -f "$PUBLISH" ] || { echo "script publish introuvable : $PUBLISH"; exit 1; }

cd "$ROOT"
./gradlew :app:assembleRelease

APK="$ROOT/app/build/outputs/apk/release/app-release.apk"
[ -f "$APK" ] || { echo "APK introuvable : $APK"; exit 1; }

exec "$PUBLISH" ios-weather "$APK" "$VCODE" "$VNAME" "$NOTES"
