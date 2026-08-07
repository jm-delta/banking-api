package com.deltabank.banking.infrastructure.persistence.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(private val properties: JwtProperties) {

    private val key: SecretKey = Keys.hmacShaKeyFor(properties.secret.toByteArray())

    fun generateToken(username: String, roles: List<String>): String {
        val now = Date()
        val expirationDate = Date(now.time + properties.expirationMinutes * 60 * 1000)

        return Jwts.builder()
            .subject(username)
            .claim("roles", roles)
            .issuedAt(now)
            .expiration(expirationDate)
            .signWith(key)
            .compact()
    }

    fun validateAndParse(token: String): Authentication? {
        return try {
            val claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload

            val username = claims.subject

            @Suppress("UNCHECKED_CAST")
            val roles = claims["roles"] as List<String>
            val authorities = roles.map { SimpleGrantedAuthority(it) }

            UsernamePasswordAuthenticationToken(username, null, authorities)
        } catch (e: Exception) {
            null
        }
    }
}