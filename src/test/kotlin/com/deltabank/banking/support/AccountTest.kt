package com.deltabank.banking.support
import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.transaction.Transaction
import com.deltabank.banking.domain.transaction.TransactionType
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.deltabank.banking.domain.shared.exception.InvalidAmountException


class AccountTest {

    @Test
    fun `should increase balance and record DEPOSIT transaction when depositing`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
        ("100")))

        account.deposit(Money.of(BigDecimal("50")))

        assertEquals(Money.of(BigDecimal("150")),account.balance)
        assertEquals(1, account.transactions.size)
        assertEquals(TransactionType.DEPOSIT, account.transactions.first().type)

    }

    @Test
    fun `should throw InvalidAmountException when deposit amount is not positive`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        assertFailsWith<InvalidAmountException>{
            account.deposit(Money.of(BigDecimal("0")))
        }

    }

    @Test
    fun`should decrease balance and record WITHDRAWAL transaction when withdrawing`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        account.withdraw(Money.of(BigDecimal("50")))
        assertEquals(Money.of(BigDecimal("50")),account.balance)
        assertEquals(TransactionType.WITHDRAWAL, account.transactions.first().type)

    }

    @Test
    fun `should throw InvalidAmountException when withdraw amount is not positive`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        assertFailsWith<InvalidAmountException>{
            account.withdraw(Money.of(BigDecimal("0")))
        }

    }

    @Test
    fun `should throw InsufficientBalanceException when balance is lower than withdraw amount`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        assertFailsWith<InsufficientBalanceException>{
            account.withdraw(Money.of(BigDecimal("150")))
        }

        assertEquals(Money.of(BigDecimal("100")),account.balance)
    }

    @Test
    fun`should decrease balance and record TED_SENT transaction when sending TED`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        account.sendTed(Money.of(BigDecimal("50")))
        assertEquals(Money.of(BigDecimal("50")),account.balance)
        assertEquals(TransactionType.TED_SENT, account.transactions.first().type)

        }

    @Test
    fun`should throw InvalidAmountException when TED amount is not positive`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        assertFailsWith<InvalidAmountException>{
            account.sendTed(Money.of(BigDecimal("0")))
        }
    }

    @Test
    fun`should throw InsufficientBalanceException when balance is lower than TED amount`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))


        assertFailsWith<InsufficientBalanceException>{
            account.sendTed(Money.of(BigDecimal("150")))
        }

        assertEquals(Money.of(BigDecimal("100")),account.balance)



    }

    @Test
    fun `should increase balance and record TED_RECEIVED transaction when receiving TED`(){
        val account = Account.create(holder = "user_1", accountNumber = AccountNumber("12345"), initialBalance = Money.of(
            BigDecimal
                ("100")))

        account.receiveTed(Money.of(BigDecimal("50")))

        assertEquals(Money.of(BigDecimal("150")),account.balance)
        assertEquals(1, account.transactions.size)
        assertEquals(TransactionType.TED_RECEIVED, account.transactions.first().type)
    }

    @Test
    fun `should throw InvalidAmountException when creating account with negative balance`(){
        assertFailsWith <InvalidAmountException>{
            Account.create(holder = "user_1",
                accountNumber = AccountNumber("12345"),
                initialBalance = Money.of(BigDecimal("-50")))
        }

    }

    @Test
    fun `should throw IllegalArgumentException when creating account with blank holder`(){
        assertFailsWith <IllegalArgumentException>{
            Account.create(holder = "",
                accountNumber = AccountNumber("12345"),
                initialBalance = Money.of(BigDecimal("50")))
        }

    }




}