package com.goodgirl.accounting.data

import com.goodgirl.accounting.data.local.LedgerEntryEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class PartyStatementRulesTest {
    @Test
    fun ordersInvoiceBeforePaymentWhenTimestampsMatch() {
        val payment = LedgerEntryEntity(
            "a-payment", "party-1", "PAYABLE_PAYMENT", "50", "SYP", "1",
            "SUPPLIER_PAYMENT", "payment-1", 1000L, "دفعة"
        )
        val invoice = LedgerEntryEntity(
            "z-invoice", "party-1", "PAYABLE", "50", "SYP", "1",
            "PURCHASE_INVOICE", "invoice-1", 1000L, "فاتورة"
        )

        val ordered = PartyStatementRules.orderEntries(listOf(payment, invoice))

        assertEquals(listOf("PAYABLE", "PAYABLE_PAYMENT"), ordered.map { it.entryType })
        assertEquals(listOf("z-invoice", "a-payment"), ordered.map { it.id })
    }
}
