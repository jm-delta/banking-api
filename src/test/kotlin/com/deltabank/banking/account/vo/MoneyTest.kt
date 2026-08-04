package com.deltabank.banking.account.vo

import com.deltabank.banking.domain.account.vo.Money
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyTest {

    @Test
    fun `should normalize scale to 2 with HALF_EVEN`() {
        // Exemplo: 10.125 arredonda para 10.12 (HALF_EVEN aproxima para o par mais próximo)
        val money = Money.of(BigDecimal("10.125"))
        assertEquals(BigDecimal("10.12"), money.amount)

        val moneyFromStr = Money.of("10.1")
        assertEquals(BigDecimal("10.10"), moneyFromStr.amount)
    }

    @Test
    fun `should add two Money objects correctly`() {
        val m1 = Money.of("10.50")
        val m2 = Money.of("20.25")
        val result = m1 + m2
        assertEquals(BigDecimal("30.75"), result.amount)
    }

    @Test
    fun `should subtract two Money objects correctly`() {
        val m1 = Money.of("50.00")
        val m2 = Money.of("15.50")
        val result = m1 - m2
        assertEquals(BigDecimal("34.50"), result.amount)
    }

    @Test
    fun `should return correct boolean for comparisons`() {
        val ten = Money.of("10.00")
        val twenty = Money.of("20.00")
        val zero = Money.ZERO

        assertTrue(ten.isPositive())
        assertFalse(zero.isPositive())

        assertTrue(zero.isNegativeOrZero())
        assertTrue(ten.isLessThan(twenty))
        assertFalse(twenty.isLessThan(ten))
    }
}