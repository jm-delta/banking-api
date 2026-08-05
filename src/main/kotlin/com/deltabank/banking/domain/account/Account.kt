package com.deltabank.banking.domain.account
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.shared.exception.InvalidAmountException
import com.deltabank.banking.domain.transaction.Transaction
import com.deltabank.banking.domain.transaction.TransactionType

class Account private constructor(
    val id: Long?,
    val holder : String,
    val accountNumber: AccountNumber,
    balance : Money,
    private val _transactions: MutableList<Transaction>
){
    var balance : Money = balance
        private set

    val transactions: List<Transaction> get() = _transactions.toList()




    fun deposit(amount: Money) {
        if (!amount.isPositive()) {
            throw InvalidAmountException("Aumont must be positive ")
        }
        balance = balance + amount
        _transactions.add(Transaction(type = TransactionType.DEPOSIT, amount = amount, accountId = id))

    }

    fun receiveTed(amount: Money) {
        if (!amount.isPositive()) {
            throw InvalidAmountException("Aumont must be positive ")
        }
        balance = balance + amount
        _transactions.add(Transaction(type = TransactionType.TED_RECEIVED, amount = amount, accountId = id))
    }

    fun sendTed(amount: Money) {
        if (!amount.isPositive()) {
            throw InvalidAmountException("The amount must not be less than 0 ")
        }
        if (balance.isLessThan(amount)) {
            throw InsufficientBalanceException ("Balance must be less than the amount ")
        }
        balance = balance - amount
        _transactions.add(Transaction(type = TransactionType.TED_SENT, amount = amount, accountId = id))
    }

    fun withdraw(amount: Money) {
        if (!amount.isPositive()) {
            throw InvalidAmountException("The amount must not be less than 0 ")
        }
        if (balance.isLessThan(amount)) {
            throw InsufficientBalanceException ("Balance must be less than the amount ")
        }
        balance = balance - amount
        _transactions.add(Transaction(type = TransactionType.WITHDRAWAL,amount = amount, accountId = id ))
    }


    companion object {
        fun create(holder: String, accountNumber: AccountNumber, initialBalance: Money): Account {
           if( initialBalance.isLessThan(Money.ZERO)){
              throw InvalidAmountException("The initial balance must not be less than zero")
           }
            require(!holder.isBlank()){
                "Holder $holder can not be blank"
            }
            return Account(
                id = null,
                holder = holder,
                accountNumber = accountNumber,
                balance = initialBalance,
                _transactions = mutableListOf(),

            )
        }
        fun restore (
            id : Long,
            holder : String,
            accountNumber: AccountNumber,
            balance : Money,
            _transactions: MutableList<Transaction>): Account {

            return Account(
                id = id,
                holder = holder,
                accountNumber = accountNumber,
                balance = balance,
                _transactions = _transactions ,
            )
        }






        }

    }

