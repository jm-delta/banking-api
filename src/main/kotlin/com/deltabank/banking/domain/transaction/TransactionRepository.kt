package com.deltabank.banking.domain.transaction

interface TransactionRepository {
    fun findById(id: Long): Transaction?
}