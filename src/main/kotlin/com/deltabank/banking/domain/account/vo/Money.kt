package com.deltabank.banking.domain.account.vo

import java.math.BigDecimal
import java.math.RoundingMode

@JvmInline
value class Money private constructor(val amount: BigDecimal) {
    companion object {
        fun of (value: BigDecimal): Money = Money(value.setScale(2, RoundingMode.HALF_EVEN))
        fun of (value: String): Money = of(BigDecimal(value))
        val ZERO = of(BigDecimal.ZERO)
    }
    operator fun plus(other: Money)= of(this.amount + other.amount)
    operator fun minus(other: Money)= of(this.amount - other.amount)
    fun isPositive() = this.amount > BigDecimal.ZERO
    fun isNegativeOrZero() = this.amount <= BigDecimal.ZERO
    fun isLessThan(other: Money) = this.amount < other.amount
    fun isGreaterThanOrEqualTo(other: Money) = this.amount >= other.amount
}