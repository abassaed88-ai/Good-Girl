# Good Girl — Approved next development batch

Branch: `fix/daily-sales-party-touch-ui-20261129`
Base branch: `main` (must remain untouched; no merge without explicit approval)

## Accepted work items

1. Fix the dashboard menu button so it opens its navigation panel.
2. Fix the master-data entry so it opens the intended screen.
3. Investigate and fix Arabic text input composition/display across affected fields, including POS search; avoid field-by-field workarounds if the root cause is shared.
4. Add a dedicated central product list with search and product management.
5. Allow permanent deletion only when safe; archive products with historical transactions, hide them from new transaction selection, and provide restoration.
6. Improve internal/original barcode management and product association.
7. Provide batch barcode label printing: select multiple products, specify copies per product, generate a single PDF.
8. Replace the current POS interaction with a Daily Sales ledger-like table (Excel-style): item, quantity/unit, sale price, profit snapshot, optional customer for credit sale, barcode scan/search, confirm sale, and integration with inventory, customers, reports, and accounting. Avoid duplicate postings.
9. Prepare the user's provided Good Girl logo as the Android launcher icon (remove phone-number strip; preserve logo identity and make adaptive-icon assets).

## Execution and validation rules

- Work only on the development branch; do not modify `main` or merge PR #1 without explicit approval.
- Prioritize reusable existing accounting/inventory repositories; no duplicate business logic.
- Add focused tests for each change and run full unit/instrumentation/build checks before APK delivery.
- Confirm signed release with the permanent signing key and verify compatibility before recommending installation.
- This document records approved scope; it does not claim any item is implemented.

## 10. Approved daily-sales screen — exact reference layout (2026-11-28)

The user's generated reference image is the required visual target for the single daily-sales window. Do not replace it with card-based or abbreviated layouts.

- Header: back navigation, date, title `المبيعات اليومية`, home, and menu controls as in the approved reference.
- Ledger columns, in order: `تسلسل` (narrow), `المادة` (wide), `الكمية / الوحدة`, `المبيع`, `الأرباح`, `العميل (دائن / لأجل)`, `مصروفات`, `ملاحظات`. Column widths must be content-aware and proportional; headers and cells must align.
- Main grid: editable rows, visible grid borders, teal header, light icy-blue background, white cells, horizontal and vertical scrolling, Western numerals, Arabic RTL. Keep a clear row-add action.
- Material-cell interaction: popup/picker with barcode scanning as an action, and text search by material name or numeric product code. Do not add a separate barcode-search field.
- Quantity/unit interaction: quantity editor and only units supported for the selected product, including piece, carton, milliliter, and gram as configured. Packaging conversions are product-specific and snapshotted on transaction lines.
- Sale interaction: enter price and choose SYP or USD; preserve currency and exchange-rate snapshot. Never combine currency totals without a transparent conversion.
- Customer interaction: choose from existing customers or add a customer without leaving the sales screen; optional for cash sales, required when posting an outstanding credit balance.
- Profit column: derived from effective cost and transaction snapshots, not a user-editable arbitrary amount. Expense column and notes must be editable with validation and clear accounting treatment.
- Totals strip: separate totals by currency where applicable, including sales, profit, expenses, and count; never sum SYP and USD together silently.
- Calculator: floating, movable/show-hide, placed so it does not obstruct table cells or input; basic arithmetic, percent, clear and copy result.
- Review/confirm safeguards: validate stock, units, price, currency/rate, customer and expenses; prevent duplicate posting. Posting must update inventory, accounting/journals, customer balances, and reports atomically or leave the draft intact.
- Draft safety: persist pending rows and partially entered current row in Room; restore on screen launch; preserve drafts on failures; clear only after successful posting. Idempotent posting must be tested.
- Visual acceptance: compare the implemented screen against the exact approved reference image. Success in CI or functionality alone is not visual acceptance.

## 11. Units and conversion — approved, not yet claimed implemented

Each product uses a base inventory unit and may have at most one configured packaging unit, either `علبة` or `كرتونة` (never both for the same product). Supported units include piece, milliliter, and gram. A product may be sold using its configured base unit or packaging unit; stock deduction is converted to base quantity using the saved conversion factor. Fractional quantities are allowed where appropriate. Save the selected unit and factor as transaction snapshots so future product configuration changes do not rewrite historical transactions. Apply the same conversion model to purchases, inventory, and sales, with focused conversion/precision/stock-validation tests.

