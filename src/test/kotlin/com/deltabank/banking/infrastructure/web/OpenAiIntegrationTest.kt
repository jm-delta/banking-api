package com.deltabank.banking.infrastructure.web

import kotlin.test.assertTrue
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenAiIntegrationTest {
    @Autowired
    private lateinit var restTemplate: TestRestTemplate
    @Test
    fun `should load openapi docs successfully with expcet title`(){
        val response = restTemplate.getForEntity("/v3/api-docs", String::class.java)
        assertEquals(HttpStatus.OK, response.statusCode)
       assertTrue(response.body?.contains("Banking API") == true)
    }
}