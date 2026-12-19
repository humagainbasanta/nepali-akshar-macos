#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

./gradlew :core:nepali-linguistics:linkReleaseFrameworkMacosArm64
framework="core/nepali-linguistics/build/bin/macosArm64/releaseFramework/AksharEngine.framework"
bundle="dist/Nepali Akshar.app"
rm -rf "$bundle"
mkdir -p "$bundle/Contents/MacOS" "$bundle/Contents/Frameworks" "$bundle/Contents/Resources"
cp macos/NepaliAkshar/Resources/Info.plist "$bundle/Contents/Info.plist"
cp macos/NepaliAkshar/Resources/InputMenuIcon.tiff "$bundle/Contents/Resources/"
cp -R "$framework" "$bundle/Contents/Frameworks/"

swiftc -O -target arm64-apple-macosx13.0 -framework AppKit -framework InputMethodKit \
  -F "$bundle/Contents/Frameworks" \
  -Xlinker -rpath -Xlinker @executable_path/../Frameworks \
  macos/NepaliAkshar/Sources/*.swift \
  -o "$bundle/Contents/MacOS/NepaliAkshar"

codesign --force --deep --sign - "$bundle"
plutil -lint "$bundle/Contents/Info.plist"
echo "Built unsigned development input method: $bundle"
