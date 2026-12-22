# FinCore — API de Gestão Financeira

Projeto desenvolvido em **Java com Spring Boot** para o **Desafio DEV1** do Processo Seletivo **CODE[] Jr. 2027.1**.
A API permite cadastrar receitas e despesas, consultar contas vencidas, liquidar lançamentos, gerar recorrências mensais e acompanhar o fluxo de caixa.

Os detalhes das decisões, dificuldades e uso de IA estão no [`relatorio-tecnico.md`](./relatorio-tecnico.md).

## Tecnologias

- **Java 21** e **Maven**
- **Spring Boot 3.3.5** (API REST na porta `8080`)
- **Spring Data JPA** (comunicação com o banco)
- **SQLite** (cria o arquivo local `fincore.db` sozinho, sem precisar instalar banco externo)

## Estrutura básica

Dentro de `src/main/java/com/fincore/`:

- `domain/Transacao.java` — modelo dos dados da transação
- `repository/TransacaoRepository.java` — acesso ao banco SQLite
- `service/TransacaoService.java` — regras de negócio e cálculos
- `controller/TransacaoController.java` — rotas HTTP (`/api/transacoes`)
- `FinCoreApplication.java` — arquivo principal para iniciar o projeto

## Como rodar no seu computador

1. Baixe o repositório na branch certa:
   ```bash
   git clone [https://github.com/juanrlx7/fincore-code-challenge.git](https://github.com/juanrlx7/fincore-code-challenge.git)
   cd fincore-code-challenge
   git checkout feature/code-challenge
   ```
2. Abra a pasta do projeto na sua IDE Java de preferência (IntelliJ, VS Code, Eclipse) e execute a classe `FinCoreApplication.java` ou rode direto pelo terminal com Maven:
   ```bash
   mvn spring-boot:run
3. Para confirmar que subiu, abra no navegador:
   `http://localhost:8080/api/transacoes/status/PENDENTE`
   *(com o banco novo, deve aparecer `[]`).*

## Regras principais

- **Valores:** usa `BigDecimal` (precisão decimal) e não aceita valor zero ou negativo.
- **Liquidação:** impede liquidar a mesma transação duas vezes.
- **Recorrências:** em meses mais curtos, ajusta para o último dia válido (ex.: dia `31` vira `28` em fevereiro) e não duplica lançamentos já criados.
- **Fluxo de caixa:** usa `dataLiquidacao` para o saldo realizado (`LIQUIDADO`) e `dataVencimento` para os valores pendentes e a projeção (`PENDENTE`).

## Rotas disponíveis

| Método | Rota | O que faz |
| --- | --- | --- |
| `POST` | `/api/transacoes` | Cadastra uma nova transação |
| `PUT` | `/api/transacoes/{id}` | Atualiza uma transação existente |
| `GET` | `/api/transacoes/status/{status}` | Lista por status (`PENDENTE`, `LIQUIDADO`, `CANCELADO`) |
| `GET` | `/api/transacoes/vencidas?dataReferencia=YYYY-MM-DD` | Lista pendentes vencidas (padrão: hoje) |
| `PATCH` | `/api/transacoes/{id}/liquidar?dataLiquidacao=YYYY-MM-DD` | Liquida a transação (padrão: hoje) |
| `POST` | `/api/transacoes/recorrentes?anoInicial=2027&mesInicial=1&diaDesejado=31&quantidadeMeses=3` | Gera parcelas mensais sem duplicar |
| `GET` | `/api/transacoes/fluxo-de-caixa?inicio=2026-12-01&fim=2027-03-31` | Mostra realizado, pendentes e projeção (`categoria` opcional) |

## Exemplos rápidos de teste (PowerShell)

As rotas `GET` funcionam direto no navegador. Para testar as demais no **Postman**, **Insomnia** ou no **Terminal do Windows (PowerShell)**, use os comandos abaixo em sequência:

```powershell
# 1. Cadastrar
Invoke-RestMethod -Uri "http://localhost:8080/api/transacoes" -Method Post -ContentType "application/json" -Body '{"descricao":"Freela Design","categoria":"Servicos","tipo":"RECEITA","valor":1500.00,"dataVencimento":"2026-12-25","status":"PENDENTE"}'

# 2. Atualizar
Invoke-RestMethod -Uri "http://localhost:8080/api/transacoes/1" -Method Put -ContentType "application/json" -Body '{"descricao":"Freela Design Atualizado","categoria":"Servicos","tipo":"RECEITA","valor":1800.00,"dataVencimento":"2026-12-25","status":"PENDENTE"}'

# 3. Liquidar (rodar 2x testa o bloqueio de duplicidade)
Invoke-RestMethod -Uri "http://localhost:8080/api/transacoes/1/liquidar?dataLiquidacao=2026-12-21" -Method Patch

# 4. Gerar 3 recorrências (fev/2027 ajusta para dia 28)
Invoke-RestMethod -Uri "http://localhost:8080/api/transacoes/recorrentes?anoInicial=2027&mesInicial=1&diaDesejado=31&quantidadeMeses=3" -Method Post -ContentType "application/json" -Body '{"descricao":"Aluguel Escritorio","categoria":"Fixo","tipo":"DESPESA","valor":1200.00,"status":"PENDENTE"}'

# 5. Consultar fluxo de caixa
Invoke-RestMethod -Uri "http://localhost:8080/api/transacoes/fluxo-de-caixa?inicio=2026-12-01&fim=2027-03-31"
```

## Autor

**Juan Carlos de Andrade Loures** — CODE[] Jr. 2027.1 (branch `feature/code-challenge`).# fincore-code-challenge
Núcleo de gestão financeira FinCore
