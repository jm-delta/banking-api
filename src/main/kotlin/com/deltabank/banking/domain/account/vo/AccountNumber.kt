package com.deltabank.banking.domain.account.vo

import com.deltabank.banking.domain.shared.exception.InvalidAccountNumberException

@JvmInline
value class AccountNumber(val value: String) {
    init {
        if (value.isBlank()) {
            throw InvalidAccountNumberException("Account number cannot be blank")
        }
        if (!value.matches(Regex("^[0-9]+\$"))) {
            throw InvalidAccountNumberException("Account number must contain only digits")
        }
        if (value.length < 5) {
            throw InvalidAccountNumberException("Account number must have at least 5 digits")
        }
    }
}