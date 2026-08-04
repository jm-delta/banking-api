package com.deltabank.banking.infrastructure.persistence.account

import com.deltabank.banking.domain.account.Account
import com.deltabank.banking.domain.account.vo.AccountNumber
import com.deltabank.banking.domain.account.vo.Money
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import java.util.Optional

class AccountRepositoryAdapterTest {

    // 1. Criamos um "dublê" (mock) do banco de dados (Spring Data JPA)
    private val jpaRepositoryMock = mock(AccountJpaRepository::class.java)

    // 2. Instanciamos o nosso Adapter passando o banco falso para ele
    private val adapter = AccountRepositoryAdapter(jpaRepositoryMock)

    @Test
    fun `should save account successfully using mock`() {
        // Arrange (Preparar)
        val account = Account.create("Jane Doe", AccountNumber("98765"), Money.of("500.00"))

        // Criamos a entidade que o banco falso vai devolver (já com um ID simulado)
        val entityToReturn = account.toEntity()
        entityToReturn.id = 1L

        // Ensinamos o dublê: "Quando chamarem o save, retorne esta entidade"
        `when`(jpaRepositoryMock.save(any(AccountEntity::class.java))).thenReturn(entityToReturn)

        // Act (Agir)
        val savedAccount = adapter.save(account)

        // Assert (Verificar)
        assertNotNull(savedAccount.id)
        assertEquals("Jane Doe", savedAccount.holder)
        assertEquals("98765", savedAccount.accountNumber.value)

        // Garantimos que o adapter realmente tentou salvar no banco falso exata 1 vez
        verify(jpaRepositoryMock, times(1)).save(any(AccountEntity::class.java))
    }

    @Test
    fun `should return true when existsByAccountNumber is called`() {
        // Arrange
        val accountNumber = AccountNumber("12345")

        // Ensinamos o dublê a responder "true" para essa conta
        `when`(jpaRepositoryMock.existsByAccountNumber("12345")).thenReturn(true)

        // Act
        val exists = adapter.existsByAccountNumber(accountNumber)

        // Assert
        assertTrue(exists)
        verify(jpaRepositoryMock, times(1)).existsByAccountNumber("12345")
    }
}