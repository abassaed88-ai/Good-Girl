package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PeriodClosingScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun zeroResultPeriodCanBeReviewedAndConfirmationCanBeCancelledSafely() {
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
        composeRule.onNodeWithTag("period-close-scroll-container")
            .performTouchInput { repeat(4) { swipeUp() } }
        composeRule.onNodeWithTag("period-close-review")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        composeRule.onNodeWithText("تأكيد إغلاق الفترة").assertIsDisplayed()
        composeRule.onNodeWithText("إلغاء").performClick()
        composeRule.onNodeWithTag("period-close-review").assertIsEnabled()
    }
    @Test
    fun confirmedZeroResultPeriodIsPersistedAndCanBeReopenedFromTheScreen() {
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
        composeRule.onNodeWithTag("period-close-scroll-container")
            .performTouchInput { repeat(4) { swipeUp() } }
        composeRule.onNodeWithTag("period-close-review")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        composeRule.onNodeWithTag("period-close-confirm")
            .assertIsDisplayed()
            .performClick()

        composeRule.waitUntil(15_000) {
            runCatching {
                composeRule.onNodeWithText(
                    "تم إغلاق الفترة وترحيل قيد الإغلاق إلى دفتر اليومية بنجاح."
                ).assertIsDisplayed()
            }.isSuccess
        }
        composeRule.onNodeWithText("قيد الإقفال:", substring = true)
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithText("إعادة فتح")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithTag("period-close-reopen-reason")
            .performTextInput("اختبار واجهة إعادة فتح الفترة")
        composeRule.onNodeWithTag("period-close-reopen-confirm")
            .assertIsEnabled()
            .performClick()

        composeRule.waitUntil(15_000) {
            runCatching {
                composeRule.onNodeWithText(
                    "تمت إعادة فتح الفترة بقيد عكسي موثق، وبقي قيد الإقفال الأصلي محفوظاً."
                ).assertIsDisplayed()
            }.isSuccess
        }
    }

}
