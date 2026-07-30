# BANK-11 — Domain + persistência: Customer

## Contexto

O sistema também gerencia **clientes** (customers). Esta task cria a camada de domínio e persistência do `Customer`, no mesmo modelo de domínio rico da BANK-3 (domain puro, entity JPA separada, mapper, port + adapter). Sem endpoints ainda — o CRUD vem na BANK-12.

No projeto antigo, o `Customer` (`Client`) tinha validação espalhada no service (`if (!email.contains("@"))`, checagem de tamanho de telefone) e nomes em português. Aqui as validações viram **value objects** auto-validáveis (`Email`, `Phone`) e o domínio fica limpo.

## Estrutura esperada

```
src/main/kotlin/com/deltabank/banking/
├── domain/
│   └── customer/
│       ├── Customer.kt                 (aggregate root)
│       ├── CustomerRepository.kt       (port)
│       ├── CustomerExceptions.kt       (CustomerNotFoundException, EmailAlreadyExistsException, ...)
│       └── vo/
│           ├── Email.kt
│           └── Phone.kt
└── infrastructure/
    └── persistence/
        └── customer/
            ├── CustomerEntity.kt
            ├── CustomerJpaRepository.kt
            ├── CustomerMapper.kt
            └── CustomerRepositoryAdapter.kt   (implements CustomerRepository)
```

## Decisão importante

- `Email` e `Phone` são **value objects imutáveis** com validação no `init`. Para atualizar, substitui-se o valor inteiro.
- `Customer` é aggregate root com fábrica `create`/`restore` e métodos de mutação (`updateContact`, `updateName`) — sem setters públicos crus.

## Pontos críticos

### 1. Value objects
- **`Email`**: valida formato (regex razoável de e-mail; rejeita branco). Normaliza para lowercase.
- **`Phone`**: valida tamanho 10–15 dígitos (regra herdada do projeto antigo) — ou E.164 (`^\+?\d{10,15}$`). Escolher e documentar. Rejeita não-numérico.

### 2. `Customer` aggregate root
- Estado: `id: Long?`, `name`, `email: Email`, `phone: Phone`.
- Invariantes no `create`: `name` não vazio, mínimo 3 caracteres.
- Métodos: `create(...)`, `restore(...)`, `updateName(newName)`, `updateContact(newEmail, newPhone)`.
- Sem lógica de persistência dentro do domínio.

### 3. Migration
Adicionar `V3__create_customer_table.sql` (Flyway) casando com `CustomerEntity`:
```sql
CREATE TABLE customer (
    id       BIGSERIAL PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    phone    VARCHAR(30)  NOT NULL UNIQUE
);
```

### 4. Repository port
```kotlin
interface CustomerRepository {
    fun save(customer: Customer): Customer
    fun findById(id: Long): Customer?
    fun findAll(): List<Customer>
    fun existsByEmail(email: Email): Boolean
    fun existsByPhone(phone: Phone): Boolean
    fun deleteById(id: Long)
}
```
> Retorna tipos de domínio; `null` em vez de `Optional`.

### 5. Entity / mapper / adapter
- `CustomerEntity` com anotações JPA mapeando `customer`. `email`/`phone` persistidos como `String` (o VO converte na fronteira via mapper).
- Mappers `toDomain`/`toEntity` (extension functions).
- `CustomerRepositoryAdapter` implementa o port delegando ao `CustomerJpaRepository`.

## Critérios de aceite

- [ ] Pacote `domain/customer` sem imports de Spring/JPA.
- [ ] `Email` e `Phone` como VOs com validação no `init`.
- [ ] `Customer` aggregate com `create`/`restore`/`updateName`/`updateContact`.
- [ ] Migration `V3` criando `customer`; `ddl-auto=validate` continua subindo.
- [ ] Port `CustomerRepository` + adapter implementado.
- [ ] Testes unitários (VOs + aggregate) e integração (adapter) passando.

## Testes

### Unitários (sem Spring)
- **`EmailTest`**: aceita válido; normaliza lowercase; rejeita sem `@`, branco, formato inválido.
- **`PhoneTest`**: aceita dentro do tamanho; rejeita curto/longo/não-numérico.
- **`CustomerTest`**: `create` com nome válido; rejeita nome vazio/curto; `updateContact` troca email/phone; `updateName` altera nome.

### Integração — `CustomerRepositoryAdapterIntegrationTest` (Testcontainers)
- `save` persiste e `findById` reidrata corretamente.
- `existsByEmail`/`existsByPhone` corretos.
- `deleteById` remove.
- unicidade de email/phone respeitada (constraint do banco).

## Documentação

- Sem Swagger (sem endpoints). A documentação de API do customer é da BANK-12.
- Nota no README: value objects de contato e a separação domínio vs entity (breve).

## Notas técnicas

- Não criar controllers/use cases aqui.
- Manter consistência com o padrão da BANK-3 (mesma organização de pastas, mesmo estilo de mapper/adapter).
- Próxima task: **BANK-12** (Customer CRUD).
