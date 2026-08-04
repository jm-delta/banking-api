package com.deltabank.banking.infrastructure.persistence.account
import com.deltabank.banking.infrastructure.persistence.transaction.TransactionEntity
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name= "account")
class AccountEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false)
    val holder: String,
    @Column(name = "account_number", nullable = false, unique = true)

    val accountNumber: String,

    @Column(nullable = false, precision = 15, scale = 2)
    val balance: BigDecimal,

    @OneToMany(mappedBy = "account", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    val transactions: MutableList<TransactionEntity> = mutableListOf()
)
