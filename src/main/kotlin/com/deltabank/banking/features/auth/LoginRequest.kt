package com.deltabank.banking.features.auth

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
data class loginRequest(
    @field:NotBlank(message = "O usuário é obrigatório")
    @Schema(description = "Nome de usuario", example = "admin")
    val username: String?,

    @field:NotBlank(message = "A senha é obrigatória")
    @Schema(description = "Senha do usuário", example = "admin123")
    val password: String?
)