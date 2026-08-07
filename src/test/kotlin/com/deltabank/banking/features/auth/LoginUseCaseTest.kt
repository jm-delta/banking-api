package com.deltabank.banking.features.auth

import com.deltabank.banking.infrastructure.persistence.security.JwtProperties
import com.deltabank.banking.infrastructure.persistence.security.JwtService
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.anyList
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class LoginUseCaseTest {

    private val userDetailsService = mock(UserDetailsService::class.java)
    private val passwordEncoder = mock(PasswordEncoder::class.java)
    private val jwtService = mock(JwtService::class.java)
    private val jwtProperties = mock(JwtProperties::class.java)

    private val loginUseCase = LoginUseCase(userDetailsService, passwordEncoder, jwtService, jwtProperties)

    @Test
    fun `should return LoginResponse when credentials are valid`() {

        val request = loginRequest("admin", "senha123")
        val mockUser = User("admin", "senha-criptografada", emptyList())

        `when`(userDetailsService.loadUserByUsername("admin")).thenReturn(mockUser)
        `when`(passwordEncoder.matches("senha123", "senha-criptografada")).thenReturn(true)
        `when`(jwtService.generateToken(anyString(), anyList())).thenReturn("token-falso")
        `when`(jwtProperties.expirationMinutes).thenReturn(60)


        val response = loginUseCase.execute(request)


        assertNotNull(response)
        assertEquals("token-falso", response.accessToken)
    }

    @Test
    fun `should throw BadCredentialsException when password is incorrect`() {

        val request = loginRequest("admin", "senha-errada")
        val mockUser = User("admin", "senha-criptografada", emptyList())

        `when`(userDetailsService.loadUserByUsername("admin")).thenReturn(mockUser)

        `when`(passwordEncoder.matches("senha-errada", "senha-criptografada")).thenReturn(false)


        assertThrows<BadCredentialsException> {
            loginUseCase.execute(request)
        }
    }
}