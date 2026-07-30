# BANK-13 — Revisão e consolidação dos testes

## Contexto

Ao longo das tasks anteriores, cada feature entregou seus próprios testes. Esta task **fecha o requisito de qualidade de testes**: revisa a suíte inteira, cobre as lacunas que ficaram (principalmente ramos de erro) e garante que tudo roda verde.

Não há gate de cobertura nem ferramenta de coverage — o foco é ter **testes bons e confiáveis**: unitários com **MockK** e de integração com **Testcontainers**.

Esta é uma task de consolidação — não adiciona features, mas pode adicionar/ajustar testes.

## Escopo esperado

### 1. Revisão da suíte
Garantir que existem testes para:
- **Domínio (unitários, sem Spring)**: `Account` (deposit/withdraw/sendTed/receiveTed), value objects (`Money`, `AccountNumber`, `Email`, `Phone`), incluindo os casos de exceção.
- **Use cases (unitários com MockK)**: mock dos repository ports; verificar orquestração, exceções propagadas e que `save` é (ou não é) chamado.
- **Integração (Testcontainers)**: endpoints e persistência reais dos fluxos principais (create/deposit/withdraw/transfer/receipt/customer CRUD) e da segurança (autorizado/negado).

### 2. Fechar lacunas (com foco em erro)
Priorizar os caminhos de **erro/exceção**, que costumam ficar descobertos:
- saldo insuficiente (saque e TED);
- conta/transação/cliente inexistente (404);
- número de conta / email / telefone duplicado (409);
- transferência para a mesma conta;
- validações de payload (400).

### 3. Suíte verde
- Rodar a suíte completa e garantir que **todos os testes passam** de forma estável.

## Pontos críticos

1. **MockK para unitários** — padrão de mocking do projeto (nada de Mockito).
2. **Cobrir ramos de erro**, não só o caminho feliz.
3. **Testes estáveis** — sem depender de ordem de execução, tempo real ou dados externos; Testcontainers para o banco.
4. **Testes de domínio são a prioridade** — é onde as regras de negócio (e o bug histórico do saque) precisam estar blindadas.

## Critérios de aceite

- [ ] `./gradlew test` roda toda a suíte (unit + integração) e passa.
- [ ] Domínio, use cases e integração dos fluxos principais cobertos por testes.
- [ ] Ramos de erro (saldo insuficiente, not found, duplicidade, mesma conta, validação) testados.
- [ ] Nenhum teste frágil/intermitente.

## Testes

- Esta task **é sobre** os testes: revisar, completar lacunas e garantir verde.
- Rodar a suíte completa localmente e confirmar.

## Documentação

- Atualizar o README (seção "Testes"): como rodar `./gradlew test`, o que é testado (unit com MockK + integração com Testcontainers) e a nota de que Testcontainers exige Docker. (Consolidação final na BANK-14.)

## Notas técnicas

- Se o CI existir, garantir que o passo de teste sobe o Docker (Testcontainers exige Docker no runner).
- Próxima task: **BANK-14** (README + revisão final).
