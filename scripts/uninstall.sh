#!/usr/bin/env bash
set -euo pipefail
destination="$HOME/Library/Input Methods/Nepali Akshar.app"
if [[ -d "$destination" ]]; then rm -rf "$destination"; fi
echo "Removed $destination. Remove the input source from System Settings if still listed."
