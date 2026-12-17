#!/usr/bin/env bash
source .github/scripts/common.sh
PKG=ua.pkng.shcherban
adb install -r hello/app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n $PKG/.MainActivity
shot 01_started 6
tap_id button1
shot 02_pressed 2
exit 0
