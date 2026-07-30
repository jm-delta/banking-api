# BANK-5 — Segurança: JWT + roles

## Contexto

Todos os endpoints bancários precisam de autenticação. Esta task adiciona **Spring Security com autenticação via JWT** e **autorização por roles** (`BANK_OPERATOR`, `BANK_ADMIN`), liberando apenas os endpoints públicos (Swagger e health).

Colocamos a segurança **antes das features** de propósito: como cada feature (BANK-6+) terá teste de integração hitando o endpoint real, a autenticação precisa existir antes — senão teríamos que reescrever os testes depois. Espelha o fluxo real da empresa, onde o JWT do identity-service já existe quando os endpoints são construídos.

Esta task entrega a **infraestrutura de segurança + um endpoint de emissão de token para desenvolvimento/teste** (login simples). Não é um identity-service completo — é o suficiente para autenticar e autorizar de forma realista neste desafio.

> **Escopo definido:** JWT + roles. **Sem multi-tenant** (sem `tenantId`).

## Escopo esperado

### Estrutura
```
src/main/kotlin/com/deltabank/banking/
├── infrastructure/
│   └── security/
│       ├── SecurityConfig.kt          (SecurityFilterChain)
│       ├── JwtService.kt              (gera e valida tokens)
│       ├── JwtAuthenticationFilter.kt (OncePerRequestFilter)
│       ├── JwtProperties.kt           (@ConfigurationProperties: secret, expiration)
│       └── BankUserDetails.kt / InMemoryUserConfig.kt (usuários de dev)
└── features/
    └── auth/
        ├── AuthController.kt          (POST /auth/login)
        ├── LoginUseCase.kt
        ├── LoginRequest.kt
        └── LoginResponse.kt           (accessToken, tokenType, expiresIn, roles)
```

### 1. Dependências
- `org.springframework.boot:spring-boot-starter-security`
- Biblioteca JWT: `io.jsonwebtoken:jjwt-api`, `jjwt-impl` (runtime), `jjwt-jackson` (runtime).
- Teste: `org.springframework.security:spring-security-test`.

### 2. Roles
- `BANK_OPERATOR` — opera contas (deposit, withdraw, transfer, consulta, comprovante).
- `BANK_ADMIN` — tudo do operator **+** operações administrativas (ex.: criar conta, CRUD de customer).

Mapeamento de autoridade Spring: usar prefixo `ROLE_` internamente (`ROLE_BANK_OPERATOR`) e `hasRole("BANK_OPERATOR")` nos endpoints. Documentar a convenção.

> A matriz **role × endpoint** definitiva é declarada em cada feature. Referência inicial:
> - `POST /accounts`, `Customer CRUD` → `BANK_ADMIN`
> - `deposit`, `withdraw`, `transfer`, `receipt`, `GET /accounts` → `BANK_OPERATOR` ou `BANK_ADMIN`

### 3. `JwtProperties` (`application.yml`)
```yaml
banking:
  security:
    jwt:
      secret: ${JWT_SECRET:change-me-dev-secret-min-256-bits-长长长}
      expiration-minutes: 60
```
- Secret via env var em produção; default só para dev. Documentar que o secret precisa ter tamanho adequado (HS256 ≥ 256 bits).

### 4. `JwtService`
- `generateToken(username, roles): String` — claims: `sub`, `roles`, `iat`, `exp`.
- `validateAndParse(token): Authentication?` — valida assinatura/expiração, extrai username e roles → `UsernamePasswordAuthenticationToken` com authorities.

### 5. `JwtAuthenticationFilter`
- `OncePerRequestFilter`: lê `Authorization: Bearer <token>`, valida via `JwtService`, popula o `SecurityContext`. Token ausente/ inválido → segue sem autenticar (o filter chain nega depois com 401/403).

### 6. `SecurityConfig`
```kotlin
@Configuration
@EnableWebSecurity
@EnableMethodSecurity            // habilita @PreAuthorize se preferir por método
class SecurityConfig(...) {
    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers(
                    "/auth/login",
                    "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                    "/actuator/health"
                ).permitAll()
                it.anyRequest().authenticated()
            }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }

    @Bean fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}
```
- Endpoints públicos: `/auth/login`, Swagger, `/v3/api-docs/**`, health.
- Todo o resto: autenticado.
- `BCryptPasswordEncoder` para as senhas dos usuários de dev.

