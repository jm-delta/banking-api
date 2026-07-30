# Desafio Técnico — Banking API (Especificação)

> **Objetivo:** Reconstruir a API bancária de aprendizado usando uma **Arquitetura Hexagonal (Ports & Adapters) organizada por Feature Slices**, mantendo as operações bancárias existentes (depósito, saque, transferência/TED) e adicionando dois novos requisitos de engenharia: **cobertura de testes unitários** e **documentação da API via Swagger/OpenAPI**.
>
> **Padrão de idioma:** Todo o **código** — pacotes, classes, variáveis, comentários, mensagens, contratos de API — e toda a **estrutura de pastas** devem ser escritos **em inglês**. Este documento de especificação está em português apenas para facilitar a leitura.

---

## 1. Contexto e Objetivo

Este projeto é um simulador bancário de aprendizado. A versão anterior funcionava, mas misturava idiomas (português/inglês), usava uma estrutura organizada por tipo (layered-by-type) e continha vários bugs de correção e de configuração.

O objetivo deste desafio é **re-arquitetar** a aplicação para que ela demonstre boas práticas de engenharia de nível profissional:

- Um design **Hexagonal (Ports & Adapters)** limpo, fatiado por feature.
- Uma **camada de domínio** independente de framework (sem Spring, sem anotações JPA).
- **Adapters de infraestrutura** que conectam persistência e segurança ao domínio através de ports.
- **Testes unitários** para as regras de negócio.
- Documentação **Swagger/OpenAPI** para cada endpoint.

O escopo funcional é intencionalmente o mesmo da versão anterior, para que o esforço vá para *arquitetura e qualidade*, e não para features novas.

---

## 2. Escopo Funcional (features a manter)

| Feature | Descrição | Regras de negócio |
|---|---|---|
| **Criar conta** | Registra uma conta bancária com titular e número de conta. | Saldo inicial ≥ 0; nome do titular não vazio; número da conta único. |
| **Depósito** | Adiciona dinheiro a uma conta. | Valor deve ser > 0. Registra uma transação `DEPOSIT`. |
| **Saque** | Retira dinheiro de uma conta. | Valor deve ser > 0; saldo deve ser ≥ valor. Registra uma transação `WITHDRAWAL`. |
| **Transferência (TED)** | Move dinheiro entre duas contas. | Valor > 0; saldo da origem ≥ valor; origem ≠ destino. Registra `TED_SENT` na origem e `TED_RECEIVED` no destino. Deve ser atômica (tudo ou nada). |
| **Comprovante de transação** | Busca o comprovante de uma transação. | Retorna tipo, valor, data/hora, conta e código de autenticação. |
| **CRUD de cliente** | Criar/listar/buscar/atualizar/excluir clientes. | E-mail válido; telefone com 10–15 caracteres; nome não vazio. |

> **Valores monetários devem ser representados com `BigDecimal`**, nunca `Double`. Este é um requisito obrigatório (ver §7 — Bugs conhecidos).

---

## 3. Arquitetura Alvo — Hexagonal + Feature Slices

### 3.1 As três camadas

```
domain          → núcleo de negócio puro. Sem frameworks. Sem anotações de Spring/JPA.
features        → camada de aplicação, uma pasta por feature (use cases + I/O web).
infrastructure  → adapters que conectam o mundo externo ao domínio.
```

A regra de dependência é estrita e unidirecional:

```
features ─────► domain ◄───── infrastructure
```

- **`domain` não depende de nada.** Ele define os *ports* (interfaces) de que precisa.
- **`features` (use cases)** dependem apenas de `domain` (entities, value objects, exceptions, repository ports).
- **`infrastructure`** implementa os ports declarados em `domain` (adapters de persistência, segurança) e depende de `domain`.
- A ligação (wiring) acontece via injeção de dependência do Spring nas bordas — o use case recebe um **port** de repositório, e o Spring injeta o **adapter** baseado em JPA.

### 3.2 Conteúdo de cada camada

