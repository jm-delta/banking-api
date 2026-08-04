
package com.deltabank.banking.infrastructure.persistence.account

import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.Money
import com.deltabank.banking.infrastructure.persistence.transaction.toDomain
import com.deltabank.banking.infrastructure.persistence.transaction.toEntity

fun AccountEntity.toDomain(): Account {
    return Account.restore(
        id = this.id!!,
        holder = this.holder,
        accountNumber = AccountNumber(this.accountNumber),
        balance = Money.of(this.balance),
        transactions = this.transactions.map { it.toDomain() }
    )
}

fun Account.toEntity(): AccountEntity {
    val entity = AccountEntity(
        id = this.id,
        holder = this.holder,
        accountNumber = this.accountNumber.value,
        balance = this.balance.amount
    )

    // Associa as transações com referência para a entidade pai (AccountEntity)
    val transactionEntities = this.transactions.map { transaction ->
        transaction.toEntity(accountEntity = entity)
    }.toMutableList()

    entity.transactions.addAll(transactionEntities)
    return entity
}