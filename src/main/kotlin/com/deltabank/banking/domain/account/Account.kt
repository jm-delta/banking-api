
package com.deltabank.banking.domain.account

import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.shared.exception.InvalidAmountException
import com.deltabank.banking.domain.transaction.Transaction
import com.deltabank.banking.domain.transaction.TransactionType

class Account private constructor(
    val id: Long?,
    val holder: String,
    val accountNumber: AccountNumber,
    var balance: Money,
    transactions: List<Transaction> = emptyList()
) {
    private val _transactions: MutableList<Transaction> = transactions.toMutableList()

    val transactions: List<Transaction>
        get() = _transactions.toList()

    companion object {
        fun create(holder: String, accountNumber: AccountNumber, initialBalance: Money = Money.ZERO): Account {
            if (holder.isBlank()) throw IllegalArgumentException("Holder cannot be blank")
            if (initialBalance.isNegativeOrZero() && initialBalance != Money.ZERO) {
                throw InvalidAmountException("Initial balance cannot be negative")
            }
            return Account(id = null, holder = holder, accountNumber = accountNumber, balance = initialBalance)
        }

        fun restore(id: Long, holder: String, accountNumber: AccountNumber, balance: Money, transactions: List<Transaction>): Account {
            return Account(id, holder, accountNumber, balance, transactions)
        }
    }

    fun deposit(amount: Money) {
        if (amount.isNegativeOrZero()) {
            throw InvalidAmountException("Deposit amount must be greater than zero")
        }
        this.balance += amount
        addTransaction(amount, TransactionType.DEPOSIT)
    }

    fun withdraw(amount: Money) {
        if (amount.isNegativeOrZero()) {
            throw InvalidAmountException("Withdrawal amount must be greater than zero")
        }
        if (this.balance.isLessThan(amount)) {
            throw InsufficientBalanceException("Insufficient balance for withdrawal")
        }
        // Aqui corrigimos o bug histórico: subtraindo o valor corretamente!
        this.balance -= amount
        addTransaction(amount, TransactionType.WITHDRAWAL)
    }

    fun sendTed(amount: Money) {
        if (amount.isNegativeOrZero()) {
            throw InvalidAmountException("TED amount must be greater than zero")
        }
        if (this.balance.isLessThan(amount)) {
            throw InsufficientBalanceException("Insufficient balance to send TED")
        }
        this.balance -= amount
        addTransaction(amount, TransactionType.TED_SENT)
    }

    fun receiveTed(amount: Money) {
        if (amount.isNegativeOrZero()) {
            throw InvalidAmountException("Received TED amount must be greater than zero")
        }
        this.balance += amount
        addTransaction(amount, TransactionType.TED_RECEIVED)
    }

    private fun addTransaction(amount: Money, type: TransactionType) {
        _transactions.add(Transaction(amount = amount, type = type, accountId = this.id))
    }
}