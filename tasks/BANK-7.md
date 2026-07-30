# BANK-7 — Feature: Deposit (PATCH /accounts/{id}/deposit)

## Contexto

Segunda feature: depositar um valor em uma conta existente. Segue o mesmo padrão de slice do Create Account (BANK-6). A regra de negócio (aumentar saldo + registrar transação `DEPOSIT`) **já vive no domínio** (`Account.deposit`, BANK-3); esta task só expõe e orquestra.

## Comportamento esperado

### Endpoint
```
PATCH /accounts/{id}/deposit
Authorization: Bearer <token>        (role: BANK_OPERATOR ou BANK_ADMIN)
Content-Type: application/json

{
  "amount": 50.00
}
```

### Response (200 OK)
```json
{
  "accountId": 1,
  "balance": 150.00,
  "transactionType": "DEPOSIT",
  "amount": 50.00
}
```

### Validações
- `amount`: `@Positive` (> 0) no `DepositRequest`. Mapeado para `Money`.
- `id`: path variable (`Long`).

### Regras de negócio (no domínio)
- valor deve ser > 0 (`InvalidAmountException` se não).
- saldo aumenta em `amount`; cria transação `DEPOSIT`.

### Autorização
- `BANK_OPERATOR` ou `BANK_ADMIN`.

### Erros
| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDATION_ERROR` | `amount` ausente/ ≤ 0 (Bean Validation) |
| 404 | `ACCOUNT_NOT_FOUND` | conta inexistente |
| 422 | `INVALID_AMOUNT` | valor rejeitado pela regra de domínio |
| 401/403 | — | auth/role |

## Estrutura esperada

```
features/deposit/
├── DepositController.kt
├── DepositUseCase.kt
├── DepositRequest.kt
└── DepositResponse.kt
```

## Pontos críticos

1. **Use case**: `findById(id)` → se `null`, `AccountNotFoundException` (→404); `account.deposit(Money.of(amount))`; `accountRepository.save(account)`; monta a response com saldo atualizado e a transação criada.
2. **Regra fica no domínio** — o use case não recalcula saldo nem valida valor; delega ao `Account.deposit`.
3. **Idempotência não é requisito** aqui — cada chamada é um depósito novo. (Deixar claro que não há dedupe.)
4. **`amount` como `BigDecimal` → `Money`** na fronteira; nunca `Double`.
5. **Persistir a transação junto** — como `Transaction` faz parte do aggregate `Account`, salvar o `Account` cascateia a nova transação (garantir cascade no mapeamento da BANK-3).

## Critérios de aceite

- [ ] `PATCH /accounts/{id}/deposit` válido → `200` com saldo atualizado.
- [ ] Transação `DEPOSIT` persistida e vinculada à conta.
- [ ] Conta inexistente → `404 ACCOUNT_NOT_FOUND`.
- [ ] `amount` ≤ 0 → `400` (Bean Validation) — e a regra de domínio (`422 INVALID_AMOUNT`) coberta por teste unitário de domínio.
- [ ] Sem token → `401`; role inadequada → `403`.
- [ ] Endpoint documentado no Swagger.

## Testes

### Unitários — `DepositUseCaseTest` (MockK)
- deposita em conta existente: `save` chamado, saldo na response correto, transação `DEPOSIT` presente.
- conta inexistente (`findById` retorna null) → `AccountNotFoundException`, `save` não chamado.

> As regras "valor ≤ 0" e "saldo aumenta" já são cobertas em `AccountTest` (BANK-3); não duplicar exaustivamente, mas garantir a orquestração aqui.

### Integração — `DepositIntegrationTest` (Testcontainers, MockMvc, autenticado)
- criar conta (via repositório/seed) → `PATCH deposit` `200`, saldo atualizado no banco.
- depósito em id inexistente → `404`.
- `amount` = 0 / negativo → `400`.
- `401` sem token; `403` com role não autorizada (se aplicável ao seu mapeamento).

## Documentação (Swagger)

- `@Tag("Accounts")` (mesmo grupo do Create).
- `@Operation(summary = "Deposit into an account")`.
- `@ApiResponses`: `200` (`DepositResponse`), `400`/`404`/`422` (`ApiError`), `401`/`403`.
- `@Parameter` documentando o path `id` (example `1`).
- `@Schema` em `DepositRequest.amount` (example `50.00`, description "Amount to deposit, must be > 0") e em `DepositResponse`.
- `@SecurityRequirement(name = "bearer-jwt")`.

**Aceite de doc:** operável 100% pelo Swagger UI.

## Notas técnicas

- Próxima task: **BANK-8** (Withdraw) — mesma estrutura, com a regra crítica de saldo insuficiente (o bug histórico).
