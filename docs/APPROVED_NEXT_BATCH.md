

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
