package com.deltabank.banking.domain.account.vo



    @JvmInline
    value class AccountNumber(val value: String){
        init{
            require(!value.isBlank()){
                "Account number cannot be blank"
            }
            require(value.length >= 5 ){
                "Account number must have at least 5 characters"
            }
            require(value.matches(Regex("[0-9]+"))) {
                "Account number must only contain numbers"
            }
        }
    }
