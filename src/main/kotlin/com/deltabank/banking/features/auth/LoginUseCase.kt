package com.deltabank.banking.features.auth

import com.deltabank.banking.infrastructure.persistence.security.JwtProperties
import com.deltabank.banking.infrastructure.persistence.security.JwtService
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service

@Service
class LoginUseCase(
    private val userDetailsService: UserDetailsService,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val jwtProperties: JwtProperties
) {

    fun execute(request: loginRequest): LoginResponse {

        val userDetails = try {
            userDetailsService.loadUserByUsername(request.username!!)
        } catch (e: Exception) {
            throw BadCredentialsException("Usuário ou senha inválidos")
        }


        if (!passwordEncoder.matches(request.password, userDetails.password)) {
            throw BadCredentialsException("Usuário ou senha inválidos")
        }

        // 3. Pega as roles e gera o token
        val roles = userDetails.authorities.map { it.authority }
        val token = jwtService.generateToken(userDetails.username, roles)


        return LoginResponse(
            accessToken = token,
            expiresIn = jwtProperties.expirationMinutes * 60,
            roles = roles
        )
    }
}