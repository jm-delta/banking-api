package com.deltabank.banking.account.vo

import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.shared.exception.InvalidAmountException
import com.deltabank.banking.domain.transaction.TransactionType
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountTest {

    private fun createValidAccount(): Account {
        return Account.create("John Doe", AccountNumber("12345"))
    }

    @Test
    fun `should fail create when holder is blank or initial balance is negative`() {
        assertThrows<IllegalArgumentException> {
            Account.create("   ", AccountNumber("12345"))
        }

        assertThrows<InvalidAmountException> {
            Account.create("John Doe", AccountNumber("12345"), Money.of("-10.00"))
        }
    }

    @Test
    fun `should increase balance and create DEPOSIT transaction when deposit is called`() {
        val account = createValidAccount()

        account.deposit(Money.of("100.00"))

        assertEquals(Money.of("100.00"), account.balance)
        assertEquals(1, account.transactions.size)
        assertEquals(TransactionType.DEPOSIT, account.transactions.first().type)
        assertEquals(Money.of("100.00"), account.transactions.first().amount)
    }

    @Test
    fun `should throw InvalidAmountException when deposit amount is zero or negative`() {
        val account = createValidAccount()

        assertThrows<InvalidAmountException> {
            account.deposit(Money.ZERO)
        }
    }

    @Test
    fun `should decrease balance and create WITHDRAWAL transaction when withdraw is called`() {
        val account = Account.create("John Doe", AccountNumber("12345"), Money.of("200.00"))

        account.withdraw(Money.of("50.00"))

        // A prova final de que o bug histórico foi resolvido!
        assertEquals(Money.of("150.00"), account.balance)
        assertEquals(1, account.transactions.size)
        assertEquals(TransactionType.WITHDRAWAL, account.transactions.first().type)
    }

    @Test
    fun `should throw InsufficientBalanceException when balance is lower than amount`() {
        val account = Account.create("John Doe", AccountNumber("12345"), Money.of("50.00"))

        assertThrows<InsufficientBalanceException> {
            account.withdraw(Money.of("100.00"))
        }

        // Garante que o saldo não foi alterado na tentativa falha
        assertEquals(Money.of("50.00"), account.balance)
        assertEquals(0, account.transactions.size)
    }

    @Test
    fun `should decrease balance and create TED_SENT transaction when sendTed is called`() {
        val account = Account.create("John Doe", AccountNumber("12345"), Money.of("100.00"))

        account.sendTed(Money.of("100.00"))

        assertEquals(Money.ZERO, account.balance)
        assertEquals(TransactionType.TED_SENT, account.transactions.first().type)
    }

    @Test
    fun `should increase balance and create TED_RECEIVED transaction when receiveTed is called`() {
        val account = createValidAccount()

        account.receiveTed(Money.of("500.00"))

        assertEquals(Money.of("500.00"), account.balance)
        assertEquals(TransactionType.TED_RECEIVED, account.transactions.first().type)
    }
}