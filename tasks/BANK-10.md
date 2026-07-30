# BANK-10 — Feature: Receipt (GET /transactions/{id}/receipt)

## Contexto

Última feature bancária: emitir o **comprovante** de uma transação já registrada (depósito, saque ou TED). É uma operação de leitura que monta um comprovante a partir de uma `Transaction` persistida, com um **código de autenticação** gerado. Fecha o ciclo das operações bancárias.

Depende do `TransactionRepository` port (BANK-3) e do adapter de persistência de transação.

## Comportamento esperado

### Endpoint
```
GET /transactions/{id}/receipt
Authorization: Bearer <token>        (role: BANK_OPERATOR ou BANK_ADMIN)
```

### Response (200 OK)
```json
{
  "transactionId": 10,
  "authenticationCode": "A1B2C3D4E5F6",
  "type": "TED_SENT",
  "amount": 40.00,
  "createdAt": "2026-07-29T14:35:00",
  "accountId": 1,
  "accountHolder": "João da Silva",
  "message": "Receipt issued successfully"
}
```

### Regras
- transação deve existir, senão `404 TRANSACTION_NOT_FOUND`.
- `authenticationCode`: código gerado para o comprovante. **Determinístico e reproduzível** a partir da transação (ex.: hash de `id`+`type`+`amount`+`createdAt`), para que o mesmo comprovante possa ser reemitido igual — **evitar `UUID.randomUUID()`**, que muda a cada chamada (o projeto antigo gerava aleatório a cada request). Documentar a estratégia escolhida.

### Autorização
- `BANK_OPERATOR` ou `BANK_ADMIN`.

### Erros
| HTTP | code | Quando |
|---|---|---|
| 404 | `TRANSACTION_NOT_FOUND` | transação inexistente |
| 401/403 | — | auth/role |

> Adicionar `TRANSACTION_NOT_FOUND` ao `ErrorCode` e a exceção `TransactionNotFoundException` (domínio, → 404) ao handler.

## Estrutura esperada

```
features/receipt/
├── ReceiptController.kt
├── GetReceiptUseCase.kt
└── ReceiptResponse.kt
```
> Sem `Request` — a entrada é só o path variable `id`.

## Pontos críticos

1. **Read-only** — nenhuma escrita; não precisa de `@Transactional` de escrita.
2. **Código de autenticação reproduzível** — não usar aleatório por request. Uma função pura sobre os dados da transação. Se quiser um código legível/curto, derivar de um hash (ex.: `SHA-256` truncado, base32/hex uppercase).
3. **Dados do titular** vêm da conta associada à transação — garantir o carregamento (evitar `LazyInitializationException`; buscar via query que traga a conta, ou mapear no adapter).
4. **`amount` como `BigDecimal`** na response.

## Critérios de aceite

- [ ] `GET /transactions/{id}/receipt` para transação existente → `200` com todos os campos do comprovante.
- [ ] `authenticationCode` é o **mesmo** em duas chamadas para a mesma transação (reproduzível).
- [ ] Transação inexistente → `404 TRANSACTION_NOT_FOUND`.
- [ ] Sem token → `401`; role inadequada → `403`.
- [ ] Documentado no Swagger.

## Testes

### Unitários — `GetReceiptUseCaseTest` (MockK, mock do `TransactionRepository`)
- transação existente → comprovante com type/amount/conta/titular corretos.
- transação inexistente → `TransactionNotFoundException`.
- `authenticationCode` determinístico: chamar duas vezes com a mesma transação → mesmo código.

### Integração — `ReceiptIntegrationTest` (Testcontainers, MockMvc, autenticado)
- criar conta + fazer um depósito (gera uma transação) → `GET receipt` da transação → `200` com dados coerentes.
- id inexistente → `404`.
- sem token → `401`.

## Documentação (Swagger)

- `@Tag(name = "Transactions", description = "Transaction receipts")`.
- `@Operation(summary = "Get the receipt for a transaction")`.
- `@ApiResponses`: `200` (`ReceiptResponse`), `404` (`ApiError`), `401`/`403`.
- `@Parameter` no path `id` (example `10`).
- `@Schema` em cada campo de `ReceiptResponse` com description + example.
- `@SecurityRequirement(name = "bearer-jwt")`.

## Notas técnicas

- Com esta task, todas as **features bancárias** (create, deposit, withdraw, transfer, receipt) estão completas e documentadas.
- Próxima task: **BANK-11** (domain + persistência de `Customer`).
