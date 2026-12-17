#!/usr/bin/env bash
# Допоміжні функції для керування емулятором через adb
set -x
mkdir -p shots

shot() { sleep "${2:-1}"; adb exec-out screencap -p > "shots/$1.png"; }

dump() { adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml shots/ui.xml >/dev/null; }

_center() { set -- $(echo "$1" | grep -o 'bounds="[^"]*"' | head -1 | grep -o '[0-9]\+'); echo "$(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))"; }

# натиснути елемент за resource-id
tap_id() { dump; adb shell input tap $(_center "$(grep -o "resource-id=\"$PKG:id/$1\"[^>]*" shots/ui.xml | head -1)"); }

# натиснути елемент, текст якого містить підрядок
tap_text() { dump; adb shell input tap $(_center "$(grep -o "text=\"[^\"]*$1[^\"]*\"[^>]*" shots/ui.xml | head -1)"); }

# ввести ASCII-текст у поле (adb input text не підтримує кирилицю)
type_into() { tap_id "$1"; adb shell input keyevent KEYCODE_MOVE_END; for i in $(seq 1 30); do adb shell input keyevent KEYCODE_DEL; done; adb shell input text "$2"; }

hide_kb() { adb shell input keyevent 111; sleep 1; }

back() { adb shell input keyevent KEYCODE_BACK; sleep 2; }
