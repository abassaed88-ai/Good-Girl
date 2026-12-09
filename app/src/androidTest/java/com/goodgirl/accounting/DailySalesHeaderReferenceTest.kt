package com.goodgirl.accounting

import android.view.KeyEvent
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
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesHeaderReferenceTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dailySalesOpensInLandscapeWithAllThreeReferenceInputPanels() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.activity.resources.configuration.orientation ==
                android.content.res.Configuration.ORIENTATION_LANDSCAPE
        }
        composeRule.onNodeWithTag("daily-sales-reference-input-panels")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-reference-item-panel").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-reference-quantity-panel").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-reference-price-panel").assertIsDisplayed()
    }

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
        composeRule.onNodeWithTag("daily-sales-selected-date")
            .performScrollTo()
            .assertIsDisplayed()
        val backX = composeRule.onNodeWithTag("daily-sales-back").fetchSemanticsNode().boundsInRoot.center.x
        val dateX = composeRule.onNodeWithTag("daily-sales-selected-date").fetchSemanticsNode().boundsInRoot.center.x
        val titleX = composeRule.onNodeWithTag("daily-sales-header-title").fetchSemanticsNode().boundsInRoot.center.x
        val homeX = composeRule.onNodeWithTag("daily-sales-home").fetchSemanticsNode().boundsInRoot.center.x
        val menuX = composeRule.onNodeWithTag("daily-sales-menu").fetchSemanticsNode().boundsInRoot.center.x
        assertTrue("Back control should be at the far left of the RTL header", backX < dateX)
        assertTrue("Date should sit between back control and centered title", dateX < titleX)
        assertTrue("Title should sit left of the home control", titleX < homeX)
        assertTrue("Home control should sit left of the menu on the right", homeX < menuX)
    }

    @Test
    fun dailySalesIntegratedActionsShowSearchAndDailyReport() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-actions")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("daily-sales-new-sale").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-posted-search").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-report").performClick()
        composeRule.onNodeWithText("تقرير المبيعات اليومية").assertIsDisplayed()
        composeRule.onNodeWithText("إغلاق").performClick()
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
            "Settings action should be present in the expanded sales menu",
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
            confirmation.fetchSemanticsNodes()
            composeRule.onNodeWithText("مغادرة دون حفظ").performClick()
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Good Girl")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Good Girl").assertIsDisplayed()
    }
    @Test
    fun emptyDailySalesResultsKeepTheApprovedTableHeaderVisible() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("daily-sales-posted-search")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daily-sales-posted-search")
            .performTextInput("NO_MATCHING_DAILY_SALES_983245")
        // Dismiss the IME so it does not cover the ledger header during assertions.
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("daily-sales-table-header")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-empty-message")
            .performScrollTo()
            .assertIsDisplayed()
        val noSalesForDay = composeRule.onAllNodesWithText("لا توجد مبيعات مرحلة في هذا اليوم.")
            .fetchSemanticsNodes().isNotEmpty()
        val noSearchMatches = composeRule.onAllNodesWithText("لا توجد نتائج تطابق البحث.")
            .fetchSemanticsNodes().isNotEmpty()
        assertTrue("The empty ledger should explain why it has no rows", noSalesForDay || noSearchMatches)
    }

}
