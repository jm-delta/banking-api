package com.deltabank.banking.infrastructure.web

import com.deltabank.banking.infrastructure.persistence.security.JwtService
import kotlin.test.assertTrue
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import kotlin.test.Test
import kotlin.test.assertEquals
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = [
        "spring.datasource.url=jdbc:postgresql://localhost:5432/banking_db",
        "spring.datasource.username=postgres",
        "spring.datasource.password=postgres"
    ]
)
class OpenAiIntegrationTest{
    @MockBean
    private lateinit var jwtService: JwtService
    @Autowired
    private lateinit var restTemplate: TestRestTemplate
    @Test
    fun `should load openapi docs successfully with expcet title`(){
        val response = restTemplate.getForEntity("/v3/api-docs", String::class.java)
        assertEquals(HttpStatus.OK, response.statusCode)
       assertTrue(response.body?.contains("Banking API") == true)
    }
}