// src/main/kotlin/com/deltabank/banking/infrastructure/persistence/transaction/TransactionEntity.kt
package com.deltabank.banking.infrastructure.persistence.transaction

import com.deltabank.banking.infrastructure.persistence.account.AccountEntity
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "transaction")
class TransactionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, precision = 15, scale = 2)
    val amount: BigDecimal,

    @Column(nullable = false)
    val type: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    var account: AccountEntity? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime
)