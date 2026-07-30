# BANK-8 — Feature: Withdraw (PATCH /accounts/{id}/withdraw)

## Contexto

Terceira feature: sacar um valor de uma conta. Mesmo padrão de slice das anteriores. **Esta é a feature que exercita diretamente o bug histórico do projeto antigo**: o `sacar()` fazia `saldo += valor` (somava em vez de subtrair) e não havia teste que pegasse isso. Aqui a regra vive no domínio (`Account.withdraw`, BANK-3, que **subtrai** e valida saldo) e é blindada por testes.

## Comportamento esperado

### Endpoint
```
PATCH /accounts/{id}/withdraw
Authorization: Bearer <token>        (role: BANK_OPERATOR ou BANK_ADMIN)
Content-Type: application/json

{
  "amount": 30.00
}
```

### Response (200 OK)
```json
{
  "accountId": 1,
  "balance": 120.00,
  "transactionType": "WITHDRAWAL",
  "amount": 30.00
}
```

### Validações
- `amount`: `@Positive` (> 0). Mapeado para `Money`.

### Regras de negócio (no domínio)
- valor > 0 (`InvalidAmountException` se não).
- saldo deve ser ≥ valor, senão `InsufficientBalanceException` (**e o saldo não muda**).
- saldo **diminui** em `amount`; cria transação `WITHDRAWAL`.

### Autorização
- `BANK_OPERATOR` ou `BANK_ADMIN`.

### Erros
| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDATION_ERROR` | `amount` ausente/ ≤ 0 |
| 404 | `ACCOUNT_NOT_FOUND` | conta inexistente |
| 422 | `INSUFFICIENT_BALANCE` | saldo menor que o valor |
| 422 | `INVALID_AMOUNT` | valor rejeitado pela regra de domínio |
| 401/403 | — | auth/role |

## Estrutura esperada

```
features/withdraw/
├── WithdrawController.kt
├── WithdrawUseCase.kt
├── WithdrawRequest.kt
└── WithdrawResponse.kt
```

## Pontos críticos

1. **Regra no domínio, subtraindo de verdade** — o use case chama `account.withdraw(...)`; a subtração e a checagem de saldo são do `Account`. Não replicar a lógica no use case.
2. **Saldo insuficiente não altera estado** — garantir (e testar) que uma tentativa inválida não persiste nada nem muda o saldo.
3. **404 vs 422** — conta inexistente é `404`; conta existe mas saldo insuficiente é `422`.
4. **`amount` → `Money`** na fronteira; nunca `Double`.

## Critérios de aceite

- [ ] `PATCH /accounts/{id}/withdraw` válido → `200`, saldo **reduzido** corretamente.
- [ ] Transação `WITHDRAWAL` persistida.
- [ ] Saldo insuficiente → `422 INSUFFICIENT_BALANCE` e saldo inalterado no banco.
- [ ] Conta inexistente → `404`.
- [ ] `amount` ≤ 0 → `400`.
- [ ] Sem token → `401`; role inadequada → `403`.
- [ ] Documentado no Swagger.

## Testes

### Unitários — `WithdrawUseCaseTest` (MockK)
- saca de conta com saldo suficiente: `save` chamado, saldo reduzido na response, transação `WITHDRAWAL`.
- saldo insuficiente → propaga `InsufficientBalanceException`; **`save` NÃO é chamado**.
- conta inexistente → `AccountNotFoundException`.

### Unitários de domínio (reforço — já na BANK-3, garantir presença)
- `withdraw` **subtrai** (guarda de regressão contra o bug `+=`).
- `withdraw` com saldo insuficiente lança e não altera saldo.

### Integração — `WithdrawIntegrationTest` (Testcontainers, MockMvc, autenticado)
- conta com saldo 100 → saca 30 → `200`, saldo 70 no banco.
- conta com saldo 20 → saca 50 → `422 INSUFFICIENT_BALANCE`, saldo continua 20.
- id inexistente → `404`; `amount` ≤ 0 → `400`; sem token → `401`.

## Documentação (Swagger)

- `@Tag("Accounts")`, `@Operation(summary = "Withdraw from an account")`.
- `@ApiResponses`: `200` (`WithdrawResponse`), `400`/`404`/`422` (`ApiError` — descrever explicitamente o caso `INSUFFICIENT_BALANCE`), `401`/`403`.
- `@Parameter` no path `id`; `@Schema` em `WithdrawRequest.amount` (example `30.00`) e na response.
- `@SecurityRequirement(name = "bearer-jwt")`.

## Notas técnicas

- Próxima task: **BANK-9** (Transfer/TED) — envolve duas contas e atomicidade.
