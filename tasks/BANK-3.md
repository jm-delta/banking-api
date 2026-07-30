# BANK-3 — Domain rico + persistência: Account + Transaction

## Contexto

Esta é a task mais importante do desafio. Aqui construímos o **coração do sistema**: a camada de domínio do `Account` (aggregate root) e `Transaction`, seguindo o modelo de **domínio rico** (as regras de negócio vivem nos objetos de domínio, não nos services/use cases), e a **infraestrutura de persistência** que conecta esse domínio ao banco através de ports & adapters.

Isso significa quatro coisas, na ordem da arquitetura hexagonal:
- **domain puro** — sem Spring, sem JPA. Só Kotlin.
- **entities JPA separadas** do domínio.
- **mappers** convertendo domain ↔ entity.
- **repository port** (interface no domínio) + **adapter** (implementação na infraestrutura).

Esta task entrega **apenas domínio + persistência**. Sem endpoints (as features começam na BANK-6). É o alicerce que todas as features bancárias vão consumir.

No projeto antigo, a regra de negócio ficava na entity JPA (`ContaEn`) misturada com anotações — e continha o bug clássico: `sacar()` fazia `saldo += valor` (somava em vez de subtrair). Domínio rico + testes unitários existem justamente para impedir esse tipo de erro.

## Decisão importante

- **`Money` é um value object** que encapsula `BigDecimal` (escala 2, `RoundingMode.HALF_EVEN`). Nunca usar `Double` para dinheiro. Toda aritmética de saldo passa por `Money`.
- **`Account` é o aggregate root.** As `Transaction` são criadas **de dentro** do `Account` (ao depositar/sacar/transferir) — nunca instanciadas soltas por fora. O histórico de transações é parte do aggregate.
- **`Transaction` é imutável** (uma vez criada, não muda).
- O domínio **não conhece IDs de banco como obrigatórios**: o `id` é nullable no domínio (nulo antes de persistir).

## Estrutura esperada

```
src/main/kotlin/com/deltabank/banking/
├── domain/
│   ├── account/
│   │   ├── Account.kt                 (aggregate root + comportamento)
│   │   ├── AccountRepository.kt       (port / interface)
│   │   └── vo/
│   │       ├── Money.kt
│   │       └── AccountNumber.kt
│   ├── transaction/
│   │   ├── Transaction.kt
│   │   ├── TransactionType.kt         (enum: DEPOSIT, WITHDRAWAL, TED_SENT, TED_RECEIVED)
│   │   └── TransactionRepository.kt   (port / interface)
│   └── shared/
│       └── exception/
│           ├── DomainException.kt              (base sealed/abstract)
│           ├── InvalidAmountException.kt
│           ├── InsufficientBalanceException.kt
│           ├── AccountNotFoundException.kt
│           └── SameAccountTransferException.kt
└── infrastructure/
    └── persistence/
        ├── account/
        │   ├── AccountEntity.kt
        │   ├── AccountJpaRepository.kt
        │   ├── AccountMapper.kt
        │   └── AccountRepositoryAdapter.kt     (implements AccountRepository)
        └── transaction/
            ├── TransactionEntity.kt
            ├── TransactionJpaRepository.kt
            ├── TransactionMapper.kt
            └── TransactionRepositoryAdapter.kt (implements TransactionRepository)
```

## Pontos críticos

### 1. Value object `Money`
- Encapsula `BigDecimal` normalizado para escala 2 (`setScale(2, HALF_EVEN)`).
- Operações: `plus`, `minus`, comparação (`isGreaterThan`, `isNegativeOrZero`, etc.).
- Validação no `init`: valor não pode ser nulo. Fábrica `Money.of(BigDecimal)` / `Money.of(String)`.
- **Não permite valor negativo como saldo**, mas permite representar um montante que será validado pela regra (a regra de "valor > 0" fica no comportamento do `Account`, não no `Money`, para que as mensagens de erro sejam do domínio certo). Decisão do dev — documentar a escolha.

```kotlin
@JvmInline
value class Money private constructor(val amount: BigDecimal) {
    companion object {
        fun of(value: BigDecimal): Money = Money(value.setScale(2, RoundingMode.HALF_EVEN))
        val ZERO = of(BigDecimal.ZERO)
    }
    operator fun plus(other: Money) = of(this.amount + other.amount)
    operator fun minus(other: Money) = of(this.amount - other.amount)
    fun isPositive() = amount > BigDecimal.ZERO
    fun isLessThan(other: Money) = this.amount < other.amount
}
```

### 2. Value object `AccountNumber`
- Imutável, valida formato no `init` (ex.: apenas dígitos, tamanho mínimo). Rejeita branco.

### 3. `Account` aggregate root
- Construtor efetivamente controlado (fábrica `create(...)` para conta nova, `restore(...)` para reidratar do banco).
- Estado: `id: Long?`, `holder`, `accountNumber: AccountNumber`, `balance: Money`, lista **encapsulada** de `transactions` (expor só leitura via `snapshot()`/`transactions` imutável).
- Invariantes no `create`: saldo inicial ≥ 0; `holder` não vazio.
- Comportamentos (cada um valida, muda o saldo e **adiciona uma `Transaction` ao histórico**):
  - `deposit(amount: Money)`: exige `amount > 0`; `balance += amount`; adiciona `DEPOSIT`.
  - `withdraw(amount: Money)`: exige `amount > 0` e `balance >= amount`; `balance -= amount` **(subtrair!)**; adiciona `WITHDRAWAL`.
  - `sendTed(amount: Money)`: exige `amount > 0` e `balance >= amount`; `balance -= amount`; adiciona `TED_SENT`.
  - `receiveTed(amount: Money)`: exige `amount > 0`; `balance += amount`; adiciona `TED_RECEIVED`.
