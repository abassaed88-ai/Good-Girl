package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.click
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.DailySalesDraftRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.DailySalesDraftEntity
import com.goodgirl.accounting.data.local.DailySalesDraftLineEntity
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.data.local.ProductUnitEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DailySalesReviewConfirmationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dailySalesPostingRequiresReviewConfirmation() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val repository = DailySalesDraftRepository(database)
        val productId = "review-test-" + UUID.randomUUID()
        val timestamp = System.currentTimeMillis()
        val draftLineId = UUID.randomUUID().toString()
        val todayStart = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        runBlocking {
            database.productDao().insert(
                ProductEntity(
                    id = productId,
                    sku = "REVIEW-TEST",
                    name = "مادة اختبار مراجعة الترحيل",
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
                    id = UUID.randomUUID().toString(),
                    productId = productId,
                    unitName = "قطعة",
                    baseFactor = "1",
                    isBaseUnit = true
                )
            )
            repository.saveSnapshot(
                DailySalesDraftEntity(
                    selectedDay = todayStart,
                    updatedAt = timestamp
                ),
                listOf(
                    DailySalesDraftLineEntity(
                        id = draftLineId,
                        lineOrder = 0,
                        productId = productId,
                        productNameSnapshot = "مادة اختبار مراجعة الترحيل",
                        quantity = "2",
                        unitName = "قطعة",
                        unitFactor = "1",
                        unitPrice = "5",
                        discount = "0",
                        currencyCode = "SYP",
                        exchangeRate = "1",
                        paidAmount = "10",
                        customerId = null,
                        note = "اختبار شاشة المراجعة",
                        issuedAt = timestamp,
                        purchaseCostSnapshot = "2"
                    )
                )
            )
        }

        val invoiceCountBefore = runBlocking { database.invoiceDao().getAllInvoices().size }

        try {
            val storedDraft = runBlocking { repository.loadSnapshot() }
            assertEquals(listOf(draftLineId), storedDraft.lines.map { it.id })

            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("daily-sales-header")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitUntil(20_000) {
                composeRule.onAllNodesWithTag("daily-sales-review-lines")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("daily-sales-review-lines")
                .performScrollTo()
                .assertIsDisplayed()
                .assertIsEnabled()
                // Exercise the pointer hit-testing path used by a real tap.
                .performTouchInput { click() }
            composeRule.waitForIdle()

            try {
                composeRule.waitUntil(10_000) {
                    composeRule.onAllNodesWithTag("daily-sales-review-dialog")
                        .fetchSemanticsNodes().isNotEmpty()
                }
            } catch (failure: Throwable) {
                val tree = dumpSemanticsTree(
                    composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
                )
                throw AssertionError(
                    "Daily sales review dialog missing after tap. Semantics tree:\n$tree",
                    failure
                )
            }
            try {
                composeRule.onNodeWithTag("daily-sales-review-dialog").assertIsDisplayed()
            } catch (failure: Throwable) {
                val dialogNodes = composeRule.onAllNodesWithTag("daily-sales-review-dialog")
                    .fetchSemanticsNodes()
                val nodeBounds = dialogNodes.joinToString(separator = "\\n") { node ->
                    "dialogNode id=${node.id} boundsInRoot=${node.boundsInRoot} config=${node.config}"
                }
                val root = composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
                val metrics = composeRule.activity.resources.displayMetrics
                throw AssertionError(
                    "Daily sales review dialog exists but is not displayed. " +
                        "requestedOrientation=${composeRule.activity.requestedOrientation}, " +
                        "configurationOrientation=${composeRule.activity.resources.configuration.orientation}, " +
                        "display=${metrics.widthPixels}x${metrics.heightPixels}, " +
                        "density=${metrics.density}.\\n$nodeBounds\\nRoot semantics:\\n" +
                        dumpSemanticsTree(root),
                    failure
                )
            }
            composeRule.onNodeWithTag("daily-sales-review-title").assertIsDisplayed()
            composeRule.onNodeWithText("مراجعة المبيعات قبل الترحيل").assertIsDisplayed()
            composeRule.onNodeWithText("تأكيد الترحيل").assertIsDisplayed()
            composeRule.onNodeWithText("عودة للتعديل").assertIsDisplayed()

            val invoiceCountAfterOpeningReview = runBlocking {
                database.invoiceDao().getAllInvoices().size
            }
            assertEquals(invoiceCountBefore, invoiceCountAfterOpeningReview)

            composeRule.onNodeWithText("عودة للتعديل").performClick()
            composeRule.waitForIdle()
            assertEquals(invoiceCountBefore, runBlocking { database.invoiceDao().getAllInvoices().size })

            composeRule.onNodeWithText("مراجعة السطور قبل الترحيل")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText("تأكيد الترحيل").performClick()
            // Wait for the persisted accounting result rather than polling Compose
            // semantics while the screen is recomposing after invoice posting.
            composeRule.waitUntil(15_000) {
                runBlocking {
                    val posted = database.invoiceDao().findByInvoiceNumber(
                        DailySalesDraftRepository.invoiceNumberFor(draftLineId)
                    )?.status == "POSTED"
                    val draftCleared = repository.loadSnapshot().lines.isEmpty()
                    posted && draftCleared
                }
            }
            val postedInvoice = runBlocking {
                database.invoiceDao().findByInvoiceNumber(
                    DailySalesDraftRepository.invoiceNumberFor(draftLineId)
                )
            }
            assertEquals("POSTED", postedInvoice?.status)
            assertEquals(invoiceCountBefore + 1, runBlocking { database.invoiceDao().getAllInvoices().size })
            assertEquals("8", runBlocking { database.productDao().findById(productId)?.stockQuantity })
            assertEquals(0, runBlocking { repository.loadSnapshot().lines.size })
        } finally {
            runBlocking {
                repository.clearDraft()
                cleanupDailySalesTestFixture(
                    database = database,
                    productId = productId,
                    invoiceNumber = DailySalesDraftRepository.invoiceNumberFor(draftLineId)
                )
            }
        }
    }

    private fun dumpSemanticsTree(node: SemanticsNode, depth: Int = 0): String =
        buildString {
            append("  ".repeat(depth))
            append("id=").append(node.id)
                .append(" bounds=").append(node.boundsInRoot)
                .append(" config=").append(node.config)
                .append('\n')
            node.children.forEach { child ->
                append(dumpSemanticsTree(child, depth + 1))
            }
        }
}
