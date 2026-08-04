package com.deltabank.banking.infrastructure.persistence.account
import com.deltabank.banking.domain.account.AccountRepository
import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.AccountNumber
import org.springframework.stereotype.Repository

@Repository
class AccountRepositoryAdapter(
    private val jpaRepository: AccountJpaRepository
): AccountRepository {

    override fun save(account: Account): Account {
        val entity = account.toEntity()
        val savedEntity = jpaRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findById(id: Long): Account? {
        return jpaRepository.findById(id).map { it.toDomain() }.orElse(null)
    }

    override fun existsByAccountNumber(accountNumber: AccountNumber): Boolean {
        return jpaRepository.existsByAccountNumber(accountNumber.value)
    }

    override fun findAll(): List<Account> {
        return jpaRepository.findAll().map { it.toDomain() }
    }
}