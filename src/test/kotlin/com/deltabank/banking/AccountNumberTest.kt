package com.deltabank.banking

import com.deltabank.banking.domain.account.vo.AccountNumber
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertEquals


class AccountNumberTest {

    @Test
    fun `should reject blank value`(){
        assertFailsWith<IllegalArgumentException> { AccountNumber("") }
    }

    @Test
    fun `should reject value with letters`(){
        assertFailsWith<IllegalArgumentException> { AccountNumber("abc12") }
    }

    @Test
    fun `should reject value less than 5 `(){
        assertFailsWith<IllegalArgumentException> { AccountNumber("1234") }
    }

    @Test
    fun `should accept valid values`(){
        val accountNumber = AccountNumber("12345")

        assertEquals("12345", accountNumber.value)
    }
}