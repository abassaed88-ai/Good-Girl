# Period Closing: Allow Zero-Result Periods

**Issue:** #4  
**Base:** `fix/daily-sales-party-touch-ui-20261129`  
**Branch:** `fix/period-close-zero-result-20261201`

## Diagnosis
`PeriodClosingRules.build()` currently rejects an empty closing-line list with `require(closing.isNotEmpty())`. This prevents preview generation for a period with no revenue/expense balances. The screen's action is enabled only when `preview != null`, so the button remains disabled.

## Approved implementation scope
- Allow a zero-net period to generate a valid close draft without synthetic debit/credit transfer lines.
- Keep journal validation and balanced-entry checks for included entries, and preserve currency/account/date/overlap validation.
- Display a clear zero-result preview and allow confirmation when all checks pass.
- Persist an auditable closing record for the zero-result period, with no invented monetary transfer.
- Add unit coverage for zero result and relevant edge cases; add Android integration coverage.
- Verify profit, loss, zero result, overlap protection, and reversal/reopening.

## Acceptance criteria
1. Preview generation succeeds for a valid period with no revenue/expense balances and net result zero.
2. Review/execute action is enabled for valid zero-result previews.
3. A confirmed zero-result close is recorded and remains auditable/reopenable without a fictitious amount transfer.
4. Existing validations remain in place.
5. Unit and Android integration tests pass.

No changes to `main`, and no merge without explicit user approval.
