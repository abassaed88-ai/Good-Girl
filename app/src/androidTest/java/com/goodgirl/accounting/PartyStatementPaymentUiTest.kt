package com.goodgirl.accounting

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToLog
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.PartyRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PartyStatementPaymentUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun supplierStatementOffersOnlyOutstandingCurrencyAndRecordsPayment() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val supplierName = "مورد اختبار واجهة " + UUID.randomUUID().toString().take(8)
        val preferences = context.getSharedPreferences("good_girl_settings", android.content.Context.MODE_PRIVATE)
        val previousRate = preferences.getString("usd_syp_rate", null)

        val supplierId = runBlocking {
            PartyRepository(database).saveParty(
                id = null,
                kind = "SUPPLIER",
                name = supplierName,
                phone = "",
                address = "",
                note = "اختبار شاشة كشف المورد",
                openingBalance = "100",
                currencyCode = "USD",
                openingExchangeRate = "15250"
            )
            database.partyDao().getAll().single { it.name == supplierName }.id
        }
        preferences.edit().putString("usd_syp_rate", "15250").commit()

        try {
            composeRule.onNodeWithTag("dashboard-master-data")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText("العملاء والموردون")
                .performScrollTo()
                .performClick()
            composeRule.onNodeWithText("الموردون").performClick()
            // Party records are observed asynchronously by the screen. Wait for the
            // newly committed fixture to enter the supplier list before scrolling to it.
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithText(supplierName)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(supplierName)
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("party-statement-${supplierId}")
                .performScrollTo()
                .assertIsDisplayed()
                // Exercise the pointer hit-testing path used by a real tap.
                .performTouchInput { click() }
            composeRule.waitForIdle()

            try {
                composeRule.waitUntil(15_000) {
                    composeRule.onAllNodesWithTag("active-page-statement")
                        .fetchSemanticsNodes().isNotEmpty() ||
                        composeRule.onAllNodesWithTag("party-statement-navigation-blocked")
                            .fetchSemanticsNodes().isNotEmpty()
                }
            } catch (failure: Throwable) {
                val tree = dumpSemanticsTree(
                    composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
                )
                throw AssertionError(
                    "Supplier statement route or blocked-state tag missing after tap. Semantics tree:\n$tree",
                    failure
                )
            }
            assertTrue(
                "Opening the supplier statement was blocked by an unsaved party form",
                composeRule.onAllNodesWithTag("party-statement-navigation-blocked")
                    .fetchSemanticsNodes().isEmpty()
            )
            composeRule.onNodeWithTag("active-page-statement").assertIsDisplayed()
            composeRule.onNodeWithTag("party-statement-screen").assertIsDisplayed()
            composeRule.onNodeWithTag("party-statement-title").assertIsDisplayed()
            composeRule.onNodeWithText("كشف الحساب").assertIsDisplayed()
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithText("المبالغ المستحقة علينا")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("المبالغ المستحقة علينا").assertIsDisplayed()
            composeRule.onNodeWithText("100 USD").assertIsDisplayed()
            composeRule.onNodeWithTag("party-payment-toggle")
                .performScrollTo()
                .performClick()

            composeRule.onNodeWithText("دولار أمريكي (USD)").assertIsDisplayed()
            assertTrue(
                composeRule.onAllNodesWithText("ليرة سورية (SYP)")
                    .fetchSemanticsNodes().isEmpty()
            )
            composeRule.onNodeWithTag("party-payment-exchange-rate")
                .performScrollTo()
                .assertIsDisplayed()

            composeRule.onNodeWithTag("party-payment-amount")
                .performScrollTo()
                .performClick()
                .performTextInput("40")
            composeRule.onNodeWithTag("party-payment-note")
                .performScrollTo()
                .performClick()
                .performTextInput("دفعة اختبار الشاشة")
            composeRule.onNodeWithTag("party-payment-confirm")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(10_000L) {
                composeRule.onAllNodesWithText("تم تسجيل الحركة وتحديث الصندوق وكشف الحساب")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("الرصيد بعد الحركة: 60 USD")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithText("-40 USD")
                .performScrollTo()
                .assertIsDisplayed()

            runBlocking {
                val partyEntries = database.ledgerDao().getForParty(supplierId)
                val partyPayment = partyEntries.single { it.sourceType == "SUPPLIER_PAYMENT" }
                assertEquals("40", partyPayment.amount)
                assertEquals("USD", partyPayment.currencyCode)
                assertEquals("15250", partyPayment.exchangeRateSnapshot)
                assertTrue(partyPayment.note.contains("دفعة اختبار الشاشة"))

                val cashOut = database.ledgerDao().getAll()
                    .single {
                        it.sourceType == "SUPPLIER_PAYMENT_CASH" &&
                            it.sourceId == partyPayment.sourceId &&
                            it.currencyCode == "USD"
                    }
                assertEquals("40", cashOut.amount)
                assertEquals("CASH_OUT", cashOut.entryType)
                assertTrue(database.journalEntryDao().findBySource("SUPPLIER_PAYMENT", partyPayment.sourceId) != null)
            }
        } finally {
            if (previousRate == null) {
                preferences.edit().remove("usd_syp_rate").commit()
            } else {
                preferences.edit().putString("usd_syp_rate", previousRate).commit()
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
