#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
source scripts/android-env.sh

device="${1:-emulator-5554}"
file="wikipedia-50626-r-2026-12-16.apk"
sha256="795c2dffe8a2b808c4c7815adcb96fc4f8606402640dc6574360e4fab6fd482e"
url="https://releases.wikimedia.org/mobile/android/wikipedia/stable/$file"
apk=".local/downloads/$file"

if [[ "$(adb -s "$device" shell getprop sys.boot_completed | tr -d '\r')" != 1 ]]; then
    echo "Start the test emulator first and check its serial with adb devices." >&2
    exit 1
fi

mkdir -p .local/downloads
if [[ ! -f "$apk" ]]; then
    curl --fail --location --retry 3 --output "$apk.part" "$url"
    mv "$apk.part" "$apk"
fi
if command -v sha256sum >/dev/null; then
    printf '%s  %s\n' "$sha256" "$apk" | sha256sum -c -
else
    printf '%s  %s\n' "$sha256" "$apk" | shasum -a 256 -c -
fi
adb -s "$device" install -r "$apk"
