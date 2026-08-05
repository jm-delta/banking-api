package com.deltabank.banking
import com.deltabank.banking.domain.account.vo.Money
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertFalse



class MoneyTest {

    @Test
    fun `should normalize scale to 2 decimal places`(){
        val money = Money.of(BigDecimal("10.1"))

        assertEquals(BigDecimal("10.10"), money.amount)

    }

    @Test
    fun `plus should work correctly`(){
        val amount1  = Money.of(BigDecimal("12.00"))
        val amount2  = Money.of(BigDecimal("10.00"))

        val resultPlus = amount1 + amount2

        assertEquals(BigDecimal("22.00"), resultPlus.amount)

    }
    @Test
    fun `minus should work correctly`(){
        val amount1  = Money.of(BigDecimal("12.00"))
        val amount2  = Money.of(BigDecimal("10.00"))

        val resultMinus = amount1 - amount2

        assertEquals(BigDecimal("2.00"), resultMinus.amount)

    }

    @Test
    fun `should test positive`(){
        val negative = Money.of(BigDecimal("-10.00"))

        assertFalse(negative.isPositive())
    }
    @Test
    fun`should compare correctly`(){
        val money1 = Money.of(BigDecimal("10.00"))
        val money2 = Money.of(BigDecimal("12.00"))

        assertTrue(money1.isLessThan(money2))
    }

}