# BANK-6 — Feature: Create Account (POST /accounts)

## Contexto

Primeira feature bancária exposta via REST. Cadastra uma nova conta. É o slice mais simples e serve de **modelo** para as próximas features (deposit, withdraw, TED, receipt): controller enxuto → use case → domínio → port/adapter, tudo documentado no Swagger e coberto por testes unit + integração.

Toda a fundação já existe: domínio e persistência de `Account` (BANK-3), exception handler e OpenAPI (BANK-4), segurança JWT (BANK-5).

## Comportamento esperado

### Endpoint
```
POST /accounts
Authorization: Bearer <token>        (role: BANK_ADMIN)
Content-Type: application/json

{
  "holder": "João da Silva",
  "accountNumber": "000123",
  "initialBalance": 100.00
}
```

### Response (201 Created)
```json
{
  "id": 1,
  "holder": "João da Silva",
  "accountNumber": "000123",
  "balance": 100.00
}
```

### Validações (Bean Validation no `CreateAccountRequest`)
- `holder`: obrigatório, não em branco, mínimo 3 caracteres.
- `accountNumber`: obrigatório, não em branco (formato validado também pelo VO `AccountNumber` no domínio).
- `initialBalance`: `@PositiveOrZero` (≥ 0). Mapeado para `Money`.

### Regras de negócio
- `accountNumber` **único** — se já existir, erro `409 Conflict` `ACCOUNT_NUMBER_ALREADY_EXISTS`.
- Saldo inicial ≥ 0 (garantido pelo domínio no `Account.create`).

### Autorização
- `BANK_ADMIN`.

### Erros
| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDATION_ERROR` | qualquer campo inválido (Bean Validation) |
| 409 | `ACCOUNT_NUMBER_ALREADY_EXISTS` | número de conta já cadastrado |
| 401 | `INVALID_TOKEN` | sem auth/ token inválido |
| 403 | (Spring default) | role inadequada |

> Adicionar `ACCOUNT_NUMBER_ALREADY_EXISTS` ao `ErrorCode` (BANK-4) e mapear a nova exceção `AccountNumberAlreadyExistsException` (criar no domínio, extends `DomainException`, → 409) no `GlobalExceptionHandler`.

## Estrutura esperada

```
features/createaccount/
├── CreateAccountController.kt
├── CreateAccountUseCase.kt
├── CreateAccountRequest.kt
└── CreateAccountResponse.kt
```

## Pontos críticos

1. **Controller enxuto** — só valida (`@Valid`), chama o use case e mapeia a response. **Sem regra de negócio.**
2. **Use case orquestra**: checa unicidade via `accountRepository.existsByAccountNumber(...)` → lança `AccountNumberAlreadyExistsException` se existir; senão `Account.create(...)` e `accountRepository.save(...)`.
3. **Unicidade também no banco** — o `UNIQUE` da coluna `account_number` (migration BANK-2) é a rede de segurança contra corrida; o use case dá a mensagem amigável. Tratar violação de constraint como fallback também.
4. **`initialBalance` → `Money`** na fronteira (request usa `BigDecimal`, nunca `Double`).
5. **Response sem dados sensíveis desnecessários** — devolve id/holder/número/saldo.

## Critérios de aceite

- [ ] `POST /accounts` com payload válido e role `BANK_ADMIN` → `201` + corpo da response.
- [ ] Conta persistida com saldo inicial correto (`BigDecimal`, escala 2).
- [ ] `accountNumber` duplicado → `409 ACCOUNT_NUMBER_ALREADY_EXISTS`.
- [ ] Campos inválidos → `400 VALIDATION_ERROR` com `fieldErrors`.
- [ ] Sem token → `401`; role `BANK_OPERATOR` → `403`.
- [ ] Endpoint documentado no Swagger (ver seção Documentação).

## Testes

### Unitários — `CreateAccountUseCaseTest` (MockK, mock do `AccountRepository`)
- cria conta quando `accountNumber` não existe (verifica `save` chamado, response correta).
- lança `AccountNumberAlreadyExistsException` quando já existe (verifica que `save` **não** é chamado).
- saldo inicial é mapeado corretamente para `Money`.

### Integração — `CreateAccountIntegrationTest` (Testcontainers, MockMvc, autenticado)
- `201` com payload válido (role admin) e persistência real verificável (buscar no banco/endpoint).
- `409` ao criar duas contas com o mesmo `accountNumber`.
- `400` com `holder` em branco / `initialBalance` negativo.
- `401` sem token; `403` com role `BANK_OPERATOR`.

## Documentação (Swagger)

Anotar o controller e DTOs:
- `@Tag(name = "Accounts", description = "Account management")` no controller.
- `@Operation(summary = "Create a new bank account", description = "...")` no método.
- `@ApiResponses`:
  - `201` — "Account created" (schema `CreateAccountResponse`).
  - `400` — "Validation error" (schema `ApiError`).
  - `409` — "Account number already exists" (schema `ApiError`).
  - `401` / `403`.
- `@SecurityRequirement(name = "bearer-jwt")` no endpoint.
- `@Schema` em cada campo de `CreateAccountRequest`/`CreateAccountResponse` com `description` e `example` (ex.: `holder` example "João da Silva", `initialBalance` example `100.00`).

**Aceite de documentação:** dá pra criar uma conta pelo Swagger UI (Authorize → Try it out) sem olhar o código.

## Notas técnicas

- `GET /accounts` (listar) pode entrar aqui como bônus **ou** ficar de fora — decisão do dev; se incluir, documentar e testar igual. Recomendação: incluir um `GET /accounts` simples (role `BANK_OPERATOR`) para facilitar os testes manuais das próximas features.
- Próxima task: **BANK-7** (Deposit).