- Violações lançam **exceptions de domínio tipadas** (`InvalidAmountException`, `InsufficientBalanceException`), nunca `IllegalArgumentException` genérica.

### 4. `Transaction` (domínio)
- Imutável: `id: Long?`, `amount: Money`, `type: TransactionType`, `createdAt: LocalDateTime`, referência à conta (por id, para evitar ciclo — decisão do dev; documentar).

### 5. Repository ports (no domínio)
```kotlin
interface AccountRepository {
    fun save(account: Account): Account
    fun findById(id: Long): Account?
    fun existsByAccountNumber(accountNumber: AccountNumber): Boolean
    fun findAll(): List<Account>
}

interface TransactionRepository {
    fun findById(id: Long): Transaction?
}
```
> Os ports retornam **tipos de domínio** (`Account`, `Transaction`), nunca entities JPA. Retornam `null` (não `Optional`) — idiomático em Kotlin.

### 6. Entities JPA (infraestrutura) — separadas do domínio
- `AccountEntity` mapeia a tabela `account` (BANK-2). `TransactionEntity` mapeia `transaction` com `@ManyToOne` para `AccountEntity`.
- **Anotações JPA vivem só aqui**, nunca no domínio.
- Persistir `balance`/`amount` como `BigDecimal` (`NUMERIC(15,2)`).

### 7. Mappers (extension functions)
- `AccountEntity.toDomain(): Account`, `Account.toEntity(): AccountEntity` (e o mesmo para `Transaction`).
- Cuidado com o mapeamento das transações do aggregate (cascade a partir de `AccountEntity`).

### 8. Adapters (implementam os ports)
- `AccountRepositoryAdapter(private val jpa: AccountJpaRepository) : AccountRepository` — delega para o Spring Data e usa os mappers. É um `@Component`/`@Repository` Spring.
- É aqui que o Spring "pluga" a infraestrutura no domínio via DI.

## Critérios de aceite

- [ ] Pacote `domain` com **zero imports** de Spring/JPA (verificável).
- [ ] `Money` implementado com `BigDecimal` escala 2; sem `Double` em nenhum lugar do fluxo de dinheiro.
- [ ] `Account` aggregate com `create`/`restore` e os 4 comportamentos (`deposit`, `withdraw`, `sendTed`, `receiveTed`), cada um adicionando a `Transaction` correta.
- [ ] `withdraw`/`sendTed` **subtraem** do saldo (o bug histórico não pode se repetir).
- [ ] Exceptions de domínio tipadas para valor inválido e saldo insuficiente.
- [ ] Repository ports definidos no domínio, retornando tipos de domínio.
- [ ] Entities JPA separadas, mappers `toDomain`/`toEntity`, adapters implementando os ports.
- [ ] `ddl-auto=validate` continua subindo (entities casam com as migrations da BANK-2).
- [ ] Testes unitários de domínio e testes de integração de persistência passando (ver abaixo).

## Testes

### Unitários de domínio (sem Spring, sem banco) — prioridade máxima
`AccountTest`:
- `deposit` aumenta o saldo e cria transação `DEPOSIT`.
- `deposit` com valor ≤ 0 lança `InvalidAmountException`.
- `withdraw` **diminui** o saldo e cria `WITHDRAWAL`.
- `withdraw` com valor ≤ 0 lança `InvalidAmountException`.
- `withdraw` com saldo insuficiente lança `InsufficientBalanceException` (e **não** altera o saldo).
- `sendTed` diminui saldo e cria `TED_SENT`; valida valor e saldo.
- `receiveTed` aumenta saldo e cria `TED_RECEIVED`.
- `create` com saldo negativo/holder vazio falha.

`MoneyTest`:
- `of` normaliza escala para 2 casas (ex.: `10.1` → `10.10`; arredondamento `HALF_EVEN`).
- `plus`/`minus` corretos.
- comparações corretas.

`AccountNumberTest`:
- rejeita formato inválido / branco; aceita válido.

Convenção de nomes: `` `should throw InsufficientBalanceException when balance is lower than amount`() ``.

### Integração de persistência (Testcontainers, herda de `IntegrationTestBase` da BANK-2)
`AccountRepositoryAdapterIntegrationTest`:
- salvar um `Account` novo persiste conta + transações; `findById` reidrata o domínio corretamente (saldo, número, histórico).
- `existsByAccountNumber` retorna true/false corretamente.
- round-trip domain → entity → banco → entity → domain preserva os dados (incl. `BigDecimal` sem perda de escala).

**Testes:** o domínio (`Account`, VOs) é o núcleo — teste todos os comportamentos e regras com testes unitários (MockK onde precisar de mocks).

## Documentação

- Sem Swagger (sem endpoints ainda).
- Adicionar um comentário/nota no README (seção "Arquitetura") descrevendo o fluxo domain → port → adapter e a separação `Account` (domínio) vs `AccountEntity` (JPA). Pode ser curto; a versão final do README é a BANK-14.

## Notas técnicas

- Não criar controllers/use cases aqui.
- A escolha de `Transaction` referenciar a conta por `id` vs objeto é do dev — documentar para manter consistência nos mappers.
- `TransactionRepository` port pode ficar mínimo agora (`findById`); ganha uso na BANK-10 (Receipt).
- Próxima task: **BANK-4** (fundação web: exception handler + OpenAPI).
