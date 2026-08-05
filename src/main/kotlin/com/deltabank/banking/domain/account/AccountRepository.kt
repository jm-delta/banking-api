package com.deltabank.banking.domain.account
import com.deltabank.banking.domain.account.vo.AccountNumber

interface AccountRepository{
    fun save(account: Account): Account
    fun findById(id: Long): Account?
    fun existsByAccountNumber(accountNumber: AccountNumber): Boolean
    fun findAll(): List<Account>
}

