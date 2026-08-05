package com.deltabank.banking.infrastructure.persistence.account

import org.springframework.data.jpa.repository.JpaRepository

interface AccountJpaRepository : JpaRepository<AccountEntity, Long> {
    fun existsByAccountNumber(accountNumber: String): Boolean
}