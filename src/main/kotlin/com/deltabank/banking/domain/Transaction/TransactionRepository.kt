// src/main/kotlin/com/deltabank/banking/domain/transaction/TransactionRepository.kt
package com.deltabank.banking.domain.transaction

interface TransactionRepository {
    fun findById(id: Long): Transaction?
}