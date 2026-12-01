package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesHeaderReferenceTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dailySalesHeaderShowsApprovedNavigationAndDateControls() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-header")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-header-title").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-back").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-home").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-menu").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-toolbar-date")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun dailySalesHeaderMenuOpensSettingsAndFullInvoiceActions() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-menu")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daily-sales-menu").performClick()
        composeRule.onNodeWithText("فاتورة بيع متعددة المواد").assertIsDisplayed()
        assertTrue(
            "Settings menu item should be present",
            composeRule.onAllNodesWithText("الإعدادات").fetchSemanticsNodes().isNotEmpty()
        )
    }

    @Test
    fun dailySalesHomeIconReturnsToDashboard() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-home")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daily-sales-home")
            .performScrollTo()
            .performClick()

        // Navigation may be guarded by the unsaved-draft confirmation dialog.
        val confirmation = composeRule.onAllNodesWithText("مغادرة دون حفظ")
        if (confirmation.fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("مغادرة دون حفظ").performClick()
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Good Girl")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Good Girl").assertIsDisplayed()
    }

    @Test
    fun dailySalesToolbarShowsSearchReportDateAndNewSaleActions() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-ledger-search")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daily-sales-toolbar-date")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-ledger-search")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-today-report")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-new-sale")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithTag("daily-sales-new-sale").performClick()
        composeRule.onNodeWithTag("daily-sales-product-search").assertIsDisplayed()
    }

    @Test
    fun dailySalesBottomTabsAndFloatingCalculatorAreFunctional() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-bottom-navigation")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("daily-sales-bottom-navigation").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-calculator").performClick()
        composeRule.onNodeWithText("حاسبة سريعة").assertIsDisplayed()

        composeRule.onNodeWithTag("quick-calculator-first").performTextInput("12")
        composeRule.onNodeWithTag("quick-calculator-second").performTextInput("3")
        composeRule.onNodeWithTag("quick-calculator-evaluate").performClick()
        composeRule.onNodeWithText("النتيجة: 15").assertIsDisplayed()
        composeRule.onNodeWithText("إغلاق").performClick()
        composeRule.onNodeWithTag("daily-sales-bottom-navigation").assertIsDisplayed()
    }

    @Test
    fun dailySalesAddLineActionOpensProductSelection() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-add-line")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("daily-sales-add-line")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("daily-sales-product-search").assertIsDisplayed()
    }
}
