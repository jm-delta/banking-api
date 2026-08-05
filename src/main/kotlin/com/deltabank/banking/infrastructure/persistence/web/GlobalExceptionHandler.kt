package com.deltabank.banking.infrastructure.web
import com.deltabank.banking.domain.shared.exception.AccountNotFoundException
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.shared.exception.InvalidAmountException
import com.deltabank.banking.domain.shared.exception.SameAccountTransferException
import com.deltabank.banking.infrastructure.persistence.web.ApiError
import com.deltabank.banking.infrastructure.persistence.web.ErrorCode
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)


    @ExceptionHandler(InsufficientBalanceException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    fun handleInsufficientBalance(ex: InsufficientBalanceException, request: HttpServletRequest): ApiError {
        return buildError(HttpStatus.UNPROCESSABLE_ENTITY.value(), ErrorCode.INSUFFICIENT_BALANCE, ex.message ?: "Saldo insuficiente", request.requestURI)
    }

    @ExceptionHandler(InvalidAmountException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    fun handleInvalidAmount(ex: InvalidAmountException, request: HttpServletRequest): ApiError {
        return buildError(HttpStatus.UNPROCESSABLE_ENTITY.value(), ErrorCode.INVALID_AMOUNT, ex.message ?: "Valor inválido", request.requestURI)
    }

    @ExceptionHandler(SameAccountTransferException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    fun handleSameAccountTransfer(ex: SameAccountTransferException, request: HttpServletRequest): ApiError {
        return buildError(HttpStatus.UNPROCESSABLE_ENTITY.value(), ErrorCode.SAME_ACCOUNT_TRANSFER, ex.message ?: "Transferência para a mesma conta não permitida", request.requestURI)
    }


    @ExceptionHandler(AccountNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleAccountNotFound(ex: AccountNotFoundException, request: HttpServletRequest): ApiError {
        return buildError(HttpStatus.NOT_FOUND.value(), ErrorCode.ACCOUNT_NOT_FOUND, ex.message ?: "Conta não encontrada", request.requestURI)
    }


    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidationErrors(ex: MethodArgumentNotValidException, request: HttpServletRequest): ApiError {
        val fieldErrors = ex.bindingResult.fieldErrors.map {
            ApiError.FieldError(it.field, it.defaultMessage ?: "Campo inválido")
        }
        logger.warn("Erro de validação no payload: ${request.requestURI}")
        return ApiError(
            status = HttpStatus.BAD_REQUEST.value(),
            code = ErrorCode.VALIDATION_ERROR.name,
            message = "Erro na validação dos dados enviados",
            path = request.requestURI,
            fieldErrors = fieldErrors
        )
    }


    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleGenericException(ex: Exception, request: HttpServletRequest): ApiError {

        logger.error("Erro interno inesperado: ", ex)


        return buildError(HttpStatus.INTERNAL_SERVER_ERROR.value(), ErrorCode.INTERNAL_ERROR, "Ocorreu um erro interno inesperado no servidor.", request.requestURI)
    }


    private fun buildError(status: Int, code: ErrorCode, message: String, path: String): ApiError {
        return ApiError(status = status, code = code.name, message = message, path = path)
    }
}