#!/usr/bin/env bash
# Checks that the tools are here, and builds the app once.
set -euo pipefail
cd "$(dirname "$0")/.."

java=$(java -version 2>&1 | sed -nE 's/.* version "([0-9]+).*/\1/p' | head -1)
[ "${java:-0}" -ge 25 ] || { echo "Please install Java 25: https://adoptium.net"; exit 1; }
sdk=${ANDROID_HOME:-$(sed -n 's/^sdk.dir=//p' local.properties 2> /dev/null || true)}
[ -d "$sdk" ] || { echo "Please install the Android SDK and set ANDROID_HOME"; exit 1; }
[ -d "$sdk/platforms/android-37.2" ] || {
  echo "Please run: sdkmanager \"platforms;android-37.2\" \"build-tools;37.0.0\""
  exit 1
}

./gradlew assembleGithubPreview
echo "Ready: build/outputs/apk/github/preview/AnyRemote-github-preview.apk"
