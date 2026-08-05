// src/main/kotlin/com/deltabank/banking/domain/shared/exception/DomainException.kt
package com.deltabank.banking.domain.shared.exception

import com.deltabank.banking.domain.account.vo.AccountNumber

sealed class DomainException(message: String) : RuntimeException(message)

class InvalidAmountException(message: String) : DomainException(message)
class InsufficientBalanceException(message: String) : DomainException(message)
class AccountNotFoundException(accountNumber: AccountNumber) :
    DomainException("Conta não encontrada para o número: ${accountNumber.value}")
class SameAccountTransferException(message: String) : DomainException(message)
class InvalidAccountNumberException(message: String) : DomainException(message)