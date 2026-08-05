package com.deltabank.banking.infrastructure.persistence.account

import com.deltabank.banking.domain.account.Account
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import java.math.BigDecimal


@Entity
@Table(name = "account")

class AccountEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val holder: String,

    @Column(name= "account_number", nullable = false)
    val accountNumber: String,

    @Column (nullable = false)
    val balance : BigDecimal,


    )




