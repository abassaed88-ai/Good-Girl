package com.goodgirl.accounting.data

import com.goodgirl.accounting.data.local.LedgerEntryEntity
import com.goodgirl.accounting.data.local.PartyEntity
import org.junit.Assert.assertTrue
import org.junit.Test

class PartyStatementPdfExporterTest {
    @Test
    fun customerStatementShowsMovementAndRunningBalanceWithoutCurrencyMixing() {
        val party = PartyEntity("p1", "عميل تجريبي", "CUSTOMER", phone = "0990000000", createdAt = 500L)
        val entries = listOf(
            LedgerEntryEntity("e1", "p1", "RECEIVABLE", "100", "SYP", "1", "INVOICE", "i1", 1000L, "فاتورة"),
            LedgerEntryEntity("e2", "p1", "RECEIVABLE_PAYMENT", "25", "SYP", "1", "PAYMENT", "x1", 2000L, "دفعة"),
            LedgerEntryEntity("e3", "p1", "RECEIVABLE", "10", "USD", "15000", "INVOICE", "i2", 3000L, "")
        )
        val content = PartyStatementPdfExporter.buildContent(party, entries, 4000L)
        assertTrue(content.contains("عميل تجريبي"))
        assertTrue(content.contains("100 SYP"))
        assertTrue(content.contains("75 SYP"))
        assertTrue(content.contains("10 USD"))
        assertTrue(content.contains("لا تُعرض") .not())
        assertTrue(content.contains("دون تحويل أو جمع تلقائي"))
    }

    @Test
    fun supplierStatementShowsSeparateCurrencyBalancesAndAllocationNotes() {
        val party = PartyEntity("p3", "مورد تجريبي", "SUPPLIER", createdAt = 500L)
        val entries = listOf(
            LedgerEntryEntity("a", "p3", "PAYABLE", "200", "SYP", "1", "PURCHASE_INVOICE", "p1", 1000L, "فاتورة شراء 001"),
            LedgerEntryEntity("b", "p3", "PAYABLE_PAYMENT", "50", "SYP", "1", "SUPPLIER_PAYMENT", "pay-1", 2000L, "دفعة للمورد\nتوزيع الدفعة على الفواتير: 001: 50 SYP"),
            LedgerEntryEntity("c", "p3", "PAYABLE", "20", "USD", "15250", "PURCHASE_INVOICE", "p2", 3000L, "فاتورة شراء 002"),
            LedgerEntryEntity("d", "p3", "PAYABLE_PAYMENT", "5", "USD", "15250", "SUPPLIER_PAYMENT", "pay-2", 4000L, "دفعة جزئية")
        )
        val content = PartyStatementPdfExporter.buildContent(party, entries, 5000L)

        assertTrue(content.contains("150 SYP"))
        assertTrue(content.contains("15 USD"))
        assertTrue(content.contains("توزيع الدفعة على الفواتير"))
        assertTrue(content.contains("الرصيد بعد الحركة: 150 SYP"))
        assertTrue(content.contains("الرصيد بعد الحركة: 15 USD"))
    }

    @Test
    fun supplierStatementOrdersInvoiceBeforeSameTimestampPayment() {
        val party = PartyEntity("same-time", "مورد تزامن", "SUPPLIER", createdAt = 500L)
        val entries = listOf(
            LedgerEntryEntity(
                "a-payment", "same-time", "PAYABLE_PAYMENT", "50", "SYP", "1",
                "SUPPLIER_PAYMENT", "pay-1", 1000L, "دفعة"
            ),
            LedgerEntryEntity(
                "z-invoice", "same-time", "PAYABLE", "50", "SYP", "1",
                "PURCHASE_INVOICE", "invoice-1", 1000L, "فاتورة شراء"
            )
        )

        val content = PartyStatementPdfExporter.buildContent(party, entries, 2000L)

        val paymentRowIndex = content.indexOf("دفعة مورد / تخفيض المستحق")
        val invoiceRowIndex = content.indexOf("فاتورة شراء / زيادة مستحق")
        assertTrue(paymentRowIndex >= 0)
        assertTrue(invoiceRowIndex >= 0)
        assertTrue(paymentRowIndex < content.indexOf("الرصيد بعد الحركة: 0 SYP", paymentRowIndex))
        assertTrue(invoiceRowIndex < content.indexOf("الرصيد بعد الحركة: 50 SYP", invoiceRowIndex))
    }

    @Test
    fun emptySupplierStatementHasHelpfulMessage() {
        val party = PartyEntity("p2", "مورد تجريبي", "SUPPLIER", createdAt = 500L)
        val content = PartyStatementPdfExporter.buildContent(party, emptyList(), 4000L)
        assertTrue(content.contains("مورد تجريبي"))
        assertTrue(content.contains("لا توجد حركات مالية"))
    }
}
