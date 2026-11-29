package com.goodgirl.accounting

import androidx.room.withTransaction
import com.goodgirl.accounting.data.local.AccountingDatabase

/**
 * Removes only an invoice/product created by a Daily Sales instrumentation test.
 * This prevents a successful UI test from leaving demo rows in later screenshots.
 */
internal suspend fun cleanupDailySalesTestFixture(
    database: AccountingDatabase,
    productId: String,
    invoiceNumber: String
) {
    val invoice = database.invoiceDao().findByInvoiceNumber(invoiceNumber)
    if (invoice != null) {
        val lines = database.invoiceDao().getLines(invoice.id)
        database.withTransaction {
            val sql = database.openHelper.writableDatabase
            sql.execSQL(
                "DELETE FROM journal_entries WHERE sourceType = ? AND sourceId = ?",
                arrayOf("SALE_INVOICE", invoice.id)
            )
            sql.execSQL(
                "DELETE FROM ledger_entries WHERE sourceId = ? AND sourceType IN (?, ?)",
                arrayOf(invoice.id, "SALE_INVOICE_BALANCE", "SALE_INVOICE_PAYMENT")
            )
            lines.forEach { line ->
                sql.execSQL(
                    "DELETE FROM stock_movements WHERE sourceType = ? AND sourceId = ?",
                    arrayOf("SALE_INVOICE", line.id)
                )
            }
            sql.execSQL("DELETE FROM invoice_lines WHERE invoiceId = ?", arrayOf(invoice.id))
            sql.execSQL("DELETE FROM invoices WHERE id = ?", arrayOf(invoice.id))
        }
    }
    database.productUnitDao().deleteForProduct(productId)
    database.productDao().deleteById(productId)
}
