# BANK-13 — Cobertura de testes + gate JaCoCo

## Contexto

Ao longo das tasks anteriores, cada feature entregou seus próprios testes. Esta task **fecha o requisito de qualidade de testes**: liga o **gate de cobertura do JaCoCo** (falhar o build abaixo do mínimo), revisa lacunas de cobertura e garante que a suíte inteira roda verde.

O JaCoCo já foi configurado para **gerar relatório** na BANK-1; aqui ativamos o **enforcement**.

Esta é uma task de consolidação — não adiciona features, mas pode adicionar/ajustar testes para atingir a meta.

## Escopo esperado

### 1. Gate de cobertura (`build.gradle.kts`)
Configurar `jacocoTestCoverageVerification` com mínimo **≥ 80%** de instruções nos pacotes `domain` e `features`, e amarrar ao `check`:

```kotlin
tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            element = "PACKAGE"
            includes = listOf(
                "com.deltabank.banking.domain.*",
                "com.deltabank.banking.features.*"
            )
            limit {
                counter = "INSTRUCTION"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
tasks.check { dependsOn(tasks.jacocoTestCoverageVerification) }
tasks.jacocoTestReport { dependsOn(tasks.test) }
```

### 2. Exclusões justas
Excluir do cálculo o que não é lógica testável:
- `BankingApplication.kt` (bootstrap),
- classes de configuração (`config/`, `OpenApiConfig`, `SecurityConfig`) — a critério, mas documentar,
- DTOs puros sem lógica (opcional).

Documentar as exclusões no build para não "inflar" a cobertura escondendo código de negócio.

### 3. Revisão de lacunas
- Rodar `jacocoTestReport`, abrir o HTML, identificar ramos não cobertos em `domain` e `features`.
- Priorizar caminhos de **erro/exceção** (costumam ficar descobertos): saldo insuficiente, conta/transação/cliente inexistente, duplicidade, validações.

## Pontos críticos

1. **Meta é em `domain` + `features`** — não diluir com pacotes de infraestrutura para "maquiar" o número. O domínio deve estar perto de 100%.
2. **Cobrir ramos de erro**, não só o caminho feliz.
3. **Gate no `check`** — `./gradlew check` (e o CI) falha se a cobertura cair abaixo de 80%.
4. **Sem testes frágeis** — evitar testes que dependem de ordem, tempo real ou dados externos; usar MockK e Testcontainers como já padronizado.

## Critérios de aceite

- [ ] `./gradlew check` roda toda a suíte (unit + integração) e o gate de cobertura.
- [ ] Cobertura de instruções ≥ 80% em `domain` e `features` (idealmente domínio ~100%).
- [ ] Build **falha** propositalmente se a cobertura cair abaixo do mínimo (validado removendo um teste temporariamente, depois revertendo).
- [ ] Relatório JaCoCo (HTML + XML) gerado em `build/reports/jacoco/`.
- [ ] Exclusões documentadas e justificadas.

## Testes

- Esta task **é sobre** os testes: garantir que todos passam e a cobertura atinge a meta.
- Adicionar os testes que faltarem para fechar lacunas (especialmente ramos de exceção).
- Rodar a suíte completa localmente e confirmar verde.

## Documentação

- Atualizar o README (seção "Testes e cobertura"): como rodar `./gradlew test`, `./gradlew check`, onde ver o relatório JaCoCo, e qual a meta de cobertura. (Consolidação final na BANK-14.)

## Notas técnicas

- Se o CI existir, garantir que o passo de teste sobe o Docker (Testcontainers exige Docker no runner).
- Próxima task: **BANK-14** (README + revisão final).
