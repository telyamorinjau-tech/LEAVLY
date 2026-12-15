#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
archive=LEAVLY-iOS-Brand-Assets.zip
expected=716a11e2246361aff65738293b4439c621e693e6c8ed413ef73b809076c1b9af
if [[ ! -f "$archive" ]]; then
  if [[ "${LEAVLY_ALLOW_DEV_BRAND:-0}" == "1" ]]; then
    echo "WARNING: exact approved artwork absent. Generating Android-vector DEVELOPMENT fallback." >&2
    swift generate-dev-brand.swift
    exit 0
  fi
  echo "Approved brand asset pack missing: upload $archive into LEAVLY_Native_Initial/ios." >&2
  exit 1
fi
actual="$(shasum -a 256 "$archive" | awk '{print $1}')"
[[ "$actual" == "$expected" ]] || { echo "Brand asset checksum mismatch" >&2; exit 1; }
unzip -oq "$archive" -d LEAVLY
for asset in Assets.xcassets/AppIcon.appiconset/AppIcon.png Assets.xcassets/LeavlyBrandSplash.imageset/Splash.png Assets.xcassets/LeavlyBrandMark.imageset/BrandMark.png; do
  test -s "LEAVLY/$asset"
done
