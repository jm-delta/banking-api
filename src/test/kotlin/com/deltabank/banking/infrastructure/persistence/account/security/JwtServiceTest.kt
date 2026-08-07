package com.deltabank.banking.infrastructure.persistence.account.security

import com.deltabank.banking.infrastructure.persistence.security.JwtProperties
import com.deltabank.banking.infrastructure.persistence.security.JwtService
import junit.framework.TestCase.assertTrue
import org.hibernate.validator.internal.util.Contracts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class JwtServiceTest {


    private val properties = JwtProperties().apply {
        secret = "chave-secreta-gigante-apenas-para-os-testes-unitarios-rodarem"
        expirationMinutes = 60
    }
    private val jwtService = JwtService(properties)

    @Test
    fun `should generate a valid token and parse it successfully`() {

        val username = "admin"
        val roles = listOf("BANK_ADMIN")


        val token = jwtService.generateToken(username, roles)
        val authentication = jwtService.validateAndParse(token)


        assertNotNull(token)
        assertNotNull(authentication)
        assertEquals(username, authentication?.name)
        assertTrue(authentication?.authorities?.any { it.authority == "BANK_ADMIN" } == true)
    }

    @Test
    fun `should return null when parsing a tampered token`() {

        val token = jwtService.generateToken("operador", listOf("BANK_OPERATOR"))
        val tamperedToken = token + "a"


        val authentication = jwtService.validateAndParse(tamperedToken)


        assertNull(authentication)
    }
}