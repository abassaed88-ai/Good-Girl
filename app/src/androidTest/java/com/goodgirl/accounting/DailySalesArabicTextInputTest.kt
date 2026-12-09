package com.goodgirl.accounting

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goodgirl.accounting.data.DailySalesDraftRepository
import com.goodgirl.accounting.data.local.AccountingDatabase
import com.goodgirl.accounting.data.local.ProductEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DailySalesArabicTextInputTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun arabicLettersRenderImmediatelyInDailySalesSearchAndNoteFields() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = AccountingDatabase.getInstance(context)
        val productId = "arabic-input-test-${UUID.randomUUID()}"
        val timestamp = System.currentTimeMillis()

        runBlocking {
            database.productDao().insert(
                ProductEntity(
                    id = productId,
                    name = "مادة اختبار الإدخال العربي",
                    stockQuantity = "7",
                    purchaseCost = "1",
                    salePrice = "2",
                    createdAt = timestamp,
                    updatedAt = timestamp
                )
            )
        }

        try {
            composeRule.onNodeWithText("المبيعات اليومية")
                .performScrollTo()
                .performClick()

            val panelSearch = composeRule.onNodeWithTag("daily-sales-panel-product-search")
            panelSearch.performScrollTo().performClick()
            panelSearch.performTextInput("مادة اختبار الإدخال العربي")
            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("daily-sales-panel-product-result-$productId")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("daily-sales-panel-product-result-$productId")
                .performScrollTo()
                .performClick()

            composeRule.onNodeWithTag("daily-sales-panel-product-search").performTextClearance()
            assertArabicCharactersAppearOneByOne("daily-sales-panel-product-search", "عطر ورد")
            composeRule.onNodeWithTag("daily-sales-panel-product-search").performTextClearance()

            val quantityField = composeRule.onNodeWithTag("daily-sales-quantity")
            quantityField.performScrollTo().performClick()
            quantityField.performTextClearance()
            quantityField.performTextInput("2.5")
            composeRule.waitForIdle()
            assertEquals(
                "2.5",
                quantityField.fetchSemanticsNode().config[SemanticsProperties.EditableText].text
            )

            val priceField = composeRule.onNodeWithTag("daily-sales-sale-price")
            priceField.performScrollTo().performClick()
            priceField.performTextClearance()
            priceField.performTextInput("7.25")
            composeRule.waitForIdle()
            assertEquals(
                "7.25",
                priceField.fetchSemanticsNode().config[SemanticsProperties.EditableText].text
            )

            composeRule.onNodeWithTag("daily-sales-note").performScrollTo()
            assertArabicCharactersAppearOneByOne("daily-sales-note", "ملاحظة عربية")
        } finally {
            composeRule.waitForIdle()
            Thread.sleep(400)
            runBlocking {
                database.productDao().archive(productId, System.currentTimeMillis())
                DailySalesDraftRepository(database).clearDraft()
            }
        }
    }

    private fun assertArabicCharactersAppearOneByOne(
        fieldTag: String,
        expected: String
    ) {
        val field = composeRule.onNodeWithTag(fieldTag)
        field.performScrollTo().performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag(fieldTag)
                .fetchSemanticsNodes()
                .any { it.config[SemanticsProperties.Focused] }
        }

        var typed = ""
        expected.forEach { character ->
            typed += character
            composeRule.onNodeWithTag(fieldTag).performTextInput(character.toString())
            composeRule.waitForIdle()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithTag(fieldTag).fetchSemanticsNodes().isNotEmpty()
            }
            val visibleValue = composeRule.onNodeWithTag(fieldTag).fetchSemanticsNode()
                .config[SemanticsProperties.EditableText]
                .text
            assertEquals("Arabic input after '$character'", typed, visibleValue)
        }
    }
}
