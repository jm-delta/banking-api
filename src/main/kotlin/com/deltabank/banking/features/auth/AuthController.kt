package com.deltabank.banking.features.auth


import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Endpoint de autenticacao e geração de tokens")
class AuthController (
    private val loginUseCase: LoginUseCase,
) {
    @PostMapping
    @Operation(summary = "Realizar login", description = "Autentica o usuario e retorna um token jwt")
    fun login(@Valid @RequestBody loginRequest: loginRequest): ResponseEntity<LoginResponse> {
        val response = loginUseCase.execute(loginRequest)
        return ResponseEntity.ok(response)
    }
}