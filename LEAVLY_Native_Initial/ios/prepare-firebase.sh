#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
dest=LEAVLY/GoogleService-Info.plist
if [[ -n "${LEAVLY_FIREBASE_IOS_PLIST_BASE64:-}" ]]; then
  printf "%s" "$LEAVLY_FIREBASE_IOS_PLIST_BASE64" | base64 -D > "$dest"
fi
if [[ -f "$dest" ]]; then
  /usr/libexec/PlistBuddy -c "Print :BUNDLE_ID" "$dest" | grep -qx com.leavly.demo
  /usr/libexec/PlistBuddy -c "Print :PROJECT_ID" "$dest" | grep -qx leavly-fae36
  echo "LEAVLY Firebase client configuration validated."
else
  echo "Firebase client configuration absent; local demo and simulated payloads remain available."
fi
