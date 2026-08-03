package com.deltabank.banking.infrastructure

import com.deltabank.banking.support.IntegrationTestBase
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate

class FlywayIntegrationTest : IntegrationTestBase() {

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `should apply flyway migrations successfully and create tables`() {
        // 1. Verifica se rodaram exatas 2 migrations no Flyway
        val appliedMigrations = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM flyway_schema_history WHERE success = true",
            Int::class.java
        )
        assertNotNull(appliedMigrations)
        assertEquals(2, appliedMigrations)

        // 2. Verifica se a tabela 'account' existe
        val accountTableExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'account'",
            Int::class.java
        )
        assertEquals(1, accountTableExists)

        // 3. Verifica se a tabela 'transaction' existe
        val transactionTableExists = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'transaction'",
            Int::class.java
        )
        assertEquals(1, transactionTableExists)
    }
}