**`domain/`** — o coração, livre de framework:
- **Domain classes** (aggregates/entities): `Account`, `Transaction`, `Customer`. Contêm comportamento (`deposit`, `withdraw`, `sendTed`, `receiveTed`) e invariantes.
- **Value objects**: `Money`, `AccountNumber`, `Email`, `Phone`, `TransactionType`. Imutáveis e auto-validáveis.
- **Exceptions**: exceções específicas do domínio, como `InsufficientBalanceException`, `AccountNotFoundException`, `InvalidAmountException`, `SameAccountTransferException`.
- **Repository ports** (interfaces): `AccountRepository`, `TransactionRepository`, `CustomerRepository`. Descrevem *o que* o domínio precisa de persistência, não *como*.

**`features/`** — um slice por feature; cada slice é dono do seu código web + aplicação:
- **Controller** — ponto de entrada REST (`@RestController`), enxuto: valida entrada, chama o use case, mapeia para a response.
- **UseCase** — uma classe por operação de negócio; orquestra objetos de domínio e ports. Contém a lógica de aplicação (sem HTTP, sem JPA).
- **Request** — DTO de entrada com anotações de Bean Validation.
- **Response** — DTO de saída.

**`infrastructure/`** — adapters:
- **persistence/**
  - **entity** — classes `@Entity` do JPA (modelo de persistência, separado das domain classes).
  - **jparepository** — interfaces `JpaRepository` do Spring Data.
  - **mapper** — converte entre domain classes e entities JPA.
  - **adapter** — implementa os repository ports do domínio delegando para os repositórios do Spring Data + mapper.
- **security/** — configuração e adapters de autenticação/autorização.

### 3.3 Estrutura de pastas proposta

```
com.deltabank.banking
├── BankingApplication.kt
│
├── domain
│   ├── account
│   │   ├── Account.kt                 (domain entity + behavior)
│   │   ├── AccountRepository.kt       (port)
│   │   └── vo
│   │       ├── Money.kt
│   │       └── AccountNumber.kt
│   ├── transaction
│   │   ├── Transaction.kt
│   │   ├── TransactionType.kt
│   │   └── TransactionRepository.kt   (port)
│   ├── customer
│   │   ├── Customer.kt
│   │   ├── CustomerRepository.kt      (port)
│   │   └── vo
│   │       ├── Email.kt
│   │       └── Phone.kt
│   └── shared
│       └── exception
│           ├── DomainException.kt
│           ├── InsufficientBalanceException.kt
│           ├── AccountNotFoundException.kt
│           ├── InvalidAmountException.kt
│           └── SameAccountTransferException.kt
│
├── features
│   ├── createaccount
│   │   ├── CreateAccountController.kt
│   │   ├── CreateAccountUseCase.kt
│   │   ├── CreateAccountRequest.kt
│   │   └── CreateAccountResponse.kt
│   ├── deposit
│   │   ├── DepositController.kt
│   │   ├── DepositUseCase.kt
│   │   ├── DepositRequest.kt
│   │   └── DepositResponse.kt
│   ├── withdraw
│   │   ├── WithdrawController.kt
│   │   ├── WithdrawUseCase.kt
│   │   ├── WithdrawRequest.kt
│   │   └── WithdrawResponse.kt
│   ├── transfer
│   │   ├── TransferController.kt
│   │   ├── TransferUseCase.kt
│   │   ├── TransferRequest.kt
│   │   └── TransferResponse.kt
│   ├── receipt
│   │   ├── ReceiptController.kt
│   │   ├── GetReceiptUseCase.kt
│   │   └── ReceiptResponse.kt
│   └── customer
│       ├── CustomerController.kt
│       ├── ...UseCase.kt (um por operação)
│       ├── CustomerRequest.kt
│       └── CustomerResponse.kt
│
└── infrastructure
    ├── persistence
    │   ├── account
    │   │   ├── AccountEntity.kt
    │   │   ├── AccountJpaRepository.kt
    │   │   ├── AccountMapper.kt
    │   │   └── AccountRepositoryAdapter.kt   (implements domain AccountRepository)
    │   ├── transaction
    │   │   └── ... (Entity / JpaRepository / Mapper / Adapter)
    │   └── customer
    │       └── ... (Entity / JpaRepository / Mapper / Adapter)
    ├── security
    │   └── SecurityConfig.kt
    └── config
        └── OpenApiConfig.kt
```

> **Por que dois modelos de conta (`Account` de domínio vs `AccountEntity`)?** A domain class expressa as regras de negócio e permanece pura. A entity JPA é um detalhe de persistência (anotações, lazy loading, geração de ID). Mantê-las separadas é o que permite testar o domínio unitariamente sem banco de dados e evita que o JPA vaze para a lógica de negócio. O **mapper** e o **adapter** fazem a ponte entre os dois.

---

## 4. Exemplo de Fluxo Detalhado — Saque (Withdraw)

Para tornar as camadas concretas, este é o caminho completo de uma requisição `PATCH /accounts/{id}/withdraw`:

1. **`WithdrawController`** recebe `WithdrawRequest` (validado por Bean Validation), extrai o `id`, chama `withdrawUseCase.execute(id, amount)`.
2. **`WithdrawUseCase`** (injetado com o port `AccountRepository`):
   - carrega a conta via `accountRepository.findById(id)` → lança `AccountNotFoundException` se ausente;
   - chama `account.withdraw(Money(amount))` — **a regra vive no domínio**;
   - persiste via `accountRepository.save(account)`;
   - retorna os dados para a response.
3. **`Account.withdraw`** (domínio): valida valor > 0 e saldo ≥ valor (senão `InvalidAmountException` / `InsufficientBalanceException`), decrementa o saldo, adiciona uma `Transaction` do tipo `WITHDRAWAL`.
4. **`AccountRepositoryAdapter`** (infraestrutura, implementa o port): mapeia `Account` → `AccountEntity` via `AccountMapper`, chama `AccountJpaRepository.save(...)`, mapeia o resultado de volta para `Account`.
5. **`WithdrawController`** mapeia os dados retornados para `WithdrawResponse` e retorna `200 OK`.

O use case nunca importa JPA; o domínio nunca importa Spring.

---

## 5. Requisitos Transversais (Cross-cutting)

### 5.1 Tratamento de erros
- Um único `@RestControllerAdvice` (em `infrastructure` ou em um pacote `shared/web`) traduz exceções de domínio em respostas HTTP:
  - `AccountNotFoundException` → `404 Not Found`
  - `InsufficientBalanceException`, `InvalidAmountException`, `SameAccountTransferException` → `409 Conflict` ou `422 Unprocessable Entity`
  - `MethodArgumentNotValidException` (Bean Validation) → `400 Bad Request` com mensagens campo a campo
- Corpo de erro padrão: `{ "status", "message", "timestamp", "path", "fieldErrors"? }`.

### 5.2 Persistência e migrations
- PostgreSQL via `docker-compose`.
- **Adicionar Flyway** e configurar `spring.jpa.hibernate.ddl-auto=validate` (não `update`), para que o schema seja controlado por migrations, e não pelo Hibernate.
- As migrations devem casar exatamente com os nomes de `@Table`/`@Column` do JPA (o projeto antigo tinha divergência `conta` vs `tb_conta` — não repetir).
- Nomes de tabela em inglês: `customer`, `account`, `transaction`.

### 5.3 Segurança (`infrastructure/security`)
- Adicionar `spring-boot-starter-security`.
- Mínimo: autenticação via HTTP Basic ou JWT simples protegendo os endpoints bancários; deixar `/swagger-ui/**`, `/v3/api-docs/**` e o endpoint de health públicos.
- Hash de senha com `BCryptPasswordEncoder`.
- Documentar a abordagem escolhida no README.

### 5.4 Documentação Swagger / OpenAPI *(novo requisito)*
- Adicionar `springdoc-openapi-starter-webmvc-ui`.
- Todo controller/endpoint anotado com `@Operation`, `@ApiResponse`, `@Tag`.
- Todo DTO de Request/Response anotado com `@Schema` (descrição + exemplo).
- Fornecer um bean global `OpenApiConfig` com título, versão, descrição e contato da API.
- Swagger UI acessível em `/swagger-ui.html`; spec bruta em `/v3/api-docs`.
- **Critério de aceite:** um revisor consegue exercitar todos os endpoints pelo Swagger UI sem ler o código.

### 5.5 Testes unitários *(novo requisito)*
- Usar **JUnit 5** + **MockK** (mocking idiomático em Kotlin) + **AssertJ** (ou asserts do kotlin-test).
- **Testes de domínio (sem Spring, sem DB)** — a prioridade. Cobrir todas as regras de negócio:
  - depósito aumenta o saldo; rejeita valor ≤ 0;
  - saque diminui o saldo; rejeita valor ≤ 0; rejeita quando saldo < valor;
  - TED debita a origem e credita o destino; rejeita saldo insuficiente; rejeita transferência para a mesma conta;
  - Value objects (`Money`, `Email`, `Phone`, `AccountNumber`) rejeitam entrada inválida.
- **Testes de use case** — mockar os repository ports, verificar a orquestração (métodos corretos chamados, exceções propagadas, save invocado).
- **Meta de cobertura:** ≥ 80% nos pacotes `domain` e `features`. Adicionar **JaCoCo** ao build Gradle e gerar relatório de cobertura.
- Convenção de nomes: `` `should throw InsufficientBalanceException when balance is lower than amount`() ``.

---

## 6. Requisitos Não-Funcionais e Convenções

- **Idioma:** inglês em todo o código e na estrutura de pastas (identificadores, mensagens, commits).
- **Dinheiro:** `BigDecimal` com escala 2, `RoundingMode.HALF_EVEN`.
- **Imutabilidade:** value objects e eventos de domínio imutáveis; somente o saldo muda através de métodos de comportamento.
- **Sem lógica de negócio em controllers.** Controllers apenas traduzem HTTP ↔ use case.
- **Sem anotações de JPA/Spring em `domain`.**
- **Estilo de commit:** Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`).
- **README** documentando: como rodar (docker-compose + gradle), como rodar os testes, como abrir o Swagger e uma visão geral curta da arquitetura.

---

## 7. Bugs conhecidos da versão anterior (NÃO devem ser reproduzidos)

Estes foram encontrados no projeto antigo `teste_api` e cada um vira uma lição para a reescrita:

1. **`saque` somava em vez de subtrair** — `ContaEn.sacar()` fazia `this.saldo += valor`. O comportamento correto é `-=`. → *Um teste unitário de domínio teria pego isso; daí o requisito de testes.*
2. **Dinheiro como `Double`** — erros de arredondamento de ponto flutuante em moeda. → *Usar value object `BigDecimal`.*
3. **SQL de migration inválido** — `saldo DECIMAL VARCHAR(15, 2)` não é SQL válido. → *Tipos corretos + migrations testadas.*
4. **Divergência de nome de tabela** — entity mapeada para `tb_conta`, migration criava `conta`, FK referenciava `tb_conta`. → *Migrations devem casar com as entities; usar `validate`.*
5. **Flyway fora do classpath** — as migrations existiam mas nunca rodavam; `ddl-auto=update` criava o schema silenciosamente. → *Adicionar Flyway, mudar para `validate`.*
6. **Dependências Gradle duplicadas/redundantes** — validation e JPA declaradas duas vezes. → *Bloco de dependências único e limpo.*
7. **Idiomas misturados e pacotes inconsistentes** — `controller` vs `controller.kt`, nomes de classe/método em português. → *Somente inglês, estrutura consistente.*
8. **Entity/repository `Pessoa` sem uso** — código morto. → *Remover; manter o modelo enxuto.*
9. **`IllegalArgumentException`/`RuntimeException` genéricas** em todo lugar → *exceções de domínio tipadas mapeadas para códigos HTTP apropriados.*
10. **Apenas o teste `contextLoads()`** — sem cobertura real. → *Testes unitários abrangentes.*

---

## 8. Entregáveis e Critérios de Aceite

Uma entrega está completa quando:

- [ ] O projeto compila e roda (`./gradlew bootRun`) contra o PostgreSQL do docker-compose.
- [ ] A estrutura de pacotes segue o layout hexagonal + feature-slice da §3.
- [ ] O pacote `domain` tem **zero** imports de Spring/JPA.
- [ ] Depósito, Saque, Transferência (TED), Comprovante e CRUD de Cliente funcionam ponta a ponta.
- [ ] Dinheiro usa `BigDecimal` em todo o código.
- [ ] As migrations Flyway rodam sem erros; `ddl-auto=validate`.
- [ ] A segurança protege os endpoints bancários; Swagger e health são públicos.
- [ ] O Swagger UI documenta todos os endpoints com exemplos.
- [ ] Os testes unitários passam; o relatório JaCoCo mostra ≥ 80% de cobertura em `domain` + `features`.
- [ ] O `README.md` explica como rodar, testar e a arquitetura.
- [ ] Todos os identificadores e mensagens estão em inglês; sem código morto.

---

## 9. Stack Tecnológica Sugerida

| Preocupação | Escolha |
|---|---|
| Linguagem | Kotlin 17+ (JVM 17) |
| Framework | Spring Boot 3.x (estável) |
| Persistência | Spring Data JPA + PostgreSQL |
| Migrations | Flyway |
| Documentação | springdoc-openapi (Swagger UI) |
| Segurança | Spring Security (Basic ou JWT) + BCrypt |
| Testes | JUnit 5, MockK, AssertJ, JaCoCo |
| Build | Gradle (Kotlin DSL) |

> Observação: o projeto antigo fixava Spring Boot `4.1.0` e Kotlin `2.3.21`. Para um desafio, prefira uma linha **estável atual** do Spring Boot 3.x para evitar surpresas de versões pré-lançamento, a menos que o revisor queira explicitamente a versão de ponta.

---

## 10. Roadmap de Tarefas

O desafio é entregue de forma incremental, uma tarefa por vez, no mesmo estilo de board da empresa. **Cada tarefa carrega seus próprios testes e sua própria documentação** (Swagger nos endpoints) — não existe uma "fase de testes" ou "fase de documentação" separada no fim.

Decisões que valem para todas as tarefas:
- **Segurança:** autenticação via **JWT + roles** (`BANK_OPERATOR`, `BANK_ADMIN`). Sem multi-tenant.
- **Testes:** **unitários** (domínio sem Spring; use cases com mock dos ports via MockK) **+ integração** (endpoints e persistência reais via **Testcontainers**).

O detalhamento completo de cada tarefa vive em `tasks/BANK-*.md`.

### Fase 0 — Fundação
- **BANK-1** — Estrutura inicial do projeto (Gradle limpo, JUnit5/MockK/JaCoCo, aplicação subindo).
- **BANK-2** — Docker-compose + PostgreSQL + Flyway + base de Testcontainers.

### Fase 1 — Núcleo + transversais
- **BANK-3** — Domain rico + persistência: `Account` + `Transaction` (value objects, exceptions, repository ports, entities, mappers, adapters).
- **BANK-4** — Fundação web: `GlobalExceptionHandler` + `OpenApiConfig`.
- **BANK-5** — Segurança: JWT + roles (`SecurityConfig`, filtro JWT, liberação de swagger/health).

### Fase 2 — Features bancárias *(cada uma: unit + integração + Swagger)*
- **BANK-6** — Create Account (`POST /accounts`).
- **BANK-7** — Deposit (`PATCH /accounts/{id}/deposit`).
- **BANK-8** — Withdraw (`PATCH /accounts/{id}/withdraw`).
- **BANK-9** — Transfer/TED (`POST /accounts/transfer`).
- **BANK-10** — Receipt (`GET /transactions/{id}/receipt`).

### Fase 3 — Customer
- **BANK-11** — Domain + persistência: `Customer`.
- **BANK-12** — Customer CRUD (endpoints).

### Fase 4 — Fechamento
- **BANK-13** — Cobertura + gate JaCoCo (≥ 80% em `domain` + `features`).
- **BANK-14** — README + revisão final contra os critérios de aceite (§8).
