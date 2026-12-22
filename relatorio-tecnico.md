# Relatório Técnico — DEV1: Sistema de Gestão Financeira (FinCore)

- **Candidato:** Juan Carlos de Andrade Loures
- **Processo Seletivo:** CODE[] Jr. 2027.1 — Desafio DEV1
- **Repositório:** https://github.com/juanrlx7/fincore-code-challenge
- **Branch:** feature/code-challenge
- **Status do MVP:** Implementado e validado localmente (porta 8080, SQLite)

## 1. Contextualização do Problema
A FinCore (empresa fictícia em expansão) controla receitas, despesas e compromissos financeiros em planilhas dispersas, sem visão confiável de saldo disponível, contas vencidas e obrigações futuras. O objetivo é construir o núcleo de um sistema que centralize esses registros e preserve a integridade financeira.

## 2. Interpretação do Desafio
O MVP (~12h efetivas) priorizou quatro funcionalidades centrais:
1. **Cadastro de transações:** CRUD de receitas/despesas com ID, descrição, categoria, tipo, valor positivo, data de vencimento, status (`PENDENTE`, `LIQUIDADO`, `CANCELADO`) e data de liquidação quando liquidado.
2. **Contas a pagar e a receber:** consulta de compromissos pendentes, liquidados e vencidos (vencimento anterior à data de referência), separando receitas e despesas, com liquidação idempotente (impedindo liquidar a mesma transação duas vezes).
3. **Transações recorrentes:** geração mensal para um período informado sem duplicar lançamentos em reexecuções, com regra documentada para meses com menos dias.
4. **Fluxo de caixa e relatórios:** consultas por período e categoria com receitas/despesas liquidadas, saldo realizado, valores pendentes e projeção, diferenciando explicitamente data de vencimento e data de liquidação.

## 3. Arquitetura e Abordagem Escolhida
Separação em camadas para isolar interface, regras de negócio e persistência:
- **Interface de acesso:** controllers REST (como `TransacaoController`) expondo os endpoints da API.
- **Regras de negócio:** camada de serviço responsável por validações, liquidação sem duplicidade, geração de recorrências e cálculos do fluxo de caixa.
- **Persistência:** Spring Data JPA com banco local SQLite (`fincore.db`), dispensando configuração de servidor externo.

## 4. Principais Decisões Técnicas e Trade-offs
- **Stack Java + Spring Boot:** escolha alinhada à base acadêmica (2 períodos), usando Maven e Spring Data JPA para reduzir SQL manual.
- **Persistência com SQLite:** priorizada pela facilidade de execução local e reprodutibilidade sem infraestrutura externa. Trade-off: menor adequação a cenários de alta concorrência em produção quando comparado a bancos como PostgreSQL.
- **Representação monetária:** adotada precisão decimal `BigDecimal` em vez de `float`/`double`, evitando erros de arredondamento em operações financeiras.
- **Separação de datas no fluxo de caixa:** a `dataLiquidacao` é utilizada para apurar o saldo realizado (valores efetivamente recebidos/pagos no período), enquanto a `dataVencimento` rege o controle de contas pendentes, vencidas e a projeção futura.
- **Regra de recorrência para meses curtos:** ex.: quando o dia desejado não existir no mês (como dia 31 em fevereiro ou abril), a data de vencimento é ajustada para o último dia válido daquele mês.
- Trade-off: mantém a competência mensal sem pular o lançamento para o mês seguinte, com leve antecipação pontual do dia de vencimento.
- **Prevenção de duplicidades:** validação para impedir a liquidação repetida da mesma transação e checagem de ocorrência existente na geração de recorrências.
- **Escopo (YAGNI):** priorizou-se o núcleo funcional e o tratamento de erros antes de Docker, testes automatizados, Swagger ou interface gráfica.

## 5. Dificuldades Encontradas
- **Ambiente corporativo sem JDK:** no computador do trabalho o comando `java` não estava disponível; por isso, a compilação, execução e validação local do Spring Boot foram realizadas no computador pessoal.
- **Pouca familiaridade com SQL:** mitigada com SQLite local e abstração via JPA, mantendo foco nas regras de negócio.
- **Curva de aprendizado em Java, Spring Boot e terminal:** por ter pouca familiaridade com a stack, encontrei dificuldades iniciais na configuração do ambiente local, na conexão entre camadas, em erros de compilação (como duplicação em `Transacao.java`) e na sintaxe de requisições no PowerShell. Todos os pontos foram superados com pesquisa, apoio de IA para compreender os erros, troca de `curl.exe` por `Invoke-RestMethod` e validação prática dos endpoints na porta `8080`.
- **Visibilidade do repositório:** mantido privado durante parte do desenvolvimento e alterado para público antes da entrega do Pull Request.

## 6. Possíveis Melhorias Futuras
- Testes automatizados (unitários e de integração).
- Containerização (`Dockerfile` e `docker-compose.yml`) e CI/CD (GitHub Actions).
- Documentação Swagger/OpenAPI, exportação CSV/PDF e interface gráfica.

## 7. Registro de Uso de IA
- **Ferramenta:** Assistente Gemini.
- **Finalidade:** esclarecer requisitos do edital, revisar configuração do Spring Initializr, orientar organização de Git/branch, auxiliar na interpretação e correção de erros de compilação e alinhamento entre camadas, ajustar comandos de teste no PowerShell (`Invoke-RestMethod`) e apoiar na revisão redacional deste relatório.

## 8. Conclusão
- Com o desenvolvimento da API do FinCore, foi possível entregar o núcleo de um sistema financeiro organizado em camadas, capaz de registrar transações, evitar duplicidades na liquidação e nas recorrências e gerar o fluxo de caixa com clareza entre datas de vencimento e liquidação. Mesmo com pouca familiaridade inicial com Java e Spring Boot, o processo trouxe aprendizados práticos importantes — desde a configuração do ambiente local e correção de erros até o versionamento profissional com Git/GitHub e testes de rotas. O resultado é uma base funcional, documentada e pronta para receber melhorias futuras.
