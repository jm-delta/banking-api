package com.deltabank.banking.support

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.resttestclient.TestRestTemplate
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.HttpStatus
import kotlin.test.assertEquals
import kotlin.test.assertTrue
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OpenApiIntegrationTest : IntegrationTestBase() {
@Autowired
lateinit var restTemplate: TestRestTemplate

@Test
fun`should expose api docs with correct title`(){
    val response = restTemplate.getForEntity("/v3/api-docs", String::class.java)

    assertEquals(HttpStatus.OK, response.statusCode)
    assertTrue(response.body!!.contains("Banking API"))
}

}