# BANK-2 — Docker-compose + PostgreSQL + Flyway + base de Testcontainers

## Contexto

Com o esqueleto de pé (BANK-1), agora ligamos a persistência. Esta task entrega o banco de dados rodando via Docker, o Spring conectando nele, o **Flyway** controlando o schema por migrations versionadas, e a **base de Testcontainers** que todos os testes de integração das próximas tasks vão reutilizar.

No projeto antigo, as migrations existiam mas **o Flyway nem estava no classpath** — o schema nascia do `ddl-auto=update` e as migrations eram ignoradas. Além disso havia SQL inválido (`saldo DECIMAL VARCHAR(15, 2)`) e divergência de nomes de tabela (`conta` vs `tb_conta`). Esta task corrige a fundação de dados de uma vez.

Esta task **não cria entities JPA nem domínio** (isso é BANK-3). Ela cria o schema físico (via migrations) que a BANK-3 vai mapear, e garante que Flyway + `ddl-auto=validate` funcionam.

## Escopo esperado

### 1. Docker-compose
`docker-compose.yml` na raiz com PostgreSQL 16:

```yaml
version: '3.9'
services:
  postgres:
    image: postgres:16
    container_name: banking-db
    restart: always
    environment:
      POSTGRES_DB: banking
      POSTGRES_USER: banking
      POSTGRES_PASSWORD: banking
    ports:
      - "5432:5432"
    volumes:
      - banking_data:/var/lib/postgresql/data
volumes:
  banking_data:
```

### 2. Dependências (adicionar ao `build.gradle.kts`)
- `spring-boot-starter-data-jpa`
- `runtimeOnly("org.postgresql:postgresql")`
- `org.flywaydb:flyway-core`
- `org.flywaydb:flyway-database-postgresql`
- Teste:
  - `org.springframework.boot:spring-boot-testcontainers`
  - `org.testcontainers:junit-jupiter`
  - `org.testcontainers:postgresql`

### 3. Configuração (`application.yml`)
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/banking
    username: banking
    password: banking
  jpa:
    hibernate:
      ddl-auto: validate      # NUNCA update — schema é do Flyway
    show-sql: true
    open-in-view: false
  flyway:
    enabled: true
    locations: classpath:db/migration
```

> `ddl-auto=validate`: o Hibernate apenas confere se as entities batem com o schema criado pelo Flyway; não altera nada.

### 4. Migrations (`src/main/resources/db/migration`)
Criar o schema **em inglês**, casando exatamente com os `@Table`/`@Column` que a BANK-3 vai usar.

`V1__create_account_table.sql`
```sql
CREATE TABLE account (
    id             BIGSERIAL PRIMARY KEY,
    holder         VARCHAR(255) NOT NULL,
    account_number VARCHAR(50)  NOT NULL UNIQUE,
    balance        NUMERIC(15,2) NOT NULL
);
```

`V2__create_transaction_table.sql`
```sql
CREATE TABLE transaction (
    id         BIGSERIAL PRIMARY KEY,
    amount     NUMERIC(15,2) NOT NULL,
    type       VARCHAR(20)   NOT NULL
        CHECK (type IN ('DEPOSIT','WITHDRAWAL','TED_SENT','TED_RECEIVED')),
    created_at TIMESTAMP     NOT NULL,
    account_id BIGINT        NOT NULL,
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_id) REFERENCES account(id)
);
```

> A tabela `customer` só é necessária na BANK-11; pode ser criada lá (`V3__create_customer_table.sql`). Não criar agora.

### 5. Base de Testcontainers
Criar um suporte reutilizável para os testes de integração das próximas tasks. Duas peças:

`src/test/kotlin/com/deltabank/banking/support/PostgresTestContainer.kt` — container singleton ou configuração `@ServiceConnection`:

```kotlin
@TestConfiguration(proxyBeanMethods = false)
class PostgresTestContainer {
    @Bean
    @ServiceConnection
    fun postgresContainer(): PostgreSQLContainer<*> =
        PostgreSQLContainer("postgres:16")
}
```

Uma classe base opcional para os testes de integração:

```kotlin
@SpringBootTest
@Import(PostgresTestContainer::class)
abstract class IntegrationTestBase
```

> Com `@ServiceConnection`, o Spring Boot injeta automaticamente url/user/password do container; o Flyway roda as migrations no container ao subir o contexto.

## Pontos críticos

1. **Flyway no classpath de verdade** — o erro nº1 do projeto antigo. Confirmar que as migrations rodam no boot (log `Flyway ... Successfully applied`).
2. **`ddl-auto=validate`, jamais `update`** — schema é responsabilidade exclusiva do Flyway.
3. **Nomes casam com as entities** — `account`, `transaction`, colunas em `snake_case`. A BANK-3 depende disso; se divergir, `validate` quebra o boot (o que é bom — falha cedo).
4. **`NUMERIC(15,2)` para dinheiro**, nunca tipos inválidos ou `Double`.
5. **Testcontainers puxa a imagem `postgres:16`** — a primeira execução baixa a imagem; Docker precisa estar rodando na máquina do dev/CI.
6. **Migrations são imutáveis** — uma vez commitadas, nunca editar; correções vêm em nova versão (`V3__...`).

## Critérios de aceite

- [ ] `docker-compose up -d` sobe o PostgreSQL acessível na 5432.
- [ ] `./gradlew bootRun` conecta no banco e o **Flyway aplica V1 e V2** (visível no log).
- [ ] `ddl-auto=validate` e a aplicação sobe sem erro de validação de schema.
- [ ] Tabelas `account` e `transaction` criadas com os tipos/constraints acima.
- [ ] Existe um teste de integração provando que o contexto sobe com Testcontainers e as migrations aplicam.
- [ ] `PostgresTestContainer` / `IntegrationTestBase` disponíveis para reuso nas próximas tasks.

## Testes

- **`FlywayMigrationIntegrationTest`** (`@SpringBootTest` + Testcontainers): sobe o contexto contra o container e valida que:
  - o contexto carrega (Flyway aplicou as migrations);
  - as tabelas `account` e `transaction` existem (query no `information_schema` ou `flyway_schema_history` com as versions aplicadas).
- Este teste também **valida a própria base de Testcontainers** que as outras tasks vão herdar.

## Documentação

- Sem Swagger ainda (sem endpoints).
- Atualizar o `README.md` stub com a seção **"Rodando o banco"**: `docker-compose up -d`, variáveis, porta, e nota de que o schema é gerenciado pelo Flyway.

## Notas técnicas

- Não criar entities/repositories JPA aqui — só o schema físico. As entities vêm na BANK-3 e devem casar com estas tabelas.
- Se preferir, o container de teste pode ser um `companion object` estático com `@Container` em vez de `@ServiceConnection`; padronizar uma abordagem e documentar.
- Próxima task: **BANK-3** (domain rico + persistência de `Account` + `Transaction`).
