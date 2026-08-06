package com.deltabank.banking.infrastructure.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.Contact


@Configuration
class OpenApiConfig {
    @Bean
    fun bankingOpenApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("Banking API")
                .version("v1")
                .description("Learning banking API — hexagonal architecture + feature slices")
                .contact(Contact().name("Delta Global Bank").email("dev@deltaglobalbank.com.br"))
        )

}