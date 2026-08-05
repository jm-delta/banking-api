package com.deltabank.banking.infrastructure.persistence.transaction

import org.springframework.data.jpa.repository.JpaRepository

interface TransactionJpaRepository : JpaRepository<TransactionEntity, Long>

