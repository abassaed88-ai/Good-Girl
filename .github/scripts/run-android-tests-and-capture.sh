#!/usr/bin/env bash
# Run the complete emulator suite and export the daily-sales reference image.
# The screenshot is captured by the instrumentation test into shared emulator
# storage, so it survives app uninstall/cleanup after connectedDebugAndroidTest.
set +e

gradle :app:connectedDebugAndroidTest --no-daemon --console=plain --stacktrace
test_status=$?

mkdir -p artifacts/daily-sales
screenshot_path="/sdcard/daily-sales-reference.png"
output_path="artifacts/daily-sales/daily-sales-reference.png"

if adb pull "$screenshot_path" "$output_path"; then
    if [ -s "$output_path" ]; then
        echo "Daily-sales screenshot exported successfully."
        ls -lh "$output_path"
    else
        echo "::error::Screenshot pull produced an empty PNG."
        rm -f "$output_path"
    fi
else
    echo "::error::Daily-sales screenshot was not found in shared emulator storage."
    adb shell ls -l /sdcard/daily-sales-reference.png || true
fi

exit "$test_status"
