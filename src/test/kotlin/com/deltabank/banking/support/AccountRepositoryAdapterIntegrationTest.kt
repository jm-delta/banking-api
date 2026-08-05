package com.deltabank.banking.support
import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.AccountRepository
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.Test
import java.math.BigDecimal
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse


class AccountRepositoryAdapterIntegrationTest: IntegrationTestBase() {

    @Autowired lateinit var accountrepository: AccountRepository

    @Test
    fun`should save and search accounts succesfly`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        val saved = accountrepository.save(account)
        val found = accountrepository.findById(saved.id!!)

        assertEquals("user_1", found?.holder)
        assertEquals("12345",found?.accountNumber?.value)
        assertEquals( Money.of(BigDecimal("100")),found?.balance,)
    }

    @Test
    fun`should return true when account already existy`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("56789"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        accountrepository.save(account)

        assertTrue(accountrepository.existsByAccountNumber(account.accountNumber))

    }

    @Test
    fun `should return false when account does not exist`(){
        assertFalse(accountrepository.existsByAccountNumber(AccountNumber("99999")))
    }


}