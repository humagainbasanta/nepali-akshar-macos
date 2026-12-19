#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bundle="dist/Nepali Akshar.app"
if [[ ! -d "$bundle" ]]; then scripts/build.sh; fi
destination="$HOME/Library/Input Methods/Nepali Akshar.app"
mkdir -p "$HOME/Library/Input Methods"
if [[ -e "$destination" ]]; then mv "$destination" "$destination.backup.$(date +%Y%m%d%H%M%S)"; fi
ditto "$bundle" "$destination"
swift scripts/register.swift "$destination"
echo "Installed $destination. Enable it in System Settings → Keyboard → Text Input → Edit."
