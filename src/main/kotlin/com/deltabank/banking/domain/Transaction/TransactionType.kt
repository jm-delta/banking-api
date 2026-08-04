
package com.deltabank.banking.domain.transaction
import java.time.LocalDateTime
import com.deltabank.banking.domain.account.vo.Money

enum class TransactionType {
    DEPOSIT, WITHDRAWAL, TED_SENT, TED_RECEIVED
}


class Transaction(
    val id: Long? = null,
    val amount: Money,
    val type: TransactionType,
    val accountId: Long? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
)