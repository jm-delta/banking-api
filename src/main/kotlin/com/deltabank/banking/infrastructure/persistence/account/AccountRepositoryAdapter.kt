package com.deltabank.banking.infrastructure.persistence.account

import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.AccountRepository
import com.deltabank.banking.domain.account.vo.AccountNumber
import org.springframework.stereotype.Repository

@Repository
class AccountRepositoryAdapter (private val jpa: AccountJpaRepository):
    AccountRepository {

    override fun save(account: Account): Account =
        jpa.save(account.toEntity()).toDomain()

    override fun findById(id: Long): Account? =
        jpa.findById(id).orElse(null)?.toDomain()

    override fun existsByAccountNumber(accountNumber: AccountNumber): Boolean =
        jpa.existsByAccountNumber(accountNumber.value)

    override fun findAll(): List<Account> =
        jpa.findAll().map { it.toDomain() }



        }