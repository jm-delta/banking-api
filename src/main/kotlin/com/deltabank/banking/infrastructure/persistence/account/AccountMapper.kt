package com.deltabank.banking.infrastructure.persistence.account

import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.domain.transaction.Transaction

fun AccountEntity.toDomain(transactions: List<Transaction> = emptyList()): Account {
    return Account.restore(id = this.id!!, holder = this.holder, accountNumber = AccountNumber((this.accountNumber)), balance = Money.of(this.balance), _transactions = transactions.toMutableList())

}

fun Account.toEntity(): AccountEntity = AccountEntity(
    id = this.id,
    holder = this.holder,
    accountNumber = this.accountNumber.value,
    balance = this.balance.amount
)