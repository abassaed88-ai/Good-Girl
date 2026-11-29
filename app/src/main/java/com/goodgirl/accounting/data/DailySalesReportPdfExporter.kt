package com.goodgirl.accounting.data

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DailySalesReportPdfRow(
    val invoiceNumber: String,
    val issuedAt: Long,
    val productName: String,
    val productCode: String,
    val quantity: String,
    val unitName: String,
    val netSales: BigDecimal,
    val profit: BigDecimal,
    val currencyCode: String,
    val customerName: String,
    val remaining: String,
    val expenses: String,
    val note: String
)

/** Exports the selected daily sales ledger to a user-selected PDF destination. */
object DailySalesReportPdfExporter {
    suspend fun write(
        context: Context,
        destination: Uri,
        dayLabel: String,
        weekdayLabel: String,
        operationCount: Int,
        salesTotals: Map<String, BigDecimal>,
        profitTotals: Map<String, BigDecimal>,
        expenseTotals: Map<String, BigDecimal>,
        rows: List<DailySalesReportPdfRow>,
        generatedAt: Long = System.currentTimeMillis()
    ) = withContext(Dispatchers.IO) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 30
        val footerSpace = 28
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 11.5f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        val content = buildContent(
            dayLabel = dayLabel,
            weekdayLabel = weekdayLabel,
            operationCount = operationCount,
            salesTotals = salesTotals,
            profitTotals = profitTotals,
            expenseTotals = expenseTotals,
            rows = rows,
            generatedAt = generatedAt
        )
        val layout = StaticLayout.Builder
            .obtain(content, 0, content.length, textPaint, pageWidth - margin * 2)
            .setAlignment(Layout.Alignment.ALIGN_OPPOSITE)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(2f, 1f)
            .setIncludePad(true)
            .build()

        val firstLineHeight = if (layout.lineCount > 0) {
            (layout.getLineBottom(0) - layout.getLineTop(0)).coerceAtLeast(1)
        } else {
            18
        }
        val availableHeight = pageHeight - margin * 2 - footerSpace
        val contentHeight = (availableHeight / firstLineHeight).coerceAtLeast(1) * firstLineHeight
        val pageCount = ceil(layout.height.toDouble() / contentHeight.toDouble()).toInt().coerceAtLeast(1)
        val document = PdfDocument()
        try {
            for (pageNumber in 0 until pageCount) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber + 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(android.graphics.Color.WHITE)
                canvas.save()
                canvas.translate(margin.toFloat(), (margin - pageNumber * contentHeight).toFloat())
                layout.draw(canvas)
                canvas.restore()

                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFF64748B.toInt()
                    textSize = 10f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "Good Girl  •  ${pageNumber + 1} / $pageCount",
                    pageWidth / 2f,
                    (pageHeight - 14).toFloat(),
                    footerPaint
                )
                document.finishPage(page)
            }
            val output = context.contentResolver.openOutputStream(destination, "wt")
                ?: throw IllegalStateException("تعذر فتح ملف PDF للكتابة")
            output.use { stream ->
                document.writeTo(stream)
                stream.flush()
            }
        } finally {
            document.close()
        }
    }

    internal fun buildContent(
        dayLabel: String,
        weekdayLabel: String,
        operationCount: Int,
        salesTotals: Map<String, BigDecimal>,
        profitTotals: Map<String, BigDecimal>,
        expenseTotals: Map<String, BigDecimal>,
        rows: List<DailySalesReportPdfRow>,
        generatedAt: Long
    ): String {
        val generated = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(generatedAt))
        fun appendTotals(builder: StringBuilder, label: String, totals: Map<String, BigDecimal>) {
            builder.append(label).append(": ")
            if (totals.isEmpty()) {
                builder.append("0").append("\n")
            } else {
                builder.append(
                    totals.toSortedMap().entries.joinToString(" | ") { (currency, amount) ->
                        amount.stripTrailingZeros().toPlainString() + " " + currency
                    }
                ).append("\n")
            }
        }

        return buildString {
            append("Good Girl\n")
            append("تقرير دفتر المبيعات اليومي\n")
            append("التاريخ: ").append(dayLabel).append(" · ").append(weekdayLabel).append("\n")
            append("تاريخ إنشاء التقرير: ").append(generated).append("\n")
            append("عدد العمليات: ").append(operationCount).append("\n")
            append("----------------------------------------\n")
            append("الملخص المالي\n")
            appendTotals(this, "إجمالي المبيعات", salesTotals)
            appendTotals(this, "إجمالي الأرباح", profitTotals)
            appendTotals(this, "إجمالي المصروفات", expenseTotals)
            append("----------------------------------------\n")
            append("تفاصيل المبيعات (الأحدث أولاً)\n")
            if (rows.isEmpty()) {
                append("لا توجد مبيعات مسجلة في هذا اليوم.\n")
            } else {
                rows.forEachIndexed { index, row ->
                    append(index + 1).append(") ")
                        .append(row.productName)
                        .append(" · ").append(row.invoiceNumber).append("\n")
                    append("الوقت: ")
                        .append(SimpleDateFormat("HH:mm", Locale.US).format(Date(row.issuedAt)))
                        .append(" · الكود: ").append(row.productCode.ifBlank { "—" }).append("\n")
                    append("الكمية: ").append(row.quantity).append(" ").append(row.unitName).append("\n")
                    append("المبيع: ").append(row.netSales.stripTrailingZeros().toPlainString())
                        .append(" ").append(row.currencyCode).append("\n")
                    append("الربح: ").append(row.profit.stripTrailingZeros().toPlainString())
                        .append(" ").append(row.currencyCode).append("\n")
                    append("العميل: ").append(row.customerName)
                    val remaining = row.remaining.toBigDecimalOrNull() ?: BigDecimal.ZERO
                    if (remaining > BigDecimal.ZERO) {
                        append(" · المتبقي: ").append(remaining.stripTrailingZeros().toPlainString())
                            .append(" ").append(row.currencyCode)
                    } else if (row.customerName == "نقدي") {
                        append(" · نقدي")
                    } else {
                        append(" · مسدد")
                    }
                    append("\n")
                    if (row.expenses != "—" && row.expenses.isNotBlank()) {
                        append("مصروفات الفاتورة: ").append(row.expenses).append("\n")
                    }
                    if (row.note.isNotBlank()) append("ملاحظات: ").append(row.note).append("\n")
                    append("----------------------------------------\n")
                }
            }
            append("ملاحظة: تُعرض العملات بشكل مستقل دون تحويل أو جمع تلقائي.")
        }
    }
}
