package com.deltabank.banking.account.vo

import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.shared.exception.InvalidAccountNumberException
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountNumberTest {

    @Test
    fun `should throw InvalidAccountNumberException when blank`() {
        assertThrows<InvalidAccountNumberException> {
            AccountNumber("   ")
        }
    }

    @Test
    fun `should throw InvalidAccountNumberException when contains letters`() {
        assertThrows<InvalidAccountNumberException> {
            AccountNumber("1234A")
        }
    }

    @Test
    fun `should throw InvalidAccountNumberException when length is less than 5`() {
        assertThrows<InvalidAccountNumberException> {
            AccountNumber("1234")
        }
    }

    @Test
    fun `should create AccountNumber when valid`() {
        val accountNumber = AccountNumber("12345")
        assertEquals("12345", accountNumber.value)
    }
}