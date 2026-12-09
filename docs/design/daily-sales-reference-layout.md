# Daily Sales — Approved Reference Layout

The user-approved reference image is the source of truth for the daily-sales screen. The attached 1408 × 1056 reference is a landscape 4:3 composition; the user's installed phone runs in portrait. Keep the visual hierarchy and all named controls, and adapt dimensions responsively rather than shrinking text until it becomes unusable.

## Required hierarchy

1. Top identity/navigation bar: back, date, title "المبيعات اليومية", Good Girl identity, home, menu.
2. Action/date/search row: "بيع جديد", "تقرير اليوم", name/code search, selected date.
3. One continuous Excel-like sales ledger, RTL, with columns: sequence, item name, quantity/unit, sale price/currency, profit, customer (cash/credit), expenses, notes, and row actions.
4. Three clearly separated entry work areas: item search/selection and barcode; quantity with +/- and unit choices; sale price with currency and discount/received amount.
5. A single horizontal totals strip: sales, profit, expenses, operation count.
6. Add-line action, floating calculator, and bottom navigation.

## Functional rules

- All displayed values must come from the existing repositories/state; no decorative sample rows.
- Preserve review-before-posting and draft recovery.
- Keep historical posted invoices immutable. Corrections must use a documented reversal/correction workflow; do not silently delete posted accounting records.
- Keep customer credit/cash defaults, inventory updates, expense posting, and multi-currency totals accurate.
- Preserve existing stable test tags unless a test is deliberately migrated with equivalent coverage.

## Acceptance checks

- Capture emulator screenshots at the same device density and compare the screen hierarchy, column order, spacing, colors, and control placement with the reference.
- Review both light and dark palettes; the approved reference is the light palette.
- Run the complete unit and Android instrumentation suite.
- Confirm the APK is built only after instrumentation passes.
- Never describe the implementation as an exact match until the actual emulator capture has been reviewed against the reference.
