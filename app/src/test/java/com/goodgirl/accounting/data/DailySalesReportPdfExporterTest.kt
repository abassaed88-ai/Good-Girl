package com.goodgirl.accounting.data

import java.math.BigDecimal
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailySalesReportPdfExporterTest {
    @Test
    fun reportPdfIncludesArabicDailySummaryAndSeparateCurrencies() {
        val content = DailySalesReportPdfExporter.buildContent(
            dayLabel = "2026/11/29",
            weekdayLabel = "الأحد",
            operationCount = 2,
            salesTotals = mapOf("SYP" to BigDecimal("120000"), "USD" to BigDecimal("20")),
            profitTotals = mapOf("SYP" to BigDecimal("30000"), "USD" to BigDecimal("8")),
            expenseTotals = mapOf("SYP" to BigDecimal("5000")),
            rows = emptyList(),
            generatedAt = 0L
        )

        assertTrue(content.contains("تقرير دفتر المبيعات اليومي"))
        assertTrue(content.contains("2026/11/29"))
        assertTrue(content.contains("عدد العمليات: 2"))
        assertTrue(content.contains("120000 SYP | 20 USD"))
        assertTrue(content.contains("30000 SYP | 8 USD"))
        assertTrue(content.contains("5000 SYP"))
        assertTrue(content.contains("لا توجد مبيعات مسجلة"))
        assertTrue(content.contains("دون تحويل أو جمع تلقائي"))
    }

    @Test
    fun reportPdfIncludesSaleRowsAndOnlyProvidedInvoiceExpenseSummary() {
        val first = DailySalesReportPdfRow(
            invoiceNumber = "S-001",
            issuedAt = 0L,
            productName = "زيت عطري",
            productCode = "OIL-01",
            quantity = "2",
            unitName = "قطعة",
            netSales = BigDecimal("20"),
            profit = BigDecimal("8"),
            currencyCode = "USD",
            customerName = "عميل نقدي",
            remaining = "0",
            expenses = "3 USD",
            note = "بيع مباشر"
        )
        val second = first.copy(
            invoiceNumber = "S-001",
            productName = "بخاخ جسم",
            netSales = BigDecimal("10"),
            profit = BigDecimal("4"),
            expenses = "—",
            note = ""
        )

        val content = DailySalesReportPdfExporter.buildContent(
            dayLabel = "2026/11/29",
            weekdayLabel = "الأحد",
            operationCount = 1,
            salesTotals = mapOf("USD" to BigDecimal("30")),
            profitTotals = mapOf("USD" to BigDecimal("12")),
            expenseTotals = mapOf("USD" to BigDecimal("3")),
            rows = listOf(first, second),
            generatedAt = 0L
        )

        assertTrue(content.contains("زيت عطري"))
        assertTrue(content.contains("بخاخ جسم"))
        assertTrue(content.contains("OIL-01"))
        assertTrue(content.contains("S-001"))
        assertTrue(content.contains("مصروفات الفاتورة: 3 USD"))
        assertFalse(content.contains("مصروفات الفاتورة: —"))
        assertTrue(content.contains("ملاحظات: بيع مباشر"))
    }
}
