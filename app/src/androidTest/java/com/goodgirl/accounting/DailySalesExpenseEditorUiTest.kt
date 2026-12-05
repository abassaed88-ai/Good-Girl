package com.goodgirl.accounting

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.DailySalesDraftRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.DailySalesDraftEntity
import com.goodgirl.accounting.data.local.DailySalesDraftLineEntity
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.data.local.ProductUnitEntity
import java.util.Calendar
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesExpenseEditorUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun expenseCanBeSavedToDraftBeforeSalePostingAndRestoredInEditor() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val repository = DailySalesDraftRepository(database)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12)
        val productId = "expense-ui-product-$suffix"
        val productName = "مادة اختبار مصروف المسودة $suffix"
        val lineId = UUID.randomUUID().toString()
        val invoiceNumber = DailySalesDraftRepository.invoiceNumberFor(lineId)
        val description = "مصروف توصيل اختبار $suffix"
        val amount = "7.5"
        val timestamp = System.currentTimeMillis()
        val todayStart = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        try {
            runBlocking {
                repository.clearDraft()
                database.productDao().insert(
                    ProductEntity(
                        id = productId,
                        sku = "EXPENSE-UI-$suffix",
                        name = productName,
                        baseUnit = "قطعة",
                        purchaseCost = "2",
                        salePrice = "5",
                        priceCurrencyCode = "SYP",
                        stockQuantity = "10",
                        createdAt = timestamp,
                        updatedAt = timestamp
                    )
                )
                database.productUnitDao().insert(
                    ProductUnitEntity(
                        id = "expense-ui-unit-$suffix",
                        productId = productId,
                        unitName = "قطعة",
                        baseFactor = "1",
                        isBaseUnit = true
                    )
                )
                repository.saveSnapshot(
                    DailySalesDraftEntity(selectedDay = todayStart, updatedAt = timestamp),
                    listOf(
                        DailySalesDraftLineEntity(
                            id = lineId,
                            lineOrder = 0,
                            productId = productId,
                            productNameSnapshot = productName,
                            quantity = "1",
                            unitName = "قطعة",
                            unitFactor = "1",
                            unitPrice = "5",
                            discount = "0",
                            currencyCode = "SYP",
                            exchangeRate = "1",
                            paidAmount = "5",
                            customerId = null,
                            note = "اختبار إضافة مصروف قبل الترحيل",
                            issuedAt = timestamp,
                            purchaseCostSnapshot = "2"
                        )
                    )
                )
            }
            val invoiceCountBefore = runBlocking { database.invoiceDao().getAllInvoices().size }

            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(15_000) {
                runCatching {
                    composeRule.onNodeWithTag("daily-sales-expense-cell-$lineId").assertExists()
                }.isSuccess
            }
            // Bring the pending-entry workspace into the actual viewport first.
            // The screenshot test does this before swiping; without it, gestures can
            // land outside the horizontally scrollable viewport on tall screens.
            composeRule.onNodeWithTag("daily-sales-entry-workspace")
                .performScrollTo()
                .assertIsDisplayed()
            val entryViewport = composeRule.onNodeWithTag("daily-sales-entry-table-scroll")
                .assertIsDisplayed()
            val expenseCell = composeRule.onNodeWithTag("daily-sales-expense-cell-$lineId")
            var expenseCellVisible = runCatching {
                expenseCell.assertIsDisplayed()
            }.isSuccess
            repeat(5) {
                if (!expenseCellVisible) {
                    entryViewport.performTouchInput {
                        val start = Offset(center.x * 0.40f, center.y)
                        val end = Offset(center.x * 1.50f, center.y)
                        down(start)
                        moveTo(end, delayMillis = 300L)
                        up()
                    }
                    composeRule.waitForIdle()
                    expenseCellVisible = runCatching { expenseCell.assertIsDisplayed() }.isSuccess
                }
            }
            repeat(5) {
                if (!expenseCellVisible) {
                    entryViewport.performTouchInput {
                        val start = Offset(center.x * 0.60f, center.y)
                        val end = Offset(-center.x * 0.50f, center.y)
                        down(start)
                        moveTo(end, delayMillis = 300L)
                        up()
                    }
                    composeRule.waitForIdle()
                    expenseCellVisible = runCatching { expenseCell.assertIsDisplayed() }.isSuccess
                }
            }
            assertTrue("Expense cell must be reachable by horizontal scrolling", expenseCellVisible)
            expenseCell.assertIsEnabled().performClick()

            composeRule.onNodeWithTag("daily-sales-expense-editor").assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-expense-description")
                .performScrollTo()
                .performTextInput(description)
            composeRule.onNodeWithTag("daily-sales-expense-amount")
                .performScrollTo()
                .performTextInput(amount)
            composeRule.onNodeWithTag("daily-sales-expense-add")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText(description).assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-expense-save")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(15_000) {
                runBlocking {
                    val snapshot = repository.loadSnapshot()
                    snapshot.lines.singleOrNull()?.id == lineId &&
                        snapshot.expenses.singleOrNull()?.let {
                            it.lineId == lineId &&
                                it.description == description &&
                                it.amount == amount &&
                                it.currencyCode == "SYP"
                        } == true
                }
            }
            assertEquals(
                invoiceCountBefore,
                runBlocking { database.invoiceDao().getAllInvoices().size }
            )
            assertNull(runBlocking { database.invoiceDao().findByInvoiceNumber(invoiceNumber) })

            // Reopen the editor to prove the saved expense is restored from the persisted draft.
            composeRule.waitUntil(10_000) {
                runCatching {
                    composeRule.onNodeWithTag("daily-sales-expense-cell-$lineId").assertIsEnabled()
                }.isSuccess
            }
            composeRule.onNodeWithTag("daily-sales-expense-cell-$lineId")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithTag("daily-sales-expense-editor").assertIsDisplayed()
            composeRule.onNodeWithText(description).assertIsDisplayed()
            composeRule.onNodeWithText("إلغاء").performClick()

            assertTrue(runBlocking { repository.loadSnapshot().lines.any { it.id == lineId } })
            assertEquals(
                description,
                runBlocking { repository.loadSnapshot().expenses.single().description }
            )
            assertEquals(
                invoiceCountBefore,
                runBlocking { database.invoiceDao().getAllInvoices().size }
            )
        } finally {
            runBlocking {
                repository.clearDraft()
                cleanupDailySalesTestFixture(database, productId, invoiceNumber)
            }
        }
    }
}
