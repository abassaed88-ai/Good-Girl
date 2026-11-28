package com.goodgirl.accounting.data

import com.goodgirl.accounting.data.local.LedgerEntryEntity

/**
 * Keeps statement balances non-negative for same-timestamp invoice/payment pairs:
 * increases are applied before reductions, then IDs provide stable ordering.
 */
object PartyStatementRules {
    fun orderEntries(entries: List<LedgerEntryEntity>): List<LedgerEntryEntity> =
        entries.sortedWith(
            compareBy<LedgerEntryEntity> { it.occurredAt }
                .thenBy { entry ->
                    if (entry.entryType == "RECEIVABLE" || entry.entryType == "PAYABLE") 0 else 1
                }
                .thenBy { it.id }
        )
}
