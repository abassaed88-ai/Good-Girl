package com.goodgirl.accounting

import androidx.room.withTransaction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.DailySalesDraftRepository
import com.goodgirl.accounting.data.PartyRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.data.local.ProductUnitEntity
import com.goodgirl.accounting.domain.PartyBalanceCalculator
import java.math.BigDecimal
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesCreditPostingUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun selectingCustomerInDailySalesAndPostingCreditUpdatesCustomerAccount() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val repository = DailySalesDraftRepository(database)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12)
        val productId = "credit-ui-product-$suffix"
        val customerName = "عميل اختبار آجل $suffix"
        val productName = "مادة اختبار آجل $suffix"
        var customerId = ""
        var invoiceNumber = ""

        try {
            runBlocking {
                repository.clearDraft()
                database.productDao().insert(
                    ProductEntity(
                        id = productId,
                        sku = "CREDIT-UI-$suffix",
                        name = productName,
                        baseUnit = "قطعة",
                        purchaseCost = "5",
                        salePrice = "15",
                        priceCurrencyCode = "SYP",
                        stockQuantity = "10",
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                database.productUnitDao().insert(
                    ProductUnitEntity(
                        id = "credit-ui-unit-$suffix",
                        productId = productId,
                        unitName = "قطعة",
                        baseFactor = "1",
                        isBaseUnit = true
                    )
                )
                PartyRepository(database).saveParty(
                    id = null,
                    kind = "CUSTOMER",
                    name = customerName,
                    phone = "",
                    address = "",
                    note = "عميل اختبار تلقائي للمبيع الآجل",
                    openingBalance = "0",
                    currencyCode = "SYP",
                    openingExchangeRate = "1"
                )
            }
            customerId = runBlocking {
                database.partyDao().getAll().single { it.name == customerName }.id
            }

            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithTag("daily-sales-header")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            val panelSearch = composeRule.onNodeWithTag("daily-sales-panel-product-search")
            panelSearch.performScrollTo().performClick()
            panelSearch.performTextInput(productName)
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("daily-sales-panel-product-result-$productId")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("daily-sales-panel-product-result-$productId")
                .performScrollTo()
                .performClick()
            composeRule.waitForIdle()

            // Customer selection should default this sale to credit without manual amount entry.

            // The customer column is farther along the wide RTL entry row.
            val entryTableScrollRange = composeRule.onNodeWithTag("daily-sales-entry-table-scroll")
                .fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange]
            assertTrue(
                "The entry table must expose a non-zero horizontal scroll range",
                entryTableScrollRange.maxValue() > 0f
            )
            composeRule.onNodeWithTag("daily-sales-entry-table-scroll")
                .performScrollTo()
                .performTouchInput {
                    repeat(3) { swipeRight() }
                }
            composeRule.onNodeWithTag("daily-sales-customer-picker")
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()
            composeRule.onNodeWithText(customerName).performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("daily-sales-add-line")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(15_000) {
                runBlocking {
                    repository.loadSnapshot().lines.singleOrNull()?.let { line ->
                        line.customerId == customerId &&
                            BigDecimal(line.paidAmount).compareTo(BigDecimal.ZERO) == 0
                    } == true
                }
            }
            val savedLine = runBlocking { repository.loadSnapshot().lines.single() }
            invoiceNumber = DailySalesDraftRepository.invoiceNumberFor(savedLine.id)
            assertEquals(customerId, savedLine.customerId)
            assertEquals(0, BigDecimal(savedLine.paidAmount).compareTo(BigDecimal.ZERO))

            composeRule.onNodeWithTag("daily-sales-review-lines")
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()
            composeRule.onNodeWithText("تأكيد الترحيل")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(20_000) {
                runBlocking {
                    database.invoiceDao().findByInvoiceNumber(invoiceNumber)?.status == "POSTED" &&
                        repository.loadSnapshot().lines.isEmpty()
                }
            }

            val invoice = runBlocking { database.invoiceDao().findByInvoiceNumber(invoiceNumber) }
            assertNotNull(invoice)
            assertEquals(customerId, invoice!!.partyId)
            assertEquals("15", invoice.total)
            assertEquals("0", invoice.paid)
            assertEquals("15", invoice.remaining)

            val customerEntries = runBlocking {
                database.ledgerDao().getForParty(customerId)
            }
            val saleBalance = customerEntries.single {
                it.sourceType == "SALE_INVOICE_BALANCE" &&
                    it.sourceId == invoice.id &&
                    it.entryType == "RECEIVABLE"
            }
            assertEquals(customerId, saleBalance.partyId)
            assertEquals("15", saleBalance.amount)
            val balance = PartyBalanceCalculator.calculate("CUSTOMER", customerEntries)
            assertEquals(0, BigDecimal("15").compareTo(balance.getValue("SYP")))

            // Wait until the posting coroutine and the debounced empty-draft snapshot are both settled.
            // Otherwise the unsaved-change guard may correctly keep the app on the sales page.
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithTag("daily-sales-draft-settled")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            // Verify the same balance reaches the actual customer accounts screen,
            // not only the underlying Room ledger. Wait for the destination itself;
            // the customer can still be visible in the sales form before navigation completes.
            composeRule.onNodeWithText("الحسابات").performClick()
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithTag("accounts-and-debts-scroll-container")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            val customerBalanceTag = "accounts-customer-balance-$customerId-SYP"
            composeRule.onNodeWithTag("accounts-and-debts-scroll-container")
                .performScrollToNode(hasText(customerName))
            composeRule.onNodeWithText(customerName).assertIsDisplayed()
            // The customer card is clickable and merges descendant semantics.
            // Query the balance tag in the unmerged tree so the child tag remains addressable.
            composeRule.onNodeWithTag(customerBalanceTag, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()

            composeRule.onNodeWithText(customerName).performClick()
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("party-statement-screen").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("party-statement-screen").assertIsDisplayed()
            composeRule.onNodeWithText("كشف الحساب").assertIsDisplayed()
            composeRule.onNodeWithTag("party-statement-balance-SYP").assertIsDisplayed()
            assertTrue(runBlocking { repository.loadSnapshot().lines.isEmpty() })
        } finally {
            runBlocking {
                repository.clearDraft()
                cleanupDailySalesTestFixture(
                    database = database,
                    productId = productId,
                    invoiceNumber = invoiceNumber
                )
                database.withTransaction {
                    val sql = database.openHelper.writableDatabase
                    sql.execSQL(
                        "DELETE FROM ledger_entries WHERE partyId = ?",
                        arrayOf(customerId)
                    )
                    sql.execSQL(
                        "DELETE FROM parties WHERE id = ?",
                        arrayOf(customerId)
                    )
                }
            }
        }
    }
}
