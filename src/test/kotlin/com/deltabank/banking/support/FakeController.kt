package com.deltabank.banking.support

import com.deltabank.banking.domain.shared.exception.AccountNotFoundException
import com.deltabank.banking.domain.shared.exception.InsufficientBalanceException
import com.deltabank.banking.domain.shared.exception.InvalidAmountException
import com.deltabank.banking.domain.shared.exception.SameAccountTransferException
import jakarta.validation.Valid
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import jakarta.validation.constraints.NotBlank
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.test.web.servlet.post


data class FakeRequest(
    @field:NotBlank val borrowername :String
)

@RestController
class FakeController {
    @GetMapping("/fake/account-not-found")
    fun fakeNotFoud(): Nothing = throw AccountNotFoundException("account not found")

    @GetMapping ("/fake/insufficient-balance")
    fun fakeInsufficientAccounts(): Nothing = throw InsufficientBalanceException("insufficient balance")

    @GetMapping("/fake/invalid-amount")
    fun fakeInvalidAmount(): Nothing = throw InvalidAmountException("invalid amount")

    @GetMapping ("/fake/same-account-transfer")
    fun fakeSameAccount(): Nothing = throw SameAccountTransferException("same account transfer")

    @PostMapping("/fake/validate")
    fun `fakeValidate`(@Valid @RequestBody request: FakeRequest): ResponseEntity<Void> =
        ResponseEntity.ok().build()

    @GetMapping("/fake/boom")
    fun`fakeExceptionNotMapping`(): Nothing = throw RuntimeException("boom")
}

@WebMvcTest(controllers = [FakeController::class])
class GlobalExceptionHandlerTest (@Autowired private val mockMvc: MockMvc) {

    @Test
    fun`should return 404 when account not found `() {
        mockMvc.get("/fake/account-not-found")
            .andExpect { status { isNotFound() }
                         jsonPath("$.code") { value("ACCOUNT_NOT_FOUND") }
            }
    }

   @Test
   fun `should return  422 when insufficient balance`() {
       mockMvc.get("/fake/insufficient-balance")
           .andExpect { status{isUnprocessableEntity()}
                        jsonPath("$.code") {value("INSUFFICIENT_BALANCE")}
           }

   }

    @Test
    fun `should return  422 when invalid amount`() {
        mockMvc.get("/fake/invalid-amount")
            .andExpect { status{isUnprocessableEntity()}
                jsonPath("$.code") {value("INVALID_AMOUNT")}
            }

    }

    @Test
    fun `should return  422 when same account transfer`() {
        mockMvc.get("/fake/same-account-transfer")
            .andExpect { status{isUnprocessableEntity()}
                jsonPath("$.code") {value("SAME_ACCOUNT_TRANSFER")}
            }

    }

    @Test
    fun`should return 400 with filed errors when borrower name is blank`(){
        mockMvc.post("/fake/validate"){
            contentType = MediaType.APPLICATION_JSON
            content = """{"borrowername": ""}"""
        }.andExpect {
            status { isBadRequest() }
        jsonPath("$.code") {value("VALIDATION_ERROR")}
            jsonPath("$.fieldErrors") {isNotEmpty()}
        }
    }

    @Test
    fun`should return 500 when exception not mapping`(){
        mockMvc.get("/fake/boom")
            .andExpect {
                status { isInternalServerError() }
                jsonPath("$.code") {value("INTERNAL_ERROR")}
            }

    }


}