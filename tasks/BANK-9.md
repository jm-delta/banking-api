# BANK-9 — Feature: Transfer / TED (POST /accounts/transfer)

## Contexto

Quarta feature: transferência (TED) entre duas contas. É a operação mais delicada porque envolve **duas contas** e precisa ser **atômica** — debitar a origem e creditar o destino tem que acontecer tudo ou nada. As regras (`sendTed`/`receiveTed`) já vivem no domínio (BANK-3); esta task orquestra as duas contas em uma transação.

## Comportamento esperado

### Endpoint
```
POST /accounts/transfer
Authorization: Bearer <token>        (role: BANK_OPERATOR ou BANK_ADMIN)
Content-Type: application/json

{
  "sourceAccountId": 1,
  "destinationAccountId": 2,
  "amount": 40.00
}
```

### Response (200 OK)
```json
{
  "sourceAccountId": 1,
  "destinationAccountId": 2,
  "amount": 40.00,
  "sourceBalance": 60.00,
  "destinationBalance": 140.00,
  "status": "COMPLETED"
}
```

### Validações
- `sourceAccountId`, `destinationAccountId`: `@NotNull`.
- `amount`: `@Positive` (> 0). Mapeado para `Money`.

### Regras de negócio
- origem ≠ destino, senão `SameAccountTransferException` (→ 422).
- valor > 0.
- saldo da origem ≥ valor, senão `InsufficientBalanceException` (→ 422).
- origem: `sendTed(amount)` (debita, cria `TED_SENT`).
- destino: `receiveTed(amount)` (credita, cria `TED_RECEIVED`).
- **atômico**: se qualquer passo falhar, nada é persistido.

### Autorização
- `BANK_OPERATOR` ou `BANK_ADMIN`.

### Erros
| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDATION_ERROR` | campos ausentes/ `amount` ≤ 0 |
| 404 | `ACCOUNT_NOT_FOUND` | origem OU destino inexistente |
| 422 | `SAME_ACCOUNT_TRANSFER` | origem == destino |
| 422 | `INSUFFICIENT_BALANCE` | saldo da origem menor que o valor |
| 422 | `INVALID_AMOUNT` | valor rejeitado pela regra de domínio |
| 401/403 | — | auth/role |

## Estrutura esperada

```
features/transfer/
├── TransferController.kt
├── TransferUseCase.kt
├── TransferRequest.kt
└── TransferResponse.kt
```

## Pontos críticos

1. **Atomicidade** — o método do use case (ou um método de aplicação) deve ser `@Transactional`. Se o crédito no destino falhar após o débito na origem, o rollback desfaz tudo. **Testar o rollback.**
2. **Ordem e carregamento** — carregar origem e destino (`findById` em ambos); `null` em qualquer um → `404 ACCOUNT_NOT_FOUND` (idealmente indicar qual, na mensagem).
3. **Checar origem ≠ destino antes** de mexer em saldo (`SameAccountTransferException`).
4. **Persistir as duas contas** na mesma transação (`saveAll`/dois `save` dentro do `@Transactional`).
5. **Regra no domínio** — o use case não debita/credita "na mão"; chama `sendTed`/`receiveTed`.
6. **Concorrência (nota):** para o desafio, transação de banco basta. Mencionar que locking otimista (`@Version`) seria o próximo passo em produção — **não** exigido aqui, mas pode ser um bônus documentado.

## Critérios de aceite

- [ ] `POST /accounts/transfer` válido → `200`, saldos de origem e destino atualizados corretamente.
- [ ] Transações `TED_SENT` (origem) e `TED_RECEIVED` (destino) persistidas.
- [ ] Operação atômica: falha no meio → nenhum saldo alterado (rollback comprovado por teste).
- [ ] origem == destino → `422 SAME_ACCOUNT_TRANSFER`.
- [ ] saldo insuficiente → `422 INSUFFICIENT_BALANCE`, nada alterado.
- [ ] origem/destino inexistente → `404`.
- [ ] `amount` ≤ 0 / campos faltando → `400`.
- [ ] Sem token → `401`; role inadequada → `403`.
- [ ] Documentado no Swagger.

## Testes

### Unitários — `TransferUseCaseTest` (MockK)
- transferência feliz: debita origem, credita destino, salva ambas, response correta.
- origem inexistente → `AccountNotFoundException` (nada salvo).
- destino inexistente → `AccountNotFoundException` (nada salvo).
- origem == destino → `SameAccountTransferException` (nenhum `save`).
- saldo insuficiente na origem → `InsufficientBalanceException` (nenhum `save`).

### Integração — `TransferIntegrationTest` (Testcontainers, MockMvc, autenticado)
- duas contas (100 e 100) → transfere 40 → `200`; banco mostra 60 e 140; transações registradas em ambas.
- **atomicidade/rollback**: simular falha (ex.: destino que faça o passo estourar, ou saldo insuficiente) e verificar que a origem **não** foi debitada.
- `422` para mesma conta; `422` para saldo insuficiente; `404` para conta inexistente; `400` para payload inválido; `401` sem token.

## Documentação (Swagger)

- `@Tag("Accounts")`, `@Operation(summary = "Transfer funds between accounts (TED)")`.
- `@ApiResponses`: `200` (`TransferResponse`), `400`/`404`/`422` (`ApiError` — descrever `SAME_ACCOUNT_TRANSFER` e `INSUFFICIENT_BALANCE`), `401`/`403`.
- `@Schema` em cada campo de `TransferRequest` (exemplos: `sourceAccountId` `1`, `destinationAccountId` `2`, `amount` `40.00`) e `TransferResponse`.
- `@SecurityRequirement(name = "bearer-jwt")`.

## Notas técnicas

- Bônus opcional (documentar se fizer): `@Version` para optimistic locking nas contas.
- Próxima task: **BANK-10** (Receipt) — fecha as features bancárias.
