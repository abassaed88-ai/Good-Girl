package com.goodgirl.accounting

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.data.local.ProductUnitEntity
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailySalesReferenceScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun capturesDailySalesScreenWithRepresentativeSaleRow() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val fixtureProductId = "screenshot-fixture-${UUID.randomUUID()}"
        val now = System.currentTimeMillis()

        // Seed an isolated, clearly-labelled product so the reference image
        // exercises the actual horizontal sales table rather than its empty state.
        runBlocking {
            database.productDao().insert(
                ProductEntity(
                    id = fixtureProductId,
                    sku = "SHOT-001",
                    name = "مادة اختبار التصوير",
                    baseUnit = "قطعة",
                    purchaseCost = "700",
                    salePrice = "1250",
                    priceCurrencyCode = "SYP",
                    stockQuantity = "20",
                    createdAt = now,
                    updatedAt = now
                )
            )
            database.productUnitDao().insert(
                ProductUnitEntity(
                    id = "unit-$fixtureProductId",
                    productId = fixtureProductId,
                    unitName = "قطعة",
                    baseFactor = "1",
                    isBaseUnit = true
                )
            )
        }

        try {
            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()

            composeRule.waitForIdle()
            composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-bottom-navigation").assertIsDisplayed()

            composeRule.onNodeWithText("مادة اختبار التصوير")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithText("موافق").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("موافق").performScrollTo().performClick()

            // Wait until the draft row is visible and persisted before capture.
            composeRule.onNodeWithText("مادة اختبار التصوير")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.waitForIdle()

            val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
            runShellCommand(automation.executeShellCommand("rm -f /sdcard/daily-sales-reference.png"))
            runShellCommand(automation.executeShellCommand("screencap -p /sdcard/daily-sales-reference.png"))

            val listing = runShellCommand(
                automation.executeShellCommand("ls -l /sdcard/daily-sales-reference.png")
            )
            assertTrue(
                "Daily-sales screenshot is missing from shared emulator storage: $listing",
                listing.contains("daily-sales-reference.png")
            )
        } finally {
            runBlocking {
                database.productUnitDao().deleteForProduct(fixtureProductId)
                database.productDao().deleteById(fixtureProductId)
            }
        }
    }

    private fun runShellCommand(descriptor: ParcelFileDescriptor): String =
        ParcelFileDescriptor.AutoCloseInputStream(descriptor)
            .bufferedReader()
            .use { it.readText() }
}
