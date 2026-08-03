package com.deltabank.banking

import com.deltabank.banking.support.IntegrationTestBase
import org.flywaydb.core.Flyway
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

import org.springframework.jdbc.core.JdbcTemplate

import kotlin.test.assertTrue


class FlywayMigrationIntegrationTest : IntegrationTestBase() {
        @Autowired lateinit var flyway: Flyway
        @Autowired lateinit var jdbcTemplate: JdbcTemplate
        @Test
        fun `should apply flyway migrations successfully`() {
                val report = flyway.info()
                val result = report.applied()

                assertTrue(result.size >=2 )
        }

        @Test
        fun `the account and transaction tables should exist`(){
                val tableNames: List<String?> = jdbcTemplate.queryForList(
                        "SELECT table_name FROM Information_schema.tables WHERE table_schema = 'public'",
                        String::class.java


                )

                assertTrue (tableNames.contains("account"))
                assertTrue (tableNames.contains("transaction"))



        }

}