package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesDraftLineActionsUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun pendingSaleLineCanBeEditedAndDeletedWithoutPosting() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val repository = DailySalesDraftRepository(database)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12)
        val productId = "draft-actions-product-$suffix"
        val productName = "مادة اختبار تعديل وحذف المسودة $suffix"
        val lineId = UUID.randomUUID().toString()
        val invoiceNumber = DailySalesDraftRepository.invoiceNumberFor(lineId)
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
                        sku = "DRAFT-ACTIONS-$suffix",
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
                        id = "draft-actions-unit-$suffix",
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
                            note = "سطر مسودة لاختبار التعديل والحذف",
                            issuedAt = timestamp,
                            purchaseCostSnapshot = "2"
                        )
                    )
                )
            }

            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithTag("daily-sales-pending-line-$lineId")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            composeRule.onNodeWithTag("daily-sales-pending-line-$lineId")
                .assertExists()
            composeRule.onNodeWithTag("daily-sales-pending-table")
                .performScrollTo()
                .performTouchInput { swipeRight() }
            composeRule.onNodeWithTag("daily-sales-edit-line-$lineId")
                .performClick()
            composeRule.onNodeWithTag("daily-sales-quantity")
                .performScrollTo()
                .performTextReplacement("2")
            composeRule.onNodeWithTag("daily-sales-add-line")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(15_000) {
                runBlocking {
                    repository.loadSnapshot().lines.singleOrNull()?.quantity == "2"
                }
            }
            assertEquals("2", runBlocking { repository.loadSnapshot().lines.single().quantity })

            composeRule.onNodeWithTag("daily-sales-pending-line-$lineId")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-pending-table")
                .performTouchInput { swipeRight() }
            composeRule.onNodeWithTag("daily-sales-delete-line-$lineId")
                .performClick()
            composeRule.waitUntil(15_000) {
                runBlocking { repository.loadSnapshot().lines.isEmpty() }
            }
            assertTrue(runBlocking { repository.loadSnapshot().lines.isEmpty() })
            assertEquals(0, runBlocking { database.invoiceDao().getAllInvoices().count { it.invoiceNumber == invoiceNumber } })
        } finally {
            runBlocking {
                repository.clearDraft()
                cleanupDailySalesTestFixture(database, productId, invoiceNumber)
            }
        }
    }
}