### 7. Usuários de dev
- Configuração in-memory com 2 usuários (senhas com BCrypt): um `BANK_OPERATOR` e um `BANK_ADMIN`. Documentar credenciais no README (apenas dev).

### 8. `POST /auth/login`
- Request: `{ "username", "password" }`.
- Valida credenciais (contra os usuários in-memory, comparando com BCrypt).
- Sucesso → `200` `{ "accessToken", "tokenType": "Bearer", "expiresIn": <segundos>, "roles": [...] }`.
- Falha → `401` `INVALID_CREDENTIALS` (via `GlobalExceptionHandler` da BANK-4).

### 9. Integrar segurança ao Swagger (OpenAPI)
Adicionar o `SecurityScheme` bearer ao `OpenApiConfig` (BANK-4) para o botão **Authorize** funcionar no Swagger UI:
```kotlin
.components(Components().addSecuritySchemes("bearer-jwt",
    SecurityScheme().type(HTTP).scheme("bearer").bearerFormat("JWT")))
.addSecurityItem(SecurityRequirement().addList("bearer-jwt"))
```

## Pontos críticos

1. **Stateless** — sem sessão; cada request carrega o JWT. `SessionCreationPolicy.STATELESS`.
2. **Endpoints públicos corretos** — Swagger e health **têm** que ficar liberados, senão o critério de aceite geral (Swagger acessível) quebra.
3. **Senhas sempre com BCrypt** — nunca texto puro, nem nos usuários de dev.
4. **Secret fora do código** em produção (env var); default só para dev.
5. **401 vs 403** — sem token/ token inválido = `401 Unauthorized`; autenticado mas sem role = `403 Forbidden` (comportamento padrão do Spring). Garantir que ambos retornem corpo coerente (idealmente no formato `ApiError`; customizar `AuthenticationEntryPoint`/`AccessDeniedHandler` se necessário).
6. **CSRF desabilitado** por ser API stateless com JWT (documentar a decisão).

## Critérios de aceite

- [ ] `POST /auth/login` com credenciais válidas retorna `200` + JWT válido; inválidas retornam `401`.
- [ ] Chamar qualquer endpoint protegido sem token → `401`.
- [ ] Chamar endpoint protegido com token de role insuficiente → `403`.
- [ ] Swagger (`/swagger-ui.html`, `/v3/api-docs/**`) e health acessíveis **sem** token.
- [ ] Botão **Authorize** do Swagger UI funciona (envia `Bearer` nas chamadas).
- [ ] Senhas dos usuários de dev armazenadas com BCrypt.
- [ ] Roles `BANK_OPERATOR` e `BANK_ADMIN` funcionando via `hasRole`/`@PreAuthorize`.

## Testes

### Unitários
- **`JwtServiceTest`**: token gerado é válido; roundtrip preserva username/roles; token expirado é rejeitado; assinatura adulterada é rejeitada.
- **`LoginUseCaseTest`**: credenciais corretas retornam token; senha errada lança exceção de credenciais inválidas (mock do encoder/user store).

### Integração (Testcontainers + `spring-security-test`)
- **`SecurityIntegrationTest`**:
  - `GET /swagger-ui.html` sem token → `200`/`3xx` (acessível).
  - endpoint protegido sem token → `401`.
  - `POST /auth/login` válido → `200` + token; usar o token em um endpoint protegido → passa.
  - token de `BANK_OPERATOR` em endpoint que exige `BANK_ADMIN` → `403`.
- Pode-se usar `@WithMockUser(roles=["BANK_ADMIN"])` nos testes de integração das features (BANK-6+) para simplificar; documentar o padrão escolhido.

## Documentação

- **Swagger:** anotar `AuthController` com `@Tag("Auth")`, `@Operation` no `/auth/login`, `@Schema` nos `LoginRequest`/`LoginResponse`. Documentar que os demais endpoints exigem `Bearer`.
- **README** (seção "Autenticação"): como obter um token (`POST /auth/login`), as credenciais de dev, as roles e a matriz role × endpoint, e como usar o Authorize no Swagger. (Consolidação final na BANK-14.)

## Notas técnicas

- Este não é um identity-service real — usuários in-memory bastam para o desafio. Não persistir usuários no banco (a menos que o dev queira; então vira uma migration + entity, opcional).
- Sem `tenantId`/multi-tenant nesta versão do desafio.
- A partir daqui, **toda feature declara sua exigência de role** e **todo teste de integração de feature autentica** (via login real ou `@WithMockUser`).
- Próxima task: **BANK-6** (Create Account).
