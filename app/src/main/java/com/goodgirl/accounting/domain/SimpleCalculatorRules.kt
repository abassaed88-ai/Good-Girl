package com.goodgirl.accounting.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Small, deterministic arithmetic rules for the in-app quick calculator. */
internal object SimpleCalculatorRules {
    fun evaluate(left: String, operator: String, right: String): String {
        val first = left.trim().toBigDecimalOrNull()
            ?: throw IllegalArgumentException("القيمة الأولى غير صالحة")
        val second = right.trim().toBigDecimalOrNull()
            ?: throw IllegalArgumentException("القيمة الثانية غير صالحة")
        val result = when (operator) {
            "+", "＋" -> first.add(second)
            "-", "−" -> first.subtract(second)
            "×", "*" -> first.multiply(second)
            "÷", "/" -> {
                require(second.compareTo(BigDecimal.ZERO) != 0) { "لا يمكن القسمة على صفر" }
                first.divide(second, MathContext(16, RoundingMode.HALF_UP)).stripTrailingZeros()
            }
            else -> throw IllegalArgumentException("العملية الحسابية غير مدعومة")
        }
        return result.stripTrailingZeros().toPlainString().let { if (it == "-0") "0" else it }
    }
}
