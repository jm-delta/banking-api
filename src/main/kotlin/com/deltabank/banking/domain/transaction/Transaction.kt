package com.deltabank.banking.domain.transaction

import com.deltabank.banking.domain.account.vo.Money
import java.time.LocalDateTime

data class Transaction(

    val id: Long? = null,
    val amount : Money,
    val type: TransactionType,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val accountId : Long? = null

)