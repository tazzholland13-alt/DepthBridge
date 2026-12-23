#!/usr/bin/env bash
set -euo pipefail
for variant in normal diagnostic; do
  if [[ "$variant" = normal ]]; then
    apk=verified/DepthBridge-0.2.1.apk
    pkg=dev.depthbridge
  else
    apk=verified/DepthBridge-0.2.1-diagnostic.apk
    pkg=dev.depthbridge.diagnostic
  fi
  adb install "$apk"
  adb shell pm path "$pkg" | grep -F 'package:'
  adb shell am start -W -n "$pkg/dev.depthbridge.MainActivity" | tee /tmp/depthbridge-launch.txt
  grep -F 'Status: ok' /tmp/depthbridge-launch.txt
  sleep 3
  adb shell pidof "$pkg"
  adb shell am force-stop "$pkg"
  echo "PASS: installed and launched $pkg"
done