## 12. User-approved visual reference image for the Daily Sales ledger — 2026-11-29

The image supplied by the user on 2026-11-29 is formally added as a primary design reference for implementation and visual acceptance of the `المبيعات اليومية` (Daily Sales) screen. It supplements section 10 and must be followed, not merely used as inspiration.

- Layout: a compact, spreadsheet-like RTL ledger occupying the upper screen, with a clearly aligned header row and visible row separators; keep the entry controls and summary strip below the grid.
- Header: back arrow, calendar/date and weekday, centered `المبيعات اليومية` title with sales-cart icon, home icon, and menu icon.
- Grid columns and ordering follow section 10, including the narrow sequence column, material, quantity/unit, sale, profit, customer (credit/term), expenses and notes.
- The active material cell is visually highlighted; the material chooser is a panel on the right with barcode-scanning action, material-name search and selectable material rows. Barcode scan is an action, not a separate search field.
- Quantity/unit editor: distinct panel with plus/minus quantity controls and product-supported unit buttons. Unit options must be product-configured (examples in the reference include piece, carton, milliliter and gram), not universally enabled.
- Sale-price editor: distinct panel for selecting SYP or USD and entering the price, with confirm and cancel actions. Keep transaction currency and rate snapshots.
- Bottom totals strip: clearly separated blocks for sales, profit, expenses and operation count, with currency-aware totals and no silent mixing of SYP and USD.
- Keep a prominent row-add button and a floating calculator button available without obstructing entry or grid cells.
- Visual style: teal/turquoise header and action accents; icy/light-blue overall surface; white/light cells and panels; legible high-contrast Arabic RTL text and Western digits; clean borders and proportions faithful to the reference.
- Acceptance: the implementation must be visually compared with this image/reference layout as well as tested for correct posting and integration. A successful build or automated test alone does not establish visual acceptance.

This section records the approved design target only; it does not claim that the screen has already been implemented or accepted.

## 13. User-approved home dashboard icon and layout reference — 2026-11-29

The image supplied on 2026-11-29 is formally approved as the visual reference for the Android app's home dashboard, especially the icons and tile layout. Use it as a design target rather than generic placeholder icons.

- Header/banner: Good Girl branding, home label, and settings icon; preserve the brand identity while avoiding reliance on the image's example financial values.
- Summary tiles: sales today, profit today, customer debts, and cash balance; display values sourced from real app data and currency-aware presentation.
- Home shortcut grid: the reference iconography and tile-style presentation are the approved visual target for shortcuts including Daily Sales, Purchases, Inventory, Price Setting, Calculator, Currency Management, Reports, and Expenses. Use clear consistent icon illustrations, appropriate labels, and proportional white cards on the light background.
- Recent transactions panel: display the latest real transactions and provide a navigation action to view all; do not use sample transactions in production.
- Bottom navigation: home, sales, inventory and more, consistent with the visual reference and functional navigation destinations.
- Visual design: light icy-blue surface, white rounded cards, coherent colored iconography and accents, readable Arabic RTL, high-contrast typography. The provided image is a design reference; illustrative sample amounts are not implementation data.
- Settings entry and every home shortcut must navigate to working screens; the home dashboard itself must be visually compared against the approved reference for acceptance.

This section records the approved dashboard design reference only; it does not claim that the dashboard has already been implemented or accepted.


## 14. Approved shared visual style for non-home screens — 2026-11-29

The user's image supplied on 2026-11-29 is approved as a shared style reference for the color palette, field and button design, and shortcut/navigation symbols used throughout application screens and windows other than the home dashboard. The home dashboard continues to follow its separately approved reference (section 13).

