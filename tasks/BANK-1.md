# BANK-1 — Estrutura inicial do projeto

## Contexto

Primeira tarefa do desafio. Antes de qualquer regra de negócio, precisamos de um projeto Kotlin + Spring Boot **subindo do zero**, com o build limpo e a ferramentaria de qualidade já configurada (testes e cobertura). Nada de domínio, endpoints ou banco ainda — apenas o esqueleto que todas as próximas tarefas vão usar.

O projeto antigo (`teste_api`) tinha dependências duplicadas, versões pré-lançamento (Spring Boot `4.1.0`, Kotlin `2.3.21`) e pacotes inconsistentes (`controller` vs `controller.kt`). Esta tarefa estabelece a base correta para não repetir isso.

Esta task entrega **apenas o esqueleto do projeto**. Sem banco de dados (vem na BANK-2), sem domínio (BANK-3), sem endpoints.

## Escopo esperado

### Build (Gradle Kotlin DSL)
- `build.gradle.kts` com **um único bloco de dependências**, sem duplicações.
- Kotlin sobre **JVM 17**.
- **Spring Boot 3.x estável** (ex.: linha `3.3.x`) — não usar versões pré-lançamento.
- Plugins: `kotlin("jvm")`, `kotlin("plugin.spring")`, `org.springframework.boot`, `io.spring.dependency-management`. (O `kotlin("plugin.jpa")` pode entrar aqui já ou só na BANK-3 — decisão do dev, mas documentar.)
- Dependências mínimas desta task:
  - `spring-boot-starter-web`
  - `spring-boot-starter-validation`
  - `jackson-module-kotlin`
  - `kotlin-reflect`
  - Teste: `spring-boot-starter-test` (exclui/gerencia JUnit4), `kotlin-test-junit5`, **MockK** (`io.mockk:mockk`), `junit-platform-launcher`.
- **JaCoCo** configurado:
  - plugin `jacoco` aplicado;
  - `jacocoTestReport` depende de `test` e gera relatório HTML + XML;
  - o **gate de threshold (≥80%) NÃO é ligado agora** — isso é a BANK-13. Aqui só deixamos o relatório funcionando.
- `tasks.withType<Test> { useJUnitPlatform() }`.

### Estrutura de pacotes base
Criar o pacote raiz e a classe de boot. As subpastas (`domain`, `features`, `infrastructure`) podem ficar vazias ou com um `.gitkeep`; serão preenchidas nas próximas tasks.

```
src/main/kotlin/com/deltabank/banking/
└── BankingApplication.kt          (@SpringBootApplication + fun main)

src/main/resources/
└── application.yml                (config mínima: application name, porta)

src/test/kotlin/com/deltabank/banking/
└── BankingApplicationTests.kt     (@SpringBootTest contextLoads)
```

> Usar `application.yml` (não `.properties`) como padrão do projeto daqui pra frente.

### Configuração mínima (`application.yml`)
- `spring.application.name: banking`
- `server.port: 8080`
- **Sem** datasource ainda (entra na BANK-2). Como ainda não há `spring-boot-starter-data-jpa`, o contexto sobe sem banco.

## Pontos críticos

1. **Nomenclatura 100% em inglês** — pacotes, classes, arquivos. Pacote raiz `com.deltabank.banking`.
2. **Sem dependências duplicadas** — foi um dos bugs da versão antiga. Revisar o bloco antes de commitar.
3. **Versão estável do Spring Boot** — nada de `4.x` pré-lançamento.
4. **MockK, não Mockito** — o padrão de mocking do projeto é MockK (idiomático em Kotlin). Já deixar no classpath de teste mesmo sem uso ainda.
5. **JaCoCo gera relatório mas não falha o build** nesta task — o enforcement fica para a BANK-13.
6. **`.gitignore`** cobrindo `build/`, `.gradle/`, `.idea/`, arquivos de IDE.

## Critérios de aceite

- [ ] `./gradlew build` roda com sucesso.
- [ ] `./gradlew bootRun` sobe a aplicação em `http://localhost:8080` sem erros (contexto Spring carrega).
- [ ] `./gradlew test` executa e passa.
- [ ] `./gradlew jacocoTestReport` gera relatório em `build/reports/jacoco/`.
- [ ] `BankingApplicationTests.contextLoads()` passa.
- [ ] Pacote raiz é `com.deltabank.banking`; tudo em inglês.
- [ ] `build.gradle.kts` sem dependências duplicadas.
- [ ] `.gitignore` presente e correto.

## Testes

- **`BankingApplicationTests`** — `@SpringBootTest` com um `@Test fun contextLoads()`. Garante que o contexto sobe.

> Testes de regra de negócio começam na BANK-3. Aqui o objetivo é só provar que a fundação está de pé.

## Documentação

- Nenhuma documentação de API nesta task (não há endpoints). O Swagger entra na BANK-4 (config) e nas features.
- Adicionar um `README.md` **stub** (só título do projeto + como rodar `./gradlew bootRun`); ele será completado na BANK-14.

## Notas técnicas

- Não adicionar `spring-boot-starter-data-jpa`, PostgreSQL, Flyway ou security aqui — cada um entra na sua task (BANK-2 / BANK-5).
- Manter o `gradle-wrapper` versionado no repositório.
- Próxima task: **BANK-2** (docker-compose + PostgreSQL + Flyway + base de Testcontainers).
