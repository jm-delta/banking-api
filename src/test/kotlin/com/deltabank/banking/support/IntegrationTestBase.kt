
package com.deltabank.banking.support
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
@SpringBootTest
@Import(PostgresTestContainer::class)
abstract class IntegrationTestBase