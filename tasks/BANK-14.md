# BANK-14 — README + revisão final

## Contexto

Última task: consolidar a documentação do projeto no `README.md` e fazer a **revisão final** contra todos os critérios de aceite do desafio (§8 da spec). É o "empacotamento" que torna o projeto apresentável e reproduzível por qualquer pessoa.

## Escopo esperado

### 1. `README.md` completo
Reunir (e finalizar) o que foi sendo anotado nas tasks anteriores. Seções mínimas:

1. **Visão geral** — o que é o projeto (API bancária de aprendizado) e o objetivo.
2. **Arquitetura** — explicação do Hexagonal + Feature Slices: as três camadas (`domain`, `features`, `infrastructure`), a regra de dependência, e por que `Account` (domínio) é separado de `AccountEntity` (JPA). Incluir a árvore de pacotes.
3. **Stack** — Kotlin, Spring Boot 3.x, PostgreSQL, Flyway, springdoc, Spring Security/JWT, JUnit5/MockK/Testcontainers.
4. **Como rodar**
   - subir o banco: `docker-compose up -d`;
   - rodar a app: `./gradlew bootRun`;
   - variáveis de ambiente relevantes (ex.: `JWT_SECRET`).
5. **Autenticação** — como obter token (`POST /auth/login`), credenciais de dev, roles (`BANK_OPERATOR`, `BANK_ADMIN`), matriz role × endpoint, e como usar o Authorize no Swagger.
6. **Documentação da API (Swagger)** — URLs `/swagger-ui.html` e `/v3/api-docs`.
7. **Endpoints** — tabela resumo de todos (método, rota, role, descrição).
8. **Erros** — formato do `ApiError` e a tabela `ErrorCode` → HTTP.
9. **Testes** — `./gradlew test`; o que é testado (unit com MockK + integração com Testcontainers) e nota sobre Docker para Testcontainers.
10. **Estrutura de pastas** — mapa do projeto.

### 2. Revisão final (checklist da spec §8)
Passar por cada critério de aceite geral do desafio e confirmar:

- [ ] Projeto compila e roda (`./gradlew bootRun`) contra o PostgreSQL do docker-compose.
- [ ] Estrutura segue o layout hexagonal + feature-slice.
- [ ] `domain` com **zero** imports de Spring/JPA.
- [ ] Deposit, Withdraw, Transfer(TED), Receipt e Customer CRUD funcionam ponta a ponta.
- [ ] Dinheiro em `BigDecimal` em todo o código.
- [ ] Flyway aplica migrations; `ddl-auto=validate`.
- [ ] Segurança protege endpoints bancários; Swagger e health públicos.
- [ ] Swagger documenta todos os endpoints com exemplos.
- [ ] Testes passam (unit com MockK + integração com Testcontainers).
- [ ] README explica rodar, testar e a arquitetura.
- [ ] Tudo em inglês (código + estrutura de pastas); sem código morto.

### 3. Limpeza final
- Remover código morto / TODOs / comentários obsoletos.
- Conferir que não sobrou nada em português no código ou nos nomes de pasta/arquivo.
- Conferir que não há `Double` em fluxo de dinheiro, nem `IllegalArgumentException`/`RuntimeException` genéricas remanescentes.
- Conferir que não há entities/repositories não usados (o `Pessoa` do projeto antigo não deve ter equivalente).

## Pontos críticos

1. **README reproduzível** — alguém que nunca viu o projeto consegue subir e testar seguindo só o README.
2. **Swagger como prova viva** — a documentação de API é o Swagger; o README aponta para ele, não duplica cada endpoint em detalhe.
3. **Revisão honesta** — se algum critério da §8 não passar, é bug a corrigir, não a "documentar como limitação".

## Critérios de aceite

- [ ] `README.md` com todas as seções acima, testado por um "cold start" (seguir o passo a passo do zero).
- [ ] Todos os itens do checklist §8 verificados e passando.
- [ ] Código limpo, em inglês, sem restos do projeto antigo.
- [ ] Suíte completa verde (`./gradlew test`).

## Testes

- Não adiciona testes novos; roda a suíte completa uma última vez e confirma verde.
- Faz um teste manual de fumaça via Swagger: login → criar conta → depositar → sacar → transferir → comprovante → CRUD de customer.

## Documentação

- Esta task **é** a documentação final (README).
- Garantir que o Swagger está completo e coerente com o README.

## Notas técnicas

- Opcional (bônus, se sobrar tempo): coleção Postman/HTTP file, GitHub Actions rodando `./gradlew check`, diagrama da arquitetura.
- Fim do desafio.
