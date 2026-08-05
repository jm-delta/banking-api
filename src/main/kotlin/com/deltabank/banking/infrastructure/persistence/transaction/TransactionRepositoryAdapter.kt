package com.deltabank.banking.infrastructure.persistence.transaction
import com.deltabank.banking.domain.transaction.Transaction
import com.deltabank.banking.domain.transaction.TransactionRepository
import org.springframework.stereotype.Repository

@Repository
class TransactionRepositoryAdapter(private val jpa: TransactionJpaRepository) : TransactionRepository {
    override fun findById(id:Long): Transaction? =
        jpa.findById(id).orElse(null)?.toDomain()
}