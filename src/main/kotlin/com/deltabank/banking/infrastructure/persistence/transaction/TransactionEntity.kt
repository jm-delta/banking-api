package com.deltabank.banking.infrastructure.persistence.transaction

import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.transaction.Transaction
import com.deltabank.banking.infrastructure.persistence.account.AccountEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "transaction")

class TransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val amount: BigDecimal,

    @Column( nullable = false)
    val type: String,

    @Column (name= "created_at", nullable = false)
    val createdAt: LocalDateTime,

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    val account : AccountEntity

)








