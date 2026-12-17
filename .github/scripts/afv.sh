#!/usr/bin/env bash
source .github/scripts/common.sh
PKG=ua.pkng.afv
adb install -r afv/app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n $PKG/.MainActivity
shot 01_main 6
tap_id btnOpenBook;  shot 02_book_explicit 3
back;                shot 03_back_toast 0
tap_id btnRate5;     shot 04_result_lifecycle 3
tap_id btnImplicit;  shot 05_book_implicit 3
tap_id btnRate3;     shot 06_result_3 3
tap_id btnShare;     shot 07_share_chooser 4
back
tap_id btnFragments; shot 08_catalog_fragment 3
tap_text "МІСТО";    shot 09_detail_fragment 3
tap_id btnLike; tap_id btnLike; shot 10_likes 2
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
shot 11_rotated_viewmodel 4
adb shell settings put system user_rotation 0
sleep 3
back;                shot 12_back_to_catalog 2
adb logcat -d -s Lifecycle FragmentLifecycle > shots/logcat_lifecycle.txt
exit 0
