package com.goodgirl.accounting.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SimpleCalculatorRulesTest {
    @Test
    fun supportsBasicArithmeticWithDecimalValues() {
        assertEquals("12", SimpleCalculatorRules.evaluate("9", "+", "3"))
        assertEquals("5.5", SimpleCalculatorRules.evaluate("8", "−", "2.5"))
        assertEquals("21", SimpleCalculatorRules.evaluate("3", "×", "7"))
        assertEquals("2.5", SimpleCalculatorRules.evaluate("10", "÷", "4"))
    }

    @Test
    fun rejectsDivisionByZeroAndInvalidOperators() {
        assertThrows(IllegalArgumentException::class.java) {
            SimpleCalculatorRules.evaluate("10", "÷", "0")
        }
        assertThrows(IllegalArgumentException::class.java) {
            SimpleCalculatorRules.evaluate("10", "^", "2")
        }
    }
}
