package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesNavigationCalculatorTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun openDailySales() {
        composeRule.onNodeWithText("المبيعات اليومية")
            .performScrollTo()
            .performClick()
        composeRule.waitUntil(10_000) {
            composeRule.activity.resources.configuration.orientation ==
                android.content.res.Configuration.ORIENTATION_LANDSCAPE
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationIsVisibleAndBackReturnsToDashboard() {
        openDailySales()
        composeRule.onNodeWithTag("app-bottom-navigation").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-back").performClick()
        val leaveWithoutSaving = composeRule.onAllNodesWithText("مغادرة دون حفظ")
        if (leaveWithoutSaving.fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("مغادرة دون حفظ").performClick()
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Good Girl").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Good Girl").assertIsDisplayed()
    }

    @Test
    fun floatingCalculatorPerformsBasicArithmetic() {
        openDailySales()
        composeRule.onNodeWithTag("calculator-fab")
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithText("الحاسبة السريعة").assertIsDisplayed()

        composeRule.onNodeWithTag("calculator-key-9").performClick()
        composeRule.onNodeWithTag("calculator-key-+").performClick()
        composeRule.onNodeWithTag("calculator-key-3").performClick()
        composeRule.onNodeWithTag("calculator-key-=").performClick()

        composeRule.onNodeWithText("12").assertIsDisplayed()
        composeRule.onNodeWithText("إغلاق").performClick()
    }

    @Test
    fun dailyReportOffersPdfSaveAndShareAction() {
        openDailySales()
        composeRule.onNodeWithTag("daily-sales-report")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("تقرير المبيعات اليومية").assertIsDisplayed()
        composeRule.onNodeWithTag("daily-sales-report-pdf").assertIsDisplayed()
        composeRule.onNodeWithText("حفظ ومشاركة PDF").assertIsDisplayed()
        composeRule.onNodeWithText("إغلاق").performClick()
    }
}
