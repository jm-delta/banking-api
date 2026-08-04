// src/main/kotlin/com/deltabank/banking/domain/shared/exception/DomainException.kt
package com.deltabank.banking.domain.shared.exception

sealed class DomainException(message: String) : RuntimeException(message)

class InvalidAmountException(message: String) : DomainException(message)
class InsufficientBalanceException(message: String) : DomainException(message)
class AccountNotFoundException(message: String) : DomainException(message)
class SameAccountTransferException(message: String) : DomainException(message)
class InvalidAccountNumberException(message: String) : DomainException(message)