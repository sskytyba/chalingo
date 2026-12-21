#!/bin/sh
# Builds the app and runs the smoke test on the first available iPhone simulator.
set -eu
cd "$(dirname "$0")"

simulator=$(xcrun simctl list devices available | grep iPhone | grep -oE '[0-9A-F]{8}(-[0-9A-F]{4}){3}-[0-9A-F]{12}' | head -n 1 || true)
if [ -z "$simulator" ]; then
    echo "No iPhone simulator. Install one:" >&2
    echo "  sudo xcodebuild -runFirstLaunch" >&2
    echo "  xcodebuild -downloadPlatform iOS" >&2
    exit 1
fi

exec xcodebuild test -quiet -project Chalingo.xcodeproj -scheme Chalingo \
    -destination "id=$simulator" -derivedDataPath build
