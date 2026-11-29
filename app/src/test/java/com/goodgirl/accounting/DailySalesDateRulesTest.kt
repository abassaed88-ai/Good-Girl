package com.goodgirl.accounting

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailySalesDateRulesTest {

    @Test
    fun issuedAtUsesSelectedDateAndCurrentClockTime() {
        val selectedDate = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.NOVEMBER, 20, 0, 0, 0)
        }
        val currentClock = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.NOVEMBER, 25, 17, 43, 12)
            set(Calendar.MILLISECOND, 345)
        }

        val actual = Calendar.getInstance().apply {
            timeInMillis = dailySalesIssuedAt(
                selectedDayStartMillis = selectedDate.timeInMillis,
                currentTimeMillis = currentClock.timeInMillis
            )
        }

        assertEquals(2026, actual.get(Calendar.YEAR))
        assertEquals(Calendar.NOVEMBER, actual.get(Calendar.MONTH))
        assertEquals(20, actual.get(Calendar.DAY_OF_MONTH))
        assertEquals(17, actual.get(Calendar.HOUR_OF_DAY))
        assertEquals(43, actual.get(Calendar.MINUTE))
        assertEquals(12, actual.get(Calendar.SECOND))
        assertEquals(345, actual.get(Calendar.MILLISECOND))
    }

    @Test
    fun nextDayNavigationStopsAtToday() {
        assertTrue(canAdvanceDailySalesDay(100L, 200L))
        assertFalse(canAdvanceDailySalesDay(200L, 200L))
        assertFalse(canAdvanceDailySalesDay(300L, 200L))
    }
    @Test
    fun operationCountCountsUniqueInvoicesInsteadOfProductRows() {
        assertEquals(
            2,
            dailySalesOperationCount(listOf("INV-100", "INV-100", "INV-101", "INV-100"))
        )
    }

    @Test
    fun operationCountIgnoresBlankInvoiceIdentifiers() {
        assertEquals(
            2,
            dailySalesOperationCount(listOf("", "INV-100", " ", "INV-101"))
        )
    }

    @Test
    fun invoiceSummaryUsesFirstRowInFilteredResults() {
        assertEquals(
            setOf(0, 1),
            dailySalesInvoiceSummaryRowIndices(listOf("INV-100", "INV-200", "INV-100", "INV-200"))
        )
    }

    @Test
    fun invoiceSummarySkipsBlankInvoiceIdentifiers() {
        assertEquals(
            setOf(1, 3),
            dailySalesInvoiceSummaryRowIndices(listOf("", "INV-100", " ", "INV-200"))
        )
    }
}
