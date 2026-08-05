package com.deltabank.banking.infrastructure.web
import jakarta.validation.constraints.NotNull
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.shared.exception.AccountNotFoundException
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.infrastructure.persistence.web.ErrorCode
import com.jayway.jsonpath.JsonPath
import jakarta.validation.Valid
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultMatcher
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class fakeController {
    @GetMapping("/test/not-found")
    fun notFound() {
        throw AccountNotFoundException(AccountNumber("12345"))
    }

    @GetMapping("/test/insufficient-balance")
    fun insufficientBalance() { throw InsufficientBalanceException("Saldo insuficiente")}

    @GetMapping("/test/generic")
    fun genericError() {
        throw RuntimeException("bank passoword has leaked!")
    }

    @PostMapping("/test/validation")
    fun validation(@Valid @RequestBody payload: DummyPayLoad) {
    }

    data class DummyPayLoad(@field:NotNull val name: String?)

    @WebMvcTest(controllers = [fakeController::class, GlobalExceptionHandler::class])
    class GlobalExceptionHandlerTest {
        @Autowired
        private lateinit var mockMvc: MockMvc

        @Test
        fun `should return 404 and correct ApiError when AccountNotFoundException is throw`() {
            mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound)
                .andExpect(jsonPath("$.code").value(ErrorCode.ACCOUNT_NOT_FOUND.name))
                .andExpect(jsonPath("$.status").value(404))
        }

        @Test
        fun `should return 422 and corect ApiError when InsufficientBalanceException is throw`() {
            mockMvc.perform(get("/test/insufficient-balance"))
                .andExpect(status().isUnprocessableEntity)
                .andExpect(jsonPath("$.code").value(ErrorCode.INSUFFICIENT_BALANCE.name))
        }

        @Test
        fun `should hide internal details and return 500 when generic Exception is throw`() {
            mockMvc.perform(get("/test/generic"))
                .andExpect(status().isInternalServerError)
                .andExpect(jsonPath("$.code").value(ErrorCode.INTERNAL_ERROR.name))
                .andExpect(jsonPath("$.message").value("Ocorreu um erro interno inesperado no servidor."))

        }

        @Test
        fun `should return 400 and field error when bean verification fail`() {
            mockMvc.perform(
                post("/test/validation")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}")
            )
                .andExpect(status().isBadRequest)
                .andExpect(jsonPath("$.code").value(ErrorCode.VALIDATION_ERROR.name))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"))
        }
    }
}