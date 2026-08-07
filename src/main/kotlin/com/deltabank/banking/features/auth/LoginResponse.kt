package com.deltabank.banking.features.auth

import io.swagger.v3.oas.annotations.media.Schema

data class LoginResponse(
    @Schema(description = "Token de acesso JWT")
    val accessToken: String,

    @Schema(description = "Tipo do token", example = "Bearer")
    val tokenType: String = "Bearer",

    @Schema(description = "Tempo de expiração em segundos")
    val expiresIn: Long,

    @Schema(description = "Permissões do usuário")
    val roles: List<String>
)