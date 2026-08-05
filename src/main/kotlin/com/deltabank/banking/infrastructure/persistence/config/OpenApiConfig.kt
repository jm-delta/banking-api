package com.deltabank.banking.infrastructure.config
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

    @Bean
    fun bankingOpenApi(): OpenAPI {
        return OpenAPI().apply {
            info = Info().apply {
                title = "Banking API"
                version = "v1"
                description = "Learning banking API — hexagonal architecture + feature slices"
                contact = Contact().apply {
                    name = "Delta Global Bank"
                    email = "dev@deltaglobalbank.com.br"
                }
            }
        }
    }
}