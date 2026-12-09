package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.PeriodClosingRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import kotlinx.coroutines.runBlocking
import java.util.UUID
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
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val repository = PeriodClosingRepository(database)
        val existingEntryIds = runBlocking {
            database.journalEntryDao().getAll().map { it.id }.toSet()
        }
        var createdClosure: com.goodgirl.accounting.data.ActivePeriodClosure? = null

        try {
            openZeroResultPeriodReview()
            composeRule.onNodeWithTag("period-close-confirm").performClick()

            // Verify the durable accounting result directly. A message can be present
            // in Compose semantics while being outside the scroll viewport.
            composeRule.waitUntil(25_000) {
                runBlocking {
                    PeriodClosingRepository.activeClosures(database.journalEntryDao().getAll())
                        .any { it.closingEntry.id !in existingEntryIds }
                }
            }
            val foundClosure = runBlocking {
                PeriodClosingRepository.activeClosures(database.journalEntryDao().getAll())
                    .first { it.closingEntry.id !in existingEntryIds }
            }
            createdClosure = foundClosure

            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("period-close-message")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("period-close-message")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithText(
                "تم إغلاق الفترة وترحيل قيد الإغلاق إلى دفتر اليومية بنجاح."
            ).performScrollTo().assertIsDisplayed()

            composeRule.onNodeWithText("قيد الإقفال:", substring = true)
                .performScrollTo()
                .assertIsDisplayed()
        } finally {
            // Keep the emulator database clean without deleting the immutable close:
            // reopen through the supported, auditable reversal path.
            createdClosure?.let { closure ->
                runBlocking {
                    require(closure.periodEndInclusive < Long.MAX_VALUE) {
                        "تعذر تنظيف اختبار الإغلاق: نهاية الفترة خارج النطاق المدعوم"
                    }
                    repository.reopenPeriod(
                        closingEntryId = closure.closingEntry.id,
                        reversalJournalNumber = "TEST-REOPEN-${UUID.randomUUID().toString().take(12)}",
                        occurredAt = maxOf(System.currentTimeMillis(), closure.periodEndInclusive + 1L),
                        reason = "تنظيف بيانات اختبار واجهة إغلاق الفترة"
                    )
                }
            }
        }
    }
}
