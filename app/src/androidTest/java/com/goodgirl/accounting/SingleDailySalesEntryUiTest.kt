package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SingleDailySalesEntryUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun salesInvoiceSectionIsHistoryOnlyAndDoesNotOfferSecondSaleEntryForm() {
        composeRule.onNodeWithTag("dashboard-sales")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("invoice-history-title")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("سجل فواتير البيع").assertIsDisplayed()
        composeRule.onNodeWithTag("invoice-history-title").assertIsDisplayed()
        assert(
            composeRule.onAllNodesWithText("إضافة مادة إلى الفاتورة")
                .fetchSemanticsNodes().isEmpty()
        ) { "Sales invoice history must not expose a second sale-entry form." }
        assert(
            composeRule.onAllNodesWithText("حفظ وترحيل الفاتورة")
                .fetchSemanticsNodes().isEmpty()
        ) { "Sale posting must remain available only from the daily-sales screen." }
    }

    @Test
    fun purchaseInvoiceSectionKeepsItsEntryForm() {
        composeRule.onNodeWithTag("dashboard-purchases")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("فاتورة شراء جديدة")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("فاتورة شراء جديدة").assertIsDisplayed()
        composeRule.onNodeWithText("إضافة مادة إلى الفاتورة")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
