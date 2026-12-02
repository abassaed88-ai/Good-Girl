#!/usr/bin/env bash
# Run Android instrumentation tests, export validated emulator screenshots,
# and preserve the Gradle test exit code in this one shell process.
set +e

# Validate the two previously blocked user flows first. Only proceed to the full
# Android instrumentation suite when both focused classes pass.
gradle :app:connectedDebugAndroidTest --no-daemon --console=plain --stacktrace \
  -Pandroid.testInstrumentationRunnerArguments.class=com.goodgirl.accounting.DailySalesReviewConfirmationTest
daily_sales_test_status=$?
mkdir -p app/build/reports/focused-ui-tests/daily-sales
cp -R app/build/outputs/androidTest-results/connected/debug/. app/build/reports/focused-ui-tests/daily-sales/ 2>/dev/null || true
cp -R app/build/reports/androidTests/connected/debug/. app/build/reports/focused-ui-tests/daily-sales/ 2>/dev/null || true

# Run the second focused class even when the first one fails so both
# regression results are available in the same CI attempt.
gradle :app:connectedDebugAndroidTest --no-daemon --console=plain --stacktrace \
  -Pandroid.testInstrumentationRunnerArguments.class=com.goodgirl.accounting.PartyStatementPaymentUiTest
party_statement_test_status=$?
mkdir -p app/build/reports/focused-ui-tests/supplier-statement
cp -R app/build/outputs/androidTest-results/connected/debug/. app/build/reports/focused-ui-tests/supplier-statement/ 2>/dev/null || true
cp -R app/build/reports/androidTests/connected/debug/. app/build/reports/focused-ui-tests/supplier-statement/ 2>/dev/null || true

if [ "$daily_sales_test_status" -ne 0 ] || [ "$party_statement_test_status" -ne 0 ]; then
  echo "::error::Focused Android UI tests failed (daily sales=$daily_sales_test_status, supplier statement=$party_statement_test_status)"
  exit 1
fi

echo "Both focused Android UI test classes passed; starting the complete instrumentation suite."
gradle :app:connectedDebugAndroidTest --no-daemon --console=plain --stacktrace
test_status=$?

mkdir -p app/build/reports/daily-sales-screenshot
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-screen.png \
  app/build/reports/daily-sales-screenshot/daily-sales-screen.png
screen_export_status=$?
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-ledger.png \
  app/build/reports/daily-sales-screenshot/daily-sales-ledger.png
ledger_export_status=$?
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-entry.png \
  app/build/reports/daily-sales-screenshot/daily-sales-entry.png
entry_export_status=$?
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-entry-middle.png \
  app/build/reports/daily-sales-screenshot/daily-sales-entry-middle.png
entry_middle_export_status=$?
adb pull /sdcard/Pictures/GoodGirlVisualReview/daily-sales-entry-details.png \
  app/build/reports/daily-sales-screenshot/daily-sales-entry-details.png
entry_details_export_status=$?

python3 -c 'import hashlib,pathlib,sys; p=pathlib.Path("app/build/reports/daily-sales-screenshot"); names=["daily-sales-screen.png","daily-sales-ledger.png","daily-sales-entry.png","daily-sales-entry-middle.png","daily-sales-entry-details.png"]; bad=[]; hashes=[]; [(bad.append(n) if (not (p/n).is_file() or len((p/n).read_bytes()) < 1000 or (p/n).read_bytes()[:8] != bytes.fromhex("89504e470d0a1a0a")) else (hashes.append(hashlib.sha256((p/n).read_bytes()).hexdigest()),print(f"{n}: validated PNG, bytes={len((p/n).read_bytes())}"))) for n in names]; print("Invalid or missing screenshots:", ", ".join(bad) if bad else "none"); distinct=len(set(hashes))==len(names); print("All screenshot views distinct:", distinct); sys.exit(1 if bad or not distinct else 0)'
screenshot_validation_status=$?

if [ "$test_status" -ne 0 ]; then
  echo "::error::Android instrumentation tests failed with exit code $test_status"
  exit "$test_status"
fi
if [ "$screen_export_status" -ne 0 ] || [ "$ledger_export_status" -ne 0 ] || [ "$entry_export_status" -ne 0 ] || [ "$entry_middle_export_status" -ne 0 ] || [ "$entry_details_export_status" -ne 0 ] || [ "$screenshot_validation_status" -ne 0 ]; then
  echo "::error::Android screenshot export or PNG validation failed"
  exit 1
fi
exit 0
