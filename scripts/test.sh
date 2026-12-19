#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
./gradlew :core:nepali-linguistics:jvmTest
scripts/build.sh
test -x "dist/Nepali Akshar.app/Contents/MacOS/NepaliAkshar"
plutil -lint "dist/Nepali Akshar.app/Contents/Info.plist"
