package com.goodgirl.accounting

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PeriodClosingScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun openZeroResultPeriodReview() {
        composeRule.onNodeWithText("المحاسبة العامة")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000) {
            runCatching {
                composeRule.onNodeWithText("إغلاق الفترة المحاسبية").assertIsDisplayed()
            }.isSuccess
        }
        composeRule.onNodeWithText("إغلاق الفترة المحاسبية")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(15_000) {
            runCatching {
                composeRule.onNodeWithTag("period-close-review").assertIsEnabled()
            }.isSuccess
        }
        composeRule.onNodeWithTag("period-close-review")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        composeRule.onNodeWithText("تأكيد إغلاق الفترة").assertIsDisplayed()
    }

    @Test
    fun zeroResultPeriodCanBeReviewedAndConfirmationCanBeCancelledSafely() {
        openZeroResultPeriodReview()

        composeRule.onNodeWithText("إلغاء").performClick()
        composeRule.onNodeWithTag("period-close-review").assertIsEnabled()
    }

    @Test
    fun confirmingZeroResultPeriodCreatesAndDisplaysAnActiveClosure() {
        openZeroResultPeriodReview()

        composeRule.onNodeWithTag("period-close-confirm").performClick()

        composeRule.waitUntil(15_000) {
            runCatching {
                composeRule.onNodeWithText(
                    "تم إغلاق الفترة وترحيل قيد الإغلاق إلى دفتر اليومية بنجاح."
                ).assertExists()
            }.isSuccess
        }
        composeRule.onNodeWithText(
            "تم إغلاق الفترة وترحيل قيد الإغلاق إلى دفتر اليومية بنجاح."
        ).assertIsDisplayed()

        composeRule.waitUntil(10_000) {
            runCatching {
                composeRule.onNodeWithText("قيد الإقفال:", substring = true).assertExists()
            }.isSuccess
        }
        composeRule.onNodeWithText("قيد الإقفال:", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
    }
}
