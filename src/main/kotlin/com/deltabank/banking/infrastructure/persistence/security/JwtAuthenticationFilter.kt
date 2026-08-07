package com.deltabank.banking.infrastructure.persistence.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
): OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ){
        val autoHeader = request.getHeader("Authorization")
        if (autoHeader != null && autoHeader.startsWith("Bearer ")){
            val token = autoHeader.substring(7)
            val authentication = jwtService.validateAndParse(token)
            if (authentication != null) {
                SecurityContextHolder.getContext().authentication = authentication
            }

        }
        filterChain.doFilter(request, response)
    }
}