- Palette and modes: apply the blue/cyan/turquoise family shown in the reference, with coordinated light mode and dark navy mode; retain readable contrast and avoid inconsistent screen-specific palettes.
- Headers and navigation: consistent compact top bar with back, home, screen title, and menu where applicable; consistent bottom app navigation/footer pattern where the reference shows it.
- Fields and controls: rounded, clearly bordered input fields; coherent spacing, alignment and focus/selection states; legible Arabic RTL labels and Western digits.
- Buttons: consistent rounded button shapes, blue/cyan primary actions, distinct but harmonious destructive/cancel actions, clear icons and labels, and accessible contrast.
- Window shortcuts and symbols: use a coherent, recognizable icon style for actions and screen shortcuts across non-home windows, matching the visual language of the reference rather than generic placeholder glyphs.
- Tables and lists: coordinated header styling, clear row separation, light surfaces in light mode, and corresponding readable dark-mode surfaces.
- Dialogs and confirmation states: consistent modal/overlay, success and warning presentation, action buttons, and feedback.
- Apply this style consistently to pricing/exchange-rate management, invoice entry, inventory, account lists/statements, reports, settings, dialogs and other non-home screens.
- Acceptance: visual comparison against this reference is required for representative screens and controls. This is a design requirement only; it does not claim implementation or visual acceptance has already occurred.

This reference is for screens/windows other than the home dashboard; the home dashboard icon/layout reference is section 13.


## 15. Additional visual benchmark for daily-sales ledger — 2026-11-29

The newly generated preview image shown in the conversation on 2026-11-29 is designated as a concrete visual comparison benchmark for the daily-sales table redesign. It does not replace the functional and interaction requirements in sections 10 and 12; those remain authoritative for behavior and detailed columns.

- Compact RTL spreadsheet layout with a turquoise/teal title bar and clear daily-sales title; keep the Good Girl branding modest and consistent.
- Date control, material search, daily report and new-sale actions are grouped above the ledger, aligned cleanly and scaled for phone screens.
- Use an actual grid/table with clear borders, row heights, column headings and editable-row affordances—not stacked cards in place of the table.
- Visual proportions: narrow sequence column; wide material-name column; quantity/unit, sale price and profit columns; notes and actions arranged with legible widths. Where the detailed reference requires customer and expenses columns, retain them, adapting horizontal scroll for phone width rather than omitting them.
- Show edit/delete actions as compact icons in the action column, with accessible touch targets and confirmation for deletion.
- A currency-aware summary strip beneath the table separates total sales, profit and operation count; include expenses/currency breakdown where required by the detailed reference. Do not use sample figures as app data.
- Place invoice-print/share-report actions in a secondary area; avoid crowding the ledger.
- Bottom shortcut/navigation area uses consistent turquoise/blue icon tiles and Arabic labels, with home clearly reachable.
- Apply approved light mode: icy/light-blue background, white/light table cells, turquoise/teal header/action accents and dark readable text; dark mode should translate the same structure into navy surfaces and turquoise accents.
- This benchmark must be compared against a real app screenshot before APK release. Automated tests alone are not visual acceptance; capture/inspect representative screen dimensions, table layout, RTL alignment, spacing, overflow, and scroll behavior.

This is a visual acceptance benchmark only and does not claim implementation or acceptance.


## 16. User-provided daily sales ledger screenshot — definitive visual reference (2026-11-29)

The screenshot newly provided by the user in this conversation is the definitive visual target for the Daily Sales screen. Use that screenshot—not prior generated illustrations—as the visual comparison reference. Preserve the spreadsheet ledger and the compact landscape/table-oriented structure shown, adapting to the device viewport without replacing the grid with cards.

