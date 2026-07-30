# BANK-4 — Fundação web: GlobalExceptionHandler + OpenApiConfig

## Contexto

Antes de expor endpoints, precisamos de duas peças transversais de web que **todas as features vão reutilizar**:

1. Um **tratamento de erros centralizado** (`@RestControllerAdvice`) que traduz as exceptions de domínio (BANK-3) e erros de validação em respostas HTTP consistentes, com um corpo de erro padronizado.
2. A **configuração base do Swagger/OpenAPI** (`OpenApiConfig`) com título, versão, descrição e contato — a casca onde as features vão pendurar a documentação de cada endpoint.

Fazer isso agora, uma vez, evita que cada feature invente seu próprio formato de erro ou repita config. No projeto antigo, o handler lançava `IllegalArgumentException` genérica e o formato de erro variava (às vezes `ErrorResponse`, às vezes `Map`). Aqui padronizamos.

Esta task **não cria endpoints de negócio**. Ela pode criar um endpoint técnico mínimo só para validar o handler (ou testar via um controller de teste). O Swagger só terá conteúdo real quando as features chegarem (BANK-6+).

## Escopo esperado

### Estrutura
```
src/main/kotlin/com/deltabank/banking/
└── infrastructure/
    ├── web/
    │   ├── GlobalExceptionHandler.kt
    │   ├── ApiError.kt              (corpo de erro padrão)
    │   └── ErrorCode.kt            (enum de códigos de erro estáveis)
    └── config/
        └── OpenApiConfig.kt
```

### 1. Dependência (Swagger)
Adicionar ao `build.gradle.kts`:
- `org.springdoc:springdoc-openapi-starter-webmvc-ui` (versão compatível com Spring Boot 3.x).

### 2. Corpo de erro padrão (`ApiError`)
```kotlin
data class ApiError(
    val status: Int,
    val code: String,          // ex.: "insufficient_balance"
    val message: String,
    val path: String,
    val timestamp: OffsetDateTime = OffsetDateTime.now(),
    val fieldErrors: List<FieldError> = emptyList()
) {
    data class FieldError(val field: String, val message: String)
}
```

`ErrorCode` (enum) com códigos estáveis e legíveis (usados no `code` acima e documentados no Swagger):
`ACCOUNT_NOT_FOUND`, `INSUFFICIENT_BALANCE`, `INVALID_AMOUNT`, `SAME_ACCOUNT_TRANSFER`, `VALIDATION_ERROR`, `INTERNAL_ERROR` (e mais conforme surgirem nas features).

### 3. `GlobalExceptionHandler` (`@RestControllerAdvice`)
Mapear cada exception para o HTTP correto:

| Exception | HTTP | code |
|---|---|---|
| `AccountNotFoundException` | `404 Not Found` | `ACCOUNT_NOT_FOUND` |
| `InsufficientBalanceException` | `422 Unprocessable Entity` | `INSUFFICIENT_BALANCE` |
| `InvalidAmountException` | `422 Unprocessable Entity` | `INVALID_AMOUNT` |
| `SameAccountTransferException` | `422 Unprocessable Entity` | `SAME_ACCOUNT_TRANSFER` |
| `MethodArgumentNotValidException` (Bean Validation) | `400 Bad Request` | `VALIDATION_ERROR` (+ `fieldErrors` preenchido) |
| `Exception` (fallback) | `500 Internal Server Error` | `INTERNAL_ERROR` (não vazar stacktrace/detalhes internos) |

- Preencher `path` a partir do request.
- Para `MethodArgumentNotValidException`, iterar `bindingResult.fieldErrors` e montar a lista `fieldErrors`.
- Logar em nível apropriado (warn para erros de cliente 4xx, error para 5xx).

> Dica: um `sealed class DomainException` na BANK-3 permite um único `@ExceptionHandler(DomainException::class)` que resolve status/code via `when`. Alternativa aceitável: um handler por exception.

### 4. `OpenApiConfig`
```kotlin
@Configuration
class OpenApiConfig {
    @Bean
    fun bankingOpenApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("Banking API")
                .version("v1")
                .description("Learning banking API — hexagonal architecture + feature slices")
                .contact(Contact().name("Delta Global Bank").email("dev@deltaglobalbank.com.br"))
        )
}
```
> O esquema de segurança (bearer JWT) no OpenAPI entra na **BANK-5** junto com a config de segurança, para o botão "Authorize" do Swagger funcionar.

### 5. Configuração do springdoc (`application.yml`)
```yaml
springdoc:
  swagger-ui:
    path: /swagger-ui.html
  api-docs:
    path: /v3/api-docs
```

## Pontos críticos

1. **Formato de erro único** para toda a API — nenhuma feature deve inventar o seu.
2. **Nunca vazar detalhes internos** no fallback 500 (sem stacktrace, sem mensagem de exception crua no corpo).
3. **Códigos de erro estáveis** (`ErrorCode`) — o front/consumidor depende deles; documentá-los.
4. **422 vs 400**: erros de **regra de negócio** (saldo insuficiente, valor inválido de domínio) = `422`; erros de **formato/validação de payload** (Bean Validation) = `400`. Manter a distinção consistente.
5. O `OpenApiConfig` é só a casca; o conteúdo de cada endpoint (`@Operation`, `@ApiResponse`, `@Schema`) é responsabilidade de cada feature.

## Critérios de aceite

- [ ] `springdoc` no classpath; `/swagger-ui.html` e `/v3/api-docs` acessíveis (ainda sem endpoints de negócio).
- [ ] `GlobalExceptionHandler` mapeia todas as exceptions de domínio da BANK-3 para os HTTP/`code` da tabela.
- [ ] `MethodArgumentNotValidException` retorna `400` com `fieldErrors` preenchido campo a campo.
- [ ] Fallback `500` genérico sem vazar detalhes internos.
- [ ] Corpo de erro segue o `ApiError` padrão em todos os casos.
- [ ] `OpenApiConfig` com título/versão/descrição/contato aparecendo no Swagger UI.

## Testes

### Unitários / slice web (`@WebMvcTest` + MockMvc)
Criar um controller de teste mínimo (ou usar `@WebMvcTest` apontando para um controller fake que lança as exceptions) para exercitar o handler:
- lançar `AccountNotFoundException` → resposta `404` com `code = ACCOUNT_NOT_FOUND` e corpo `ApiError`.
- lançar `InsufficientBalanceException` → `422`, `code = INSUFFICIENT_BALANCE`.
- lançar `InvalidAmountException` → `422`.
- lançar `SameAccountTransferException` → `422`.
- enviar payload que viola Bean Validation → `400` com `fieldErrors` não vazio.
- exception não mapeada → `500` com `code = INTERNAL_ERROR` e **sem** stacktrace no corpo.

### Integração leve
- Teste `@SpringBootTest` verificando que `/v3/api-docs` responde `200` e contém o título "Banking API".

## Documentação

- Esta task **é** parte da infraestrutura de documentação: entrega o `OpenApiConfig` base.
- Documentar no README (seção "Erros da API") a tabela de `ErrorCode` → HTTP e o formato do `ApiError`. (Versão final consolidada na BANK-14.)

## Notas técnicas

- Não adicionar segurança aqui — o `SecurityScheme` bearer no OpenAPI e o `SecurityFilterChain` vêm na BANK-5.
- Se optar pelo `sealed class DomainException`, garantir que a BANK-3 já a definiu como base das exceptions; ajustar se necessário.
- Próxima task: **BANK-5** (segurança JWT + roles).
