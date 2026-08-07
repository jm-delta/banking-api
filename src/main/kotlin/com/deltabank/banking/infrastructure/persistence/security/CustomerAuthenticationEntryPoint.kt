package com.deltabank.banking.infrastructure.persistence.security

import com.deltabank.banking.infrastructure.persistence.web.ApiError
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component

@Component
class CustomerAuthenticationEntryPoint(
    private val objectMapper: ObjectMapper
) : AuthenticationEntryPoint {

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        val apiError = ApiError(
            status = 401,
            code = "UNAUTHORIZED",
            message = "Token ausente ou inválido. Faça login para acessar esse recurso.",
            path = request.requestURI
        )

        response.status = 401
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.writer.write(objectMapper.writeValueAsString(apiError))
    }
}