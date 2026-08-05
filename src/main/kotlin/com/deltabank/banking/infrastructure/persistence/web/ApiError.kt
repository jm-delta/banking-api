package com.deltabank.banking.infrastructure.persistence.web
import java.time.OffsetDateTime

data class ApiError(
    val status: Int,
    val code: String,
    val message: String,
    val path: String,
    val timestamp: OffsetDateTime = OffsetDateTime.now(),
    val fieldErrors: List<FieldError> = emptyList()
) {
    data class FieldError(val field: String, val message: String)
}