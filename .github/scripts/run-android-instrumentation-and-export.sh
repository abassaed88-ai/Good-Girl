#!/usr/bin/env bash
# Run Android instrumentation tests, export validated emulator screenshots,
# and preserve the Gradle test exit code in this one shell process.
set +e

gradle :app:connectedDebugAndroidTest --no-daemon --console=plain --stacktrace
test_status=$?

mkdir -p app/build/reports/daily-sales-screenshot
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-screen.png \
  app/build/reports/daily-sales-screenshot/daily-sales-screen.png
screen_export_status=$?
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-ledger.png \
  app/build/reports/daily-sales-screenshot/daily-sales-ledger.png
ledger_export_status=$?

python3 -c 'import pathlib,sys; p=pathlib.Path("app/build/reports/daily-sales-screenshot"); names=["daily-sales-screen.png","daily-sales-ledger.png"]; bad=[]; [(bad.append(n) if (not (p/n).is_file() or len((p/n).read_bytes()) < 1000 or (p/n).read_bytes()[:8] != bytes.fromhex("89504e470d0a1a0a")) else print(f"{n}: validated PNG, bytes={len((p/n).read_bytes())}")) for n in names]; print("Invalid or missing screenshots:", ", ".join(bad) if bad else "none"); sys.exit(1 if bad else 0)'
screenshot_validation_status=$?

if [ "$test_status" -ne 0 ]; then
  echo "::error::Android instrumentation tests failed with exit code $test_status"
  exit "$test_status"
fi
if [ "$screen_export_status" -ne 0 ] || [ "$ledger_export_status" -ne 0 ] || [ "$screenshot_validation_status" -ne 0 ]; then
  echo "::error::Android screenshot export or PNG validation failed"
  exit 1
fi
exit 0
