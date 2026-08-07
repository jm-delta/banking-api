package com.deltabank.banking.infrastructure.persistence.security

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "banking.security.jwt")
class JwtProperties {
    lateinit var secret: String
    var expirationMinutes: Long = 60
}