- Top teal/green gradient header bar: back arrow at far left; date/calendar and weekday; centered Arabic title "المبيعات اليومية" with cart icon; home icon and hamburger/menu at right.
- Ledger table directly below the header. RTL column arrangement shown: sequence number; material name; quantity/unit; sale amount; profit; customer (cash/credit); expenses; notes. Distinct turquoise header row, clear borders, white/light alternating body rows, readable bold Arabic text and consistent row heights.
- Material cell and quantity/unit cell show selection affordances. Selected material cell may be highlighted. Quantity/unit can expose unit-choice affordance.
- Beneath the ledger, a material-selection/search panel on the right: barcode scan action, name search field, selectable materials list with small product icons.
- Quantity/unit panel in the center: item quantity with +/- controls and unit selection buttons (e.g. piece, carton, gram, milliliter; unit options must reflect the selected product's configured units rather than hard-coded sample values).
- Sale-price panel on the left: currency selector (e.g. Syrian pound/USD), price field, confirm/cancel actions.
- Summary strip below input panels: totals for sales, profits, expenses, and operation count, with currency-aware values and separators.
- Large "إضافة سطر" action near bottom left, and a floating calculator shortcut near bottom right. Retain the app's approved home/back navigation affordances.
- Light palette in the screenshot: teal/green header and primary controls; icy light-blue/lavender-gray background; white panels and cells; mint summary strip; strong readable contrast. Apply the approved navy/turquoise equivalent in dark mode.
- Screenshot is a visual acceptance benchmark: before APK release, inspect actual rendered screenshots and compare these specific components, column ordering, hierarchy, sizing, RTL, spacing, and responsive/scroll behavior. Passing automated tests is not visual acceptance.

This reference supersedes the earlier illustrative description in section 15 where the details differ. Functional requirements in other approved sections remain in force.


## 17. Accepted merged daily-sales ledger + entry design — 2026-11-29

User approved combining the two reference screenshots into one integrated Daily Sales screen. This combined design is the accepted visual/interaction target, superseding choosing either screenshot alone.

- Base screen structure follows the second screenshot: top branded header with daily-sales title, date/search/report/new-sale controls; ledger of recorded transactions; row edit/delete actions; totals; print/share actions; and consistent bottom navigation shortcuts.
- Preserve ledger columns and data requirements from approved references (RTL sequence, item, quantity/unit, sale price, profit, customer/debt, expenses, notes as appropriate, with edit/delete actions); use horizontal scrolling or responsive layout on narrow phone screens rather than omit columns.
- Integrate the first screenshot's entry workflow into the same screen: material search/barcode and selectable item list; quantity +/- and product-specific units; currency and manually entered sale price; confirm/cancel; then add/commit the sale as a ledger row. This entry panel may be a contextual area or compact sheet, but must remain accessible from the main ledger without a separate duplicate-entry screen.
- Avoid duplicating the same sale in multiple places: the entry flow writes to the ledger and links inventory/accounting as specified elsewhere in the project.
- Summary strip separates sales, profits, expenses, and transaction count, respecting currencies.
- Floating calculator shortcut; print/share/report affordances; home/back navigation.
- Light mode: approved icy-blue/light background, white ledger cells/cards, teal/turquoise controls, mint summary strip; dark mode: navy with turquoise accents. No yellow/orange or older mint/rose theme options.
- Visual acceptance: before APK delivery, compare actual screenshots against this combined target on the intended phone viewport. Confirm the ledger remains visibly a table, entry controls are usable, header and totals fit, RTL ordering is correct, and navigation/action buttons work. Automated test success is necessary but not sufficient.

This combined reference is approved by the user as the definitive design target for the Daily Sales screen.


## 18. Approved complete Daily Sales screen design (user-approved image) — 2026-11-29

The user explicitly approved the latest combined preview image as the visual and functional design target for Daily Sales. The target is a complete screen and workflow, not merely general styling.

### Screen structure and visual hierarchy
- Arabic RTL screen with a teal/blue header: back navigation, date/calendar and weekday, Daily Sales title and cart icon, Good Girl brand mark, home, and menu.
- Action row: prominent New Sale button; Daily Report action; search by item name or code; date selector. Buttons and fields should be clearly differentiated and sized for touch.
- Main ledger: visible spreadsheet-like grid with RTL item sequence, item name, quantity, sale price, profit, customer/debt status, expenses, notes, and row actions. Use clear column headings, borders, row alignment, legible type and restrained alternating light row backgrounds. Row edit and delete controls are visible; deletion asks for confirmation.
- Recorded sales are displayed in the table. New sales entered below/within the same screen become ledger rows; do not create a separate duplicate record or double-entry workflow.
- Entry workspace integrated with ledger: searchable/selectable item list with barcode action; quantity control with plus/minus; product-configured unit choices (not generic fixed units); manual sale-price field; currency choice for Syrian pound or USD as supported; confirm/cancel. Validate fields and give visible feedback. Confirmation should commit the sale once, with links to inventory, customer/supplier accounting as applicable, and reports.
- Summary area: currency-aware total sales, profit, expenses, and operation count; do not silently combine different currencies without conversion/labeling. Include invoice print and report share actions in their designated area.
- Bottom navigation for home, settings, reports, accounts, purchases, inventory, and daily sales, with current section highlighted; floating calculator shortcut; prominent Add Line action where shown in reference.
- Colors: light background icy/light blue, white table/cards, teal/turquoise header and primary controls, mint summary strip; dark mode navy/blue surfaces with turquoise accents. Avoid yellow/orange and deprecated mint/rose palettes.

### Complete implementation and visual acceptance (not styling-only)
- Implement and verify functional behavior of date selection, search, daily report, add sale, item/unit/quantity/price/currency entry, commit/cancel, editing, deletion confirmation, totals, print/share, calculator, and navigation. Confirm persistence and offline behavior where applicable, and verify correct inventory/accounting/report linkage without duplicate transactions.
- Preserve existing core accounting data/business logic and avoid breaking related screens.
- Before release, capture real screenshots at a phone viewport and compare against the user-approved preview: header and actions, RTL table and column layout, entry workspace, summaries, navigation, touch-targets, overflow/scroll, contrast and spacing. Fix material visual mismatches and retest.
- Acceptance requires both automated tests and visual review. Passing CI or building an APK alone does not count as design acceptance. No APK should be presented as matching this target until the actual screen has been inspected.

This section is approved by the user and is the definitive complete-screen target for Daily Sales, together with section 17's combined ledger/entry workflow and the earlier detailed accounting requirements.


## 19. Official ten-stage execution roadmap and live progress — 2026-11-29

This roadmap was explicitly approved by the user on 2026-11-29. Execute the stages in order. Keep this section current after each material change or test. Do not mark work complete merely because source code exists; completion requires the evidence listed below and a truthful distinction between implementation, tests, and visual/device acceptance.

### Status definitions

- **منجز ومتحقق ومختبر:** implementation and the required validation passed with recorded evidence.
- **منجز غير مختبر:** implementation is present but validation is incomplete.
- **قيد الإنجاز:** implementation or investigation is actively underway.
- **قيد الاختبار:** the candidate change is waiting for or undergoing validation.
- **غير منجز / لم تبدأ مراجعته:** not yet completed in this roadmap. This does not imply the repository contains no earlier implementation; existing code must be audited before adding or replacing it.

### Roadmap status

| # | Stage | Current status | Required scope |
|---|---|---|---|
| 1 | Fix Android instrumentation failures and stabilize CI | **منجز ومتحقق ومختبر** | Fix the two focused Compose UI regressions; pass focused and complete Android instrumentation tests, unit tests, Room schema generation, and debug APK build/upload. |
| 2 | Complete and visually accept the Daily Sales ledger | **قيد الإنجاز** | Compare actual emulator screenshots against the definitive approved integrated screen in sections 17–18; audit the table, columns, editing, entry workflow, summary, navigation, persistence and accounting integration; fix any mismatches and retest. |
| 3 | Audit the complete sales, purchases and inventory cycle | لم تبدأ المراجعة الشاملة | Verify item units/conversions, costs, invoices, stock movements, returns/corrections where supported, and historical cost/profit behavior end-to-end. Reuse existing business logic. |
| 4 | Audit customers, suppliers, balances and cashbox | لم تبدأ المراجعة الشاملة | Verify statements, opening balances, collections, payments, currency restrictions, cash movement and no duplicate postings. |
| 5 | Complete currency and exchange-rate correction policy | لم تبدأ المراجعة الشاملة | Audit rate history, editing/archiving/corrections, which historical snapshots may be corrected, preservation of source amounts, and transparent currency treatment in reports. |
| 6 | Audit general accounting and period closing | لم تبدأ المراجعة الشاملة | Verify double-entry posting, chart of accounts, journal, reversals, trial balance, account ledger, closing/reopening controls and audit trail. |
| 7 | Reconcile financial reports with source operations | لم تبدأ المراجعة الشاملة | Reconcile sales, costs, expenses, cash, debts, profit/loss and financial statements by currency against the underlying records. |
| 8 | Audit backup, restore, PDF and printing | لم تبدأ المراجعة الشاملة | Test encrypted backup/restore, older backup handling, restart-cycle recovery, invoice/report PDFs, barcode labels, and printing limitations or supported output. |
| 9 | Audit all screens, navigation and visual consistency | لم تبدأ المراجعة الشاملة | Check the approved light/dark palettes, Arabic RTL, Western digits, back/home access, calculator placement, touch targets, overflow and consistent controls across all screens. |
| 10 | Full acceptance and unified APK | لم تبدأ | Complete regression and acceptance matrix, inspect real screenshots, verify a restorable backup, build the intended release package and verify signing before calling it a release. |

### Stage 1 — completed evidence

- Development branch: `fix/daily-sales-party-touch-ui-20261129`.
- Fix commit: `ea8779127637f3d3a0f8df153ba75d3f75f84940` — `fix: keep scrollable pages clear of bottom navigation`.
- Root cause confirmed from the prior failed UI report: the scrollable active-page container extended to y=1710 px while the bottom navigation began at y=1647 px. The daily-sales review button occupied y=1605–1710 px, so its real touch center was within the navigation overlay. The supplier-statement flow also ended up on the daily-sales page instead of opening the statement. The fix increased the reserved bottom space from 80dp to 112dp; it did not weaken or bypass the tests.
- GitHub Actions run `#606` / ID `46306581003` completed with conclusion **success** on commit `ea8779127637f3d3a0f8df153ba75d3f75f84940`.
- Unit tests: **252 passed, 0 failures, 0 errors, 0 skipped**, across 45 XML test suites.
- Android instrumentation: the complete suite reported **93 tests, 0 failures, 0 errors, 0 skipped**. The two focused UI regressions were also run separately and each passed: `DailySalesReviewConfirmationTest.dailySalesPostingRequiresReviewConfirmation` and `PartyStatementPaymentUiTest.supplierStatementOffersOnlyOutstandingCurrencyAndRecordsPayment`.
- Legacy/current Room schema generation and upload succeeded.
- Debug APK build and artifact upload succeeded. The downloaded APK archive was checked and the APK passed ZIP integrity validation. APK SHA-256: `32545ba8403ddb33d17f2d4e841f4af7d8d9087bb8bf8eccfdef94989c0ad556`. This is a **Debug APK**, not a signed production release and not yet a user-device acceptance result.
- Real emulator screenshot artifact contains two 1080×1920 PNG files. They are pixel-identical, and the captured ledger contains a test sale created by the review-confirmation test. Therefore these files are technical evidence that screenshot capture ran, not clean distinct visual-acceptance screenshots. Correct the screenshot fixture/isolation and capture distinct useful views during Stage 2.
- `main` was not modified or merged.

### Stage 2 — active work notes

Use the real Stage 1 emulator capture as an initial inspection only, not as approval. The capture confirms an Arabic RTL daily-sales header, icy-blue surface, turquoise controls, white ledger body, and a horizontally scrollable table. It does **not** establish visual acceptance: the initial viewport shows only part of the nine-column table, the screen/ledger captures are identical, and test data is visible. Compare against the definitive approved integrated design in sections 17–18 and verify the full entry workflow, totals and interactions before completion.

Do not move to Stage 3 until the Stage 2 acceptance criteria and tests are recorded as passed. Keep `main` untouched unless the user explicitly approves a merge.


#### Stage 2 — emulator audit findings (2026-11-29)

- The latest successful documentation-only validation run is #607 (`46307713565`), on the same source tree as the fully verified Stage 1 fix. It passed the full Android suite and built/uploaded its Debug APK.
- Inspection of the 1080×1920 emulator capture found the top toolbar in the opposite RTL order from the approved reference, the date chooser outside the header, an extra full-invoice shortcut duplicating the menu action, and a helper line that consumes vertical space.
- The posted ledger is implemented as a real horizontally scrollable table with serial, item, quantity/unit, sale, profit, customer/balance, expenses, notes and an action cell. The content width is 1040dp; a phone viewport shows only part of it until the user swipes horizontally.
- The row action for a **posted** invoice currently opens details only. Pending draft rows can be edited or deleted. Do not add destructive direct deletion for posted invoices: current payment history does not retain a reliable invoice-to-subsequent-payment relation, and automated journal entries cannot use the manual journal reversal path. A balanced invoice-specific correction/void workflow and payment linkage are still required before safe edit/cancel actions can be enabled.
- The current daily-sale flow locks the invoice currency to the product's `priceCurrencyCode`; `InvoiceRepository.postInvoice` rejects a line whose product currency differs from the invoice currency. This is a documented gap against the approved per-sale currency choice and must be reconciled with the currency/exchange-rate policy in Stage 5 before declaring the integrated flow fully accepted.
- The #606 and #607 emulator artifacts each contained two identical 1080×1920 screenshots. The capture test had only requested vertical scrolling to an already-visible table header. The review-confirmation test also left its posted test invoice in the shared instrumentation database, so the screenshot showed test data from a previous test.
- Current Stage 2 batch is focused on correcting the RTL toolbar/date placement, compacting duplicated navigation copy, isolating screenshot test data, and capturing three distinct emulator views (initial screen, horizontally scrolled ledger, and entry workspace). The visual acceptance gate remains open until those new captures are inspected and compared with sections 17–18 of this document.


#### Stage 2 — correction from CI #608 (2026-11-29)

- Workflow #608 failed in the full Android instrumentation suite: 92 of 93 tests passed; the sole failure was `DailySalesScreenScreenshotTest.captureDailySalesScreenLedgerAndEntryWorkspaceForVisualReview`.
- Evidence: both focused regression classes passed (daily-sales review 1/1; supplier statement payment 1/1). The new RTL header position assertions also passed. The screenshot test failed because the image after a horizontal swipe was byte-for-byte identical to the initial screen.
- Root cause: the Compose test tag was attached inside the `horizontalScroll` modifier, so its semantics/touch bounds described the wide child content rather than the clipped viewport visible on the phone. The test gesture was therefore not issued against the actual visible scroll viewport.
- Correction now moved the tag outside the horizontal-scroll modifier and added a viewport-bound assertion before swiping. The test still requires genuinely distinct screenshot pixels; no assertion was removed or weakened.
- Unit tests in #608: 252 passed, 0 failures/errors/skips. Room schema generation/upload succeeded. APK build was correctly skipped after the Android test failure.
- Stage 2 remains **قيد الاختبار** pending a clean run with all 93 Android tests passing, three valid distinct PNG screenshots, and inspection of those screenshots.

#### Stage 2 — actual-device acceptance feedback and credit-account regression (2026-11-29)

The following results were reported by the user after installing and testing the app on an Android phone. They are user-device acceptance evidence for the exercised flows, not a claim that every edge case is covered:

- **Backup and restore:** creating a backup and restoring it both succeeded.
- **Sales posting:** creating and posting sales succeeded; inventory movements and reports updated from the posted sales as expected.
- **Credit sale from Daily Sales:** the sale row was added and posted, but the amount was **not reflected in the customer's account**. This is a confirmed user-reported functional defect and remains open; do not mark customer credit accounting accepted.
- **Sale price editing:** succeeded.
- **Settings and appearance:** light/dark theme switching succeeded; palette changes (pink, mint, blue) succeeded; font-size changes succeeded.

Additional verification and regression coverage:

- CI #611 (46313102016) completed successfully on commit 2c197c36d95ab79480f40926826a9e09ecdc36d3: unit tests, all 95 Android instrumentation tests, Debug APK build and artifact upload passed. This predates the new credit-account regression coverage and does not override the user's reported defect.
- Source inspection found the expected data path in place: a daily-sale draft line carries customerId; posting passes it to the invoice; an unpaid posted sale is expected to create a RECEIVABLE ledger entry for the same party; customer statements calculate that entry as an amount owed to the shop. The existing tests did not cover this complete Daily Sales credit path.
- Added creditSaleFromDailySalesDraftIsAddedToSelectedCustomerStatement to DailySalesDraftRepositoryIntegrationTest. It saves a customer-linked draft, posts it, and asserts invoice party ID, receivable ledger linkage, and the resulting customer balance.
- Added test tags for the customer picker, paid amount, add-row action and horizontal entry-table viewport, plus DailySalesCreditPostingUiTest to exercise the complete UI path: choose a product, set received amount to zero, choose a customer, add the row, confirm posting, and verify the customer receivable.
- The latest development commit for this coverage is eb47d8bfdece7e46afd0505e0873e9ba851a3d5e. CI #616 (46316865627) is the validating run for that commit; its status at the time of this note is **in progress**, so the new regression has not yet been declared passing.
- Continue on this development branch only. Keep the customer's credit-account issue open until the UI regression passes and the real cause is identified/fixed, then verify the corrected APK. main remains untouched.
