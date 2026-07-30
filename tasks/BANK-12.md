# BANK-12 — Feature: Customer CRUD

## Contexto

Expõe o gerenciamento de clientes via REST, consumindo o domínio/persistência da BANK-11. São as operações clássicas de CRUD: criar, listar, buscar por id, atualizar e excluir. Segue o mesmo padrão de slice das features bancárias.

Diferente das features bancárias (que são operações pontuais), aqui há **5 operações**. Cada uma é um use case próprio; os controllers podem ser agrupados em um `CustomerController` com os 5 métodos (decisão do dev — manter enxuto e delegar aos use cases).

## Comportamento esperado

### Endpoints
| Método | Rota | Role | Descrição |
|---|---|---|---|
| POST | `/customers` | `BANK_ADMIN` | Cria cliente |
| GET | `/customers` | `BANK_OPERATOR`+ | Lista clientes |
| GET | `/customers/{id}` | `BANK_OPERATOR`+ | Busca por id |
| PUT | `/customers/{id}` | `BANK_ADMIN` | Atualiza cliente |
| DELETE | `/customers/{id}` | `BANK_ADMIN` | Exclui cliente |

### POST /customers
Request:
```json
{ "name": "João da Silva", "email": "joao@exemplo.com", "phone": "11999998888" }
```
Response (201):
```json
{ "id": 1, "name": "João da Silva", "email": "joao@exemplo.com", "phone": "11999998888" }
```

### PUT /customers/{id}
- Mesmo corpo do POST. Atualiza nome/email/phone. Response `200`.

### DELETE /customers/{id}
- Response `204 No Content`.

### Validações (Bean Validation no request + VOs no domínio)
- `name`: obrigatório, mínimo 3 caracteres.
- `email`: `@Email` / não branco (formato definitivo validado pelo VO `Email`).
- `phone`: obrigatório (formato validado pelo VO `Phone`).

### Regras de negócio
- `email` único → `409 EMAIL_ALREADY_EXISTS`.
- `phone` único → `409 PHONE_ALREADY_EXISTS`.
- buscar/atualizar/excluir id inexistente → `404 CUSTOMER_NOT_FOUND`.

### Erros
| HTTP | code | Quando |
|---|---|---|
| 400 | `VALIDATION_ERROR` | campo inválido |
| 404 | `CUSTOMER_NOT_FOUND` | id inexistente (get/put/delete) |
| 409 | `EMAIL_ALREADY_EXISTS` | email duplicado |
| 409 | `PHONE_ALREADY_EXISTS` | phone duplicado |
| 401/403 | — | auth/role |

> Adicionar os novos `ErrorCode` e mapear as exceções (`CustomerNotFoundException`, `EmailAlreadyExistsException`, `PhoneAlreadyExistsException` da BANK-11) no `GlobalExceptionHandler`.

## Estrutura esperada

```
features/customer/
├── CustomerController.kt
├── CreateCustomerUseCase.kt
├── ListCustomersUseCase.kt
├── GetCustomerUseCase.kt
├── UpdateCustomerUseCase.kt
├── DeleteCustomerUseCase.kt
├── CustomerRequest.kt        (create/update podem compartilhar ou separar)
└── CustomerResponse.kt
```

## Pontos críticos

1. **Um use case por operação** — mantém cada um testável isoladamente. O controller só orquestra HTTP.
2. **Unicidade no create e no update** — no update, checar duplicidade **ignorando o próprio registro** (email/phone que já pertencem ao cliente sendo editado não devem colidir consigo mesmos).
3. **DELETE idempotente-ish** — excluir id inexistente → `404` (ou `204`? escolher e documentar; recomendação: `404` para dar feedback claro).
4. **VOs na fronteira** — request `String` → `Email`/`Phone` no use case/domínio.
5. **Response sem campos sensíveis extras** — id/name/email/phone.

## Critérios de aceite

- [ ] Os 5 endpoints funcionam conforme a tabela (status codes corretos).
- [ ] Unicidade de email e phone respeitada no create e no update (sem falso-positivo consigo mesmo).
- [ ] id inexistente → `404` em get/put/delete.
- [ ] Campos inválidos → `400` com `fieldErrors`.
- [ ] Roles aplicadas (create/update/delete = admin; leitura = operator+).
- [ ] Sem token → `401`.
- [ ] Todos os endpoints documentados no Swagger.

## Testes

### Unitários (MockK, mock do `CustomerRepository`)
- **`CreateCustomerUseCaseTest`**: cria quando email/phone livres; `EmailAlreadyExistsException`/`PhoneAlreadyExistsException` quando duplicados (`save` não chamado).
- **`GetCustomerUseCaseTest`**: retorna existente; `CustomerNotFoundException` quando não existe.
- **`UpdateCustomerUseCaseTest`**: atualiza; `404` se não existe; unicidade ignorando o próprio id.
- **`DeleteCustomerUseCaseTest`**: exclui existente; `404` se não existe.
- **`ListCustomersUseCaseTest`**: retorna a lista mapeada.

### Integração — `CustomerCrudIntegrationTest` (Testcontainers, MockMvc, autenticado)
- fluxo completo: POST cria (`201`) → GET lista/por id (`200`) → PUT atualiza (`200`) → DELETE (`204`) → GET por id (`404`).
- email duplicado → `409`; phone duplicado → `409`.
- validação inválida → `400`.
- matriz de roles: leitura com `BANK_OPERATOR` passa; create/delete com `BANK_OPERATOR` → `403`.
- sem token → `401`.

## Documentação (Swagger)

- `@Tag(name = "Customers", description = "Customer management")` no controller.
- `@Operation` em cada método (summary claro por operação).
- `@ApiResponses` por endpoint cobrindo `200/201/204`, `400`, `404`, `409`, `401/403` (schema `ApiError` nos erros).
- `@Parameter` nos paths `id`.
- `@Schema` com description + example em `CustomerRequest`/`CustomerResponse`.
- `@SecurityRequirement(name = "bearer-jwt")` em todos.

**Aceite de doc:** CRUD completo operável pelo Swagger UI.

## Notas técnicas

- Com esta task, todas as features (bancárias + customer) estão completas.
- Próxima task: **BANK-13** (revisão e consolidação dos testes).
