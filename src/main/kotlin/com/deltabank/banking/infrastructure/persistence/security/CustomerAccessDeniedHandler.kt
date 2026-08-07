package com.deltabank.banking.infrastructure.persistence.security
import com.deltabank.banking.infrastructure.persistence.web.ApiError
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

@Component
class CustomerAccessDeniedHandler(
    private val objectMapper: ObjectMapper
) : AccessDeniedHandler {

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        val apiError = ApiError(
            status = 403,
            code = "FORBIDDEN", // Mude para o seu Enum de ErrorCode se você estiver usando um
            message = "Você não tem permissão (role) para acessar este recurso.",
            path = request.requestURI
        )

        response.status = 403
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.writer.write(objectMapper.writeValueAsString(apiError))
    }
}
