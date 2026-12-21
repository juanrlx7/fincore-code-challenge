# Relatório Técnico — DEV1: Sistema de Gestão Financeira (FinCore)

- **Candidato:** Juan Carlos de Andrade Loures
- **Processo Seletivo:** CODE[] Jr. 2027.1 — Desafio DEV1
- **Repositório:** https://github.com/juanrlx7/fincore-code-challenge
- **Branch:** feature/code-challenge
- **Status do MVP:** Planejamento e documentação inicial (código pendente de ambiente local)

## 1. Contextualização do Problema
A FinCore (empresa fictícia em expansão) controla receitas, despesas e compromissos financeiros em planilhas dispersas, sem visão confiável de saldo disponível, contas vencidas e obrigações futuras. O objetivo é construir o núcleo de um sistema que centralize esses registros e preserve a integridade financeira.

## 2. Interpretação do Desafio
O MVP (~12h efetivas) prioriza quatro funcionalidades centrais:
1. **Cadastro de transações:** CRUD de receitas/despesas com ID, descrição, categoria, tipo, valor positivo, data de vencimento, status (`pendente`, `liquidado`, `cancelado`) e data de liquidação quando liquidado.
2. **Contas a pagar e a receber:** consulta de compromissos pendentes, liquidados e vencidos (vencimento anterior à data de referência), separando receitas e despesas, com liquidação idempotente (impedir liquidar duas vezes).
3. **Transações recorrentes:** geração mensal para um período informado sem duplicar lançamentos em reexecuções, com regra documentada para meses com menos dias.
4. **Fluxo de caixa e relatórios:** consultas por período e categoria com receitas/despesas liquidadas, saldo realizado, valores pendentes e projeção, diferenciando data de vencimento e liquidação.
      
## 3. Arquitetura e Abordagem Escolhida
Separação em camadas para isolar interface, regras de negócio e persistência:
- **Interface de acesso:** controllers/endpoints REST (ou entrada inicial simples).
- **Regras de negócio:** serviços responsáveis por validações, liquidação, recorrência e cálculos.
- **Persistência:** Spring Data JPA com SQLite (arquivo local, sem servidor externo).

## 4. Principais Decisões Técnicas e Trade-offs
- **Stack Java + Spring Boot:** escolha alinhada à base acadêmica (2 períodos), usando Maven e Spring Data JPA para reduzir SQL manual.
- **Representação monetária:** evitar float/double; usar precisão decimal (BigDecimal) ou centavos inteiros.
- **Regra de recorrência para meses curtos:** [ex.: fixar no último dia válido do mês, como 28/fev ou 30/abr, e registrar o trade-off].
- **Escopo (YAGNI):** priorizar núcleo e exceções claras antes de Docker, testes automatizados, Swagger ou interface gráfica. 

## 5. Dificuldades Encontradas
- **Ambiente corporativo sem JDK:** no computador do trabalho o comando java não está disponível; a compilação e execução do Spring Boot ficaram reservadas para o computador pessoal.
- **Pouca familiaridade com SQL:** mitigada com SQLite local e abstração via JPA, mantendo foco no entendimento das regras.
- **Visibilidade do repositório:** mantido privado durante o desenvolvimento e será alterado para público antes do envio do Pull Request e do link no grupo oficial.

## 6. Possíveis Melhorias Futuras
- Testes automatizados (unitários e de integração).
- Containerização (Dockerfile e docker-compose.yml) e CI/CD (GitHub Actions).
- Documentação Swagger/OpenAPI, exportação CSV/PDF e interface gráfica.

## 7. Registro de Uso de IA
- Ferramenta: Assistente Gemini.
- Finalidade: esclarecer requisitos do edital, revisar configuração do Spring Initializr, orientar organização de Git/branch e estruturar este rascunho.
- Decisões próprias: .

## 8. Conclusão
-
