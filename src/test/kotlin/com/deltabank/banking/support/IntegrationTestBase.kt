package com.deltabank.banking.support
import com.deltabank.banking.support.PostgresTestContainer
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
@Import(PostgresTestContainer::class)
         open abstract class IntegrationTestBase {}