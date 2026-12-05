package com.goodgirl.accounting

import android.content.ContentUris
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.DailySalesDraftRepository
import com.goodgirl.accounting.data.InvoiceLineDraft
import com.goodgirl.accounting.data.InvoiceRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.ProductEntity
import com.goodgirl.accounting.data.local.ProductUnitEntity
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures three distinct emulator views from a controlled test invoice:
 * the screen header/ledger start, the horizontally scrolled ledger, and the entry workspace.
 * The fixture is deleted afterward so test invoices do not leak into later screenshots.
 */
@RunWith(AndroidJUnit4::class)
class DailySalesScreenScreenshotTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun captureDailySalesScreenLedgerAndEntryWorkspaceForVisualReview() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val suffix = UUID.randomUUID().toString().replace("-", "").take(12)
        val productId = "visual-ledger-$suffix"
        val entryProductId = "visual-entry-$suffix"
        val entryProductName = "مادة إدخال دفتر المبيعات"
        val invoiceNumber = "VISUAL-DAILY-$suffix"
        val timestamp = System.currentTimeMillis()
        val draftRepository = DailySalesDraftRepository(database)

        try {
            runBlocking {
                draftRepository.clearDraft()
                database.productDao().insert(
                    ProductEntity(
                        id = productId,
                        sku = "VISUAL-$suffix",
                        name = "مادة توثيق دفتر المبيعات",
                        baseUnit = "قطعة",
                        purchaseCost = "2",
                        salePrice = "25",
                        priceCurrencyCode = "SYP",
                        stockQuantity = "10",
                        createdAt = timestamp,
                        updatedAt = timestamp
                    )
                )
                database.productUnitDao().insert(
                    ProductUnitEntity(
                        id = "visual-unit-$suffix",
                        productId = productId,
                        unitName = "قطعة",
                        baseFactor = "1",
                        isBaseUnit = true
                    )
                )
                database.productDao().insert(
                    ProductEntity(
                        id = entryProductId,
                        sku = "ENTRY-$suffix",
                        name = entryProductName,
                        baseUnit = "قطعة",
                        purchaseCost = "4",
                        salePrice = "35",
                        priceCurrencyCode = "SYP",
                        stockQuantity = "10",
                        createdAt = timestamp,
                        updatedAt = timestamp
                    )
                )
                database.productUnitDao().insert(
                    ProductUnitEntity(
                        id = "visual-entry-unit-$suffix",
                        productId = entryProductId,
                        unitName = "قطعة",
                        baseFactor = "1",
                        isBaseUnit = true
                    )
                )
                InvoiceRepository(database).postInvoice(
                    invoiceNumber = invoiceNumber,
                    kind = "SALE",
                    partyId = null,
                    currencyCode = "SYP",
                    exchangeRateSnapshot = "1",
                    lines = listOf(
                        InvoiceLineDraft(
                            productId = productId,
                            quantity = "2",
                            unitPrice = "25",
                            unitName = "قطعة"
                        ),
                        InvoiceLineDraft(
                            productId = productId,
                            quantity = "3",
                            unitPrice = "30",
                            unitName = "قطعة"
                        ),
                        InvoiceLineDraft(
                            productId = productId,
                            quantity = "1",
                            unitPrice = "40",
                            unitName = "قطعة"
                        )
                    ),
                    paidAmount = "180",
                    issuedAt = timestamp,
                    note = "سطر تجريبي مخصص لتوثيق شكل دفتر المبيعات"
                )
            }

            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()

            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithText("مادة توثيق دفتر المبيعات")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("daily-sales-header").assertIsDisplayed()
            // Capture the actual initial screen before scrolling the vertical page.
            // This keeps the exported "screen" image from starting halfway down the content.
            val screen = saveScreenshot("daily-sales-screen.png")
            val summaryTags = listOf(
                "daily-sales-summary-sales",
                "daily-sales-summary-profit",
                "daily-sales-summary-expenses",
                "daily-sales-summary-count"
            )
            composeRule.onNodeWithTag("daily-sales-summary-strip")
                .performScrollTo()
                .assertIsDisplayed()
            val summaryCenters = summaryTags.map { tag ->
                composeRule.onNodeWithTag(tag).assertIsDisplayed()
                composeRule.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.center.y
            }
            assertTrue(
                "Daily sales totals must appear in one horizontal strip",
                summaryCenters.maxOrNull()!! - summaryCenters.minOrNull()!! < 8f
            )

            composeRule.onNodeWithTag("daily-sales-ledger-scroll")
                .performScrollTo()
                .assertIsDisplayed()
            val ledgerViewportWidth = composeRule.onNodeWithTag("daily-sales-ledger-scroll")
                .fetchSemanticsNode().boundsInRoot.width
            val screenRootWidth = composeRule.onRoot()
                .fetchSemanticsNode().boundsInRoot.width
            assertTrue(
                "The ledger gesture target must be the clipped phone viewport, not the full-width content",
                ledgerViewportWidth > 0f && ledgerViewportWidth < screenRootWidth
            )
            // The table is RTL: the initial scroll position is at the RTL leading edge,
            // so drag right to reveal the opposite set of columns.
            composeRule.onNodeWithTag("daily-sales-ledger-scroll")
                .performTouchInput { swipeRight() }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("daily-sales-table-header").assertIsDisplayed()
            val ledger = saveScreenshot("daily-sales-ledger.png")
            assertFalse(
                "The horizontally scrolled ledger screenshot must differ from the initial screen view",
                screen.readBytes().contentEquals(ledger.readBytes())
            )

            // Use the same real material-picker flow covered by the Daily Sales UI test.
            // A separate fixture product keeps its label unique from the posted ledger row.
            composeRule.onNodeWithTag("daily-sales-new-sale")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(15_000) {
                composeRule.onAllNodesWithText(entryProductName)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(entryProductName)
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(15_000) {
                runBlocking {
                    draftRepository.loadSnapshot().header?.selectedProductId == entryProductId
                }
            }
            composeRule.onNodeWithTag("daily-sales-entry-workspace")
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-material-cell").assertIsDisplayed()
            val entry = saveScreenshot("daily-sales-entry.png")

            // Move partway across the RTL entry grid so the price and profit columns
            // are visible between the item/quantity and customer/expense columns.
            composeRule.onNodeWithTag("daily-sales-entry-table-scroll")
                .performTouchInput {
                    val start = Offset(center.x * 0.40f, center.y)
                    val end = Offset(center.x * 1.50f, center.y)
                    down(start)
                    moveTo(end, delayMillis = 300L)
                    up()
                }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("daily-sales-entry-price-header").assertIsDisplayed()
            composeRule.onNodeWithTag("daily-sales-entry-profit-header").assertIsDisplayed()
            val entryMiddle = saveScreenshot("daily-sales-entry-middle.png")

            // A further full-width swipe is already at the end of the RTL grid.
            assertFalse(
                "The middle entry-grid view must differ from the first view",
                entry.readBytes().contentEquals(entryMiddle.readBytes())
            )
            assertFalse(
                "The populated entry workspace screenshot must differ from the ledger view",
                ledger.readBytes().contentEquals(entry.readBytes())
            )

            // Continue across the RTL grid and prove that the remaining customer,
            // expense, notes, and action columns are reachable on the phone viewport.
            val entryViewport = composeRule.onNodeWithTag("daily-sales-entry-table-scroll")
            fun revealEntryHeader(tag: String): Boolean {
                var visible = runCatching {
                    composeRule.onNodeWithTag(tag).assertIsDisplayed()
                }.isSuccess
                repeat(5) {
                    if (!visible) {
                        entryViewport.performTouchInput {
                            val start = Offset(center.x * 0.40f, center.y)
                            val end = Offset(center.x * 1.50f, center.y)
                            down(start)
                            moveTo(end, delayMillis = 300L)
                            up()
                        }
                        composeRule.waitForIdle()
                        visible = runCatching {
                            composeRule.onNodeWithTag(tag).assertIsDisplayed()
                        }.isSuccess
                    }
                }
                return visible
            }
            assertTrue(
                "Customer column must be reachable by horizontal scrolling",
                revealEntryHeader("daily-sales-entry-customer-header")
            )
            assertTrue(
                "Expense column must be reachable by horizontal scrolling",
                revealEntryHeader("daily-sales-entry-expense-header")
            )
            assertTrue(
                "Notes column must be reachable by horizontal scrolling",
                revealEntryHeader("daily-sales-entry-notes-header")
            )
            assertTrue(
                "Action column must be reachable by horizontal scrolling",
                revealEntryHeader("daily-sales-entry-action-header")
            )
            val entryDetails = saveScreenshot("daily-sales-entry-details.png")
            assertFalse(
                "The final RTL entry-grid view must differ from the middle columns",
                entryMiddle.readBytes().contentEquals(entryDetails.readBytes())
            )

            // Verify that the selected row is saved as a pending draft, not only drawn on screen.
            composeRule.onNodeWithTag("daily-sales-add-line")
                .performScrollTo()
                .performClick()
            composeRule.waitUntil(15_000) {
                runBlocking {
                    draftRepository.loadSnapshot().lines.singleOrNull()?.productId == entryProductId
                }
            }
            composeRule.onNodeWithText("مسودة غير مرحلة")
                .performScrollTo()
                .assertIsDisplayed()
            assertTrue(
                screen.length() > 1_000L &&
                    ledger.length() > 1_000L &&
                    entry.length() > 1_000L &&
                    entryMiddle.length() > 1_000L &&
                    entryDetails.length() > 1_000L
            )
        } finally {
            runBlocking {
                draftRepository.clearDraft()
                cleanupDailySalesTestFixture(database, productId, invoiceNumber)
                database.productUnitDao().deleteForProduct(entryProductId)
                database.productDao().deleteById(entryProductId)
            }
        }
    }

    private fun saveScreenshot(fileName: String): File {
        composeRule.waitForIdle()
        val bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = context.filesDir
        assertTrue("Screenshot directory must be available", directory.exists() || directory.mkdirs())

        val output = File(directory, fileName)
        output.outputStream().use { stream ->
            assertTrue(
                "PNG screenshot must be written",
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            )
        }
        assertTrue("Screenshot file must not be empty", output.length() > 0L)
        publishScreenshotForCi(output, fileName)
        return output
    }

    private fun publishScreenshotForCi(output: File, fileName: String) {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "CI screenshot export requires Android 10 or newer"
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val relativePath = "Pictures/GoodGirlVisualReview/"

        resolver.query(
            collection,
            arrayOf(MediaStore.Images.Media._ID),
            "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND ${MediaStore.Images.Media.RELATIVE_PATH} = ?",
            arrayOf(fileName, relativePath),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val oldUri = ContentUris.withAppendedId(collection, cursor.getLong(0))
                resolver.delete(oldUri, null, null)
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(collection, values)
            ?: error("Unable to publish CI screenshot: $fileName")

        try {
            val destination = resolver.openOutputStream(uri, "w")
                ?: error("Unable to open CI screenshot output: $fileName")
            output.inputStream().use { input -> destination.use { input.copyTo(it) } }
            val published = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            check(resolver.update(uri, published, null, null) == 1) {
                "Unable to publish CI screenshot metadata: $fileName"
            }
            Log.i("GoodGirlVisualCapture", "Published $fileName to $uri")
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    }
}
