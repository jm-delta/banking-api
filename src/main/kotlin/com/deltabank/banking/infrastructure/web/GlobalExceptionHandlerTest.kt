package com.deltabank.banking.infrastructure.web

import com.deltabank.banking.domain.shared.exception.AccountNotFoundException
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.shared.exception.InvalidAmountException
import com.deltabank.banking.domain.shared.exception.SameAccountTransferException
import jakarta.servlet.http.HttpServletRequest
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException

@RestControllerAdvice
class GlobalExceptionHandlerTest {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(AccountNotFoundException::class)
    fun handleNotfound(ex: AccountNotFoundException, request: HttpServletRequest):
            ResponseEntity<ApiError> {
        log.warn("account not found: {}", ex.message)
        val body = ApiError(
            status = HttpStatus.NOT_FOUND.value(),
            code = ErrorCode.ACCOUNT_NOT_FOUND.name,
            message = ex.message ?: "404 Not Found",
            path = request.requestURI
        )
        return ResponseEntity(body, HttpStatus.NOT_FOUND)
    }


    @ExceptionHandler(InsufficientBalanceException::class)
    fun handleInsufficient(ex: InsufficientBalanceException, request: HttpServletRequest):
            ResponseEntity<ApiError> {
        log.warn("insufficient balance: {}", ex.message)
        val body = ApiError(
            status = HttpStatus.UNPROCESSABLE_ENTITY.value(),
            code = ErrorCode.INSUFFICIENT_BALANCE.name,
            message = ex.message ?: "422 Unprocessable Entity",
            path = request.requestURI
        )
        return ResponseEntity(body, HttpStatus.UNPROCESSABLE_ENTITY)
    }


    @ExceptionHandler(InvalidAmountException::class)
    fun handleInvalid(ex: InvalidAmountException, request: HttpServletRequest):
            ResponseEntity<ApiError> {
        log.warn("amount invalid: {}", ex.message)
        val body = ApiError(
            status = HttpStatus.UNPROCESSABLE_ENTITY.value(),
            code = ErrorCode.INVALID_AMOUNT.name,
            message = ex.message ?: "422 Unprocessable Entity",
            path = request.requestURI
        )
        return ResponseEntity(body, HttpStatus.UNPROCESSABLE_ENTITY)
    }

    @ExceptionHandler(SameAccountTransferException::class)
    fun handleSameAccount(ex: SameAccountTransferException, request: HttpServletRequest):
            ResponseEntity<ApiError> {
        log.warn("same account: {}", ex.message)
        val body = ApiError(
            status = HttpStatus.UNPROCESSABLE_ENTITY.value(),
            code = ErrorCode.SAME_ACCOUNT_TRANSFER.name,
            message = ex.message ?: "422 Unprocessable Entity",
            path = request.requestURI
        )
        return ResponseEntity(body, HttpStatus.UNPROCESSABLE_ENTITY)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException, request: HttpServletRequest):
            ResponseEntity<ApiError> {
        val fieldErrors = ex.bindingResult.fieldErrors.map {
            ApiError.FieldError(field = it.field, message = it.defaultMessage ?: "invalid")
        }
        val body = ApiError(
            status = HttpStatus.BAD_REQUEST.value(),
            code = ErrorCode.VALIDATION_ERROR.name,
            message = "400 Bad Request",
            path = request.requestURI,
            fieldErrors = fieldErrors
        )
        return ResponseEntity.badRequest().body(body)
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex:Exception, request: HttpServletRequest):
            ResponseEntity<ApiError> {
        log.error("500 Internal Server Error", ex)
        val body = ApiError(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            code = ErrorCode.INTERNAL_ERROR.name,
            message = "unexpected error",
            path = request.requestURI
        )
        return ResponseEntity.internalServerError().body(body)
    }


}