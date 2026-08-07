package com.deltabank.banking.infrastructure.persistence.security

import com.deltabank.banking.features.auth.loginRequest
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController


@RestController
class SecurityTestController {
    @GetMapping("/test/admin-only")
    @PreAuthorize("hasRole('BANK_ADMIN')")
    fun adminOnly() = "Acesso Liberado"
}

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SecurityIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var jwtService: JwtService

    @Test
    fun `should allow access to swagger without token`() {
        mockMvc.perform(get("/swagger-ui/index.html"))
            .andExpect(status().is2xxSuccessful)
    }

    @Test
    fun `should return 401 Unauthorized and correct ApiError when accessing protected route without token`() {
        mockMvc.perform(get("/test/admin-only"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
            .andExpect(jsonPath("$.message").exists())
    }

    @Test
    fun `should authenticate successfully and return jwt token`() {

        val request = loginRequest("admin", "admin123")

        mockMvc.perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.accessToken").exists())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.roles[0]").value("ROLE_BANK_ADMIN"))
    }

    @Test
    fun `should return 403 Forbidden and correct ApiError when user lacks required role`() {

        val operatorToken = jwtService.generateToken("operador", listOf("ROLE_BANK_OPERATOR"))

        mockMvc.perform(
            get("/test/admin-only")
                .header("Authorization", "Bearer $operatorToken")
        )
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.status").value(403))
            .andExpect(jsonPath("$.code").value("FORBIDDEN"))
            .andExpect(jsonPath("$.message").exists())
    }
}