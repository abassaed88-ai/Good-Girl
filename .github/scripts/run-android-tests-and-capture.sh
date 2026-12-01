#!/usr/bin/env bash
# Run the complete emulator suite and export the daily-sales reference image.
# This script is invoked as one command by android-emulator-runner so shell
# variables and control-flow blocks are preserved across the whole operation.
set +e

gradle :app:connectedDebugAndroidTest --no-daemon --console=plain --stacktrace
test_status=$?

mkdir -p artifacts/daily-sales
screenshot_path="files/daily-sales-reference.png"

if adb shell run-as com.goodgirl.accounting sh -c 'test -s files/daily-sales-reference.png'; then
    adb exec-out run-as com.goodgirl.accounting cat "$screenshot_path" > artifacts/daily-sales/daily-sales-reference.png
    export_status=$?
    if [ "$export_status" -eq 0 ] && [ -s artifacts/daily-sales/daily-sales-reference.png ]; then
        echo "Daily-sales screenshot exported successfully."
        ls -lh artifacts/daily-sales/daily-sales-reference.png
    else
        echo "::error::Screenshot export did not produce a non-empty PNG."
        rm -f artifacts/daily-sales/daily-sales-reference.png
    fi
else
    echo "::error::Daily-sales screenshot was not found in app-private storage."
    adb shell run-as com.goodgirl.accounting ls -la files || true
fi

exit "$test_status"
