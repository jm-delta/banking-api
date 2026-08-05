package com.deltabank.banking.infrastructure.persistence.transaction

import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.domain.transaction.Transaction
import com.deltabank.banking.domain.transaction.TransactionType
import com.deltabank.banking.infrastructure.persistence.account.AccountEntity


fun TransactionEntity.toDomain(): Transaction {
    return Transaction(id = this.id, amount = Money.of(this.amount), type = TransactionType.valueOf(this.type), createdAt = this.createdAt, accountId = this.account.id)

}
fun Transaction.toEntity(account: AccountEntity): TransactionEntity = TransactionEntity(
    id = this.id,
    amount = this.amount.amount,
    type = this.type.name,
    createdAt = this.createdAt,
    account = account
)