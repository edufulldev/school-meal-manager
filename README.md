# School Meal Manager

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-green)
![SQL Server](https://img.shields.io/badge/SQL%20Server-2022-red)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)
![CI](https://github.com/edufulldev/school-meal-manager/actions/workflows/ci.yml/badge.svg)

## Sobre o projeto

O School Meal Manager é uma aplicação backend desenvolvida para gerenciar a alimentação escolar, o controle de estoque de alimentos e o planejamento de refeições.

O projeto simula um ambiente corporativo de desenvolvimento de software, aplicando conceitos de programação orientada a objetos, arquitetura em camadas, APIs REST, consistência transacional, otimização de banco de dados e integração contínua.

## Tecnologias utilizadas

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA / Hibernate
- SQL Server 2022
- T-SQL
- Flyway
- MapStruct
- Lombok
- Maven
- Docker Compose
- Swagger / OpenAPI
- Spring Boot Actuator
- GitHub Actions
- Qodana

## Arquitetura

A aplicação utiliza uma arquitetura monolítica modular, com separação de responsabilidades em camadas e organização por domínio de negócio.

```text
schoolmealmanager/
├── school/
├── food/
├── stock/
├── mealplan/
├── shared/
└── config/
```

Os módulos de negócio são organizados em:

- **Controller:** exposição dos endpoints REST.
- **Service:** regras de negócio e gerenciamento de transações.
- **Repository:** persistência e consultas ao banco de dados.
- **Domain:** entidades e regras de domínio.
- **DTO:** transferência e validação de dados.
- **Mapper:** conversão entre entidades e DTOs.
- **Exception:** tratamento de exceções.
- **Specification:** construção de consultas dinâmicas nos módulos de estoque e planejamento.

## Funcionalidades

### Gerenciamento de escolas

- Cadastro e atualização de escolas.
- Controle da quantidade de alunos.
- Ativação e desativação.
- Consultas, filtros e paginação.
- Estatísticas de escolas e alunos.

### Gerenciamento de alimentos

- Cadastro e atualização de alimentos.
- Classificação por categorias.
- Definição de unidades de medida.
- Ativação e desativação.
- Consultas e estatísticas.

### Gerenciamento de estoque

- Registro de entradas e saídas.
- Cálculo automático de saldo.
- Validação de estoque insuficiente.
- Controle de concorrência com bloqueio pessimista.
- Filtros dinâmicos utilizando JPA Specifications.
- Histórico de movimentações.
- Consultas agregadas utilizando T-SQL.

### Planejamento de refeições

- Planejamento de refeições por escola e data.
- Cálculo automático da quantidade de alimentos por aluno.
- Validação da disponibilidade de estoque.
- Aprovação, execução e cancelamento de refeições.
- Baixa transacional de estoque.
- Prevenção de execução duplicada.
- Estatísticas de refeições e atendimentos.

### Ciclo de vida do planejamento

```text
DRAFT ──────► APPROVED ──────► EXECUTED
  │               │
  └───────────────┴─────────► CANCELLED
```

## Práticas de engenharia de software

- Programação orientada a objetos.
- Encapsulamento de regras de negócio.
- Clean Code.
- Identificação e correção de Code Smells.
- Refatoração de código.
- Tratamento centralizado de exceções.
- Bean Validation.
- Gerenciamento de transações.
- Controle de concorrência.
- Consultas JPQL e SQL nativas.
- Otimização de consultas e resolução do problema N+1.
- Projeções com Spring Data JPA.
- Debugging e análise de logs.
- Identificação de causa raiz (Root Cause Analysis).
- Versionamento com Git e Feature Branches.
- Integração contínua com GitHub Actions.
- Análise estática de código com Qodana.

## API REST

| Módulo | Endpoint base |
|---|---|
| Escolas | `/api/schools` |
| Alimentos | `/api/foods` |
| Estoque | `/api/stock` |
| Planejamento de refeições | `/api/meal-plans` |

A API utiliza códigos HTTP padronizados, validação de requisições, paginação e tratamento centralizado de erros.

## Banco de dados

O projeto utiliza SQL Server 2022 executado em um container Docker.

- **Banco:** `school_meal_db`
- **Schema:** `school_meal`
- **Porta:** `1434`

### Tabelas

| Tabela | Responsabilidade |
|---|---|
| schools | Cadastro de escolas |
| foods | Cadastro de alimentos |
| stock_movements | Movimentações de estoque |
| meal_plans | Planejamento de refeições |
| meal_plan_items | Alimentos vinculados ao planejamento |

O versionamento da estrutura do banco de dados é realizado com Flyway.

## Executando o projeto

### Pré-requisitos

- Java 21
- Docker
- Docker Compose
- Git

### Clonar o repositório

```bash
git clone https://github.com/edufulldev/school-meal-manager.git
cd school-meal-manager
```

### Configurar as variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto:

```properties
MSSQL_SA_PASSWORD=YourStrongPassword123!
MSSQL_PORT=1434
```

Utilize uma senha forte e não versione o arquivo `.env`.

### Iniciar o SQL Server

```bash
docker compose up -d
```

Crie o banco de dados `school_meal_db` e o schema `school_meal` antes de iniciar a aplicação.

### Executar a aplicação

```bash
./mvnw spring-boot:run
```

### Gerar o artefato JAR

```bash
./mvnw clean package -DskipTests
```

## Documentação e monitoramento

| Recurso | Endereço |
|---|---|
| Swagger UI | http://localhost:8096/swagger-ui.html |
| OpenAPI | http://localhost:8096/v3/api-docs |
| Health Check | http://localhost:8096/actuator/health |
| Métricas | http://localhost:8096/actuator/metrics |

## Integração contínua — GitHub Actions

O projeto possui um pipeline de integração contínua executado automaticamente a partir de pushes e pull requests nas branches configuradas.

O pipeline contempla:

- Configuração do ambiente Java 21.
- Cache de dependências Maven.
- Compilação automatizada.
- Empacotamento da aplicação.
- Geração e publicação do artefato JAR.
- Retenção do artefato por sete dias.

O Qodana complementa o processo de qualidade por meio de um workflow separado de análise estática de código.

## Estratégia de versionamento

O desenvolvimento foi organizado utilizando branches:

- `main`: versão principal.
- `develop`: integração das funcionalidades.
- `feature/*`: desenvolvimento de funcionalidades específicas.

Os commits foram organizados por funcionalidades, refatorações, correções, infraestrutura e documentação.

## Status do projeto

Backend desenvolvido e validado por meio de testes funcionais manuais.

### Melhorias futuras

- Testes unitários com JUnit e Mockito.
- Testes de integração.
- Autenticação e autorização com Spring Security.
- Desenvolvimento da aplicação frontend.
- Deploy automatizado.

## Autor

**Eduardo César**

Engenheiro de Software Sênior | Java | Spring Boot | Angular

- [GitHub](https://github.com/edufulldev)
- [LinkedIn](https://www.linkedin.com/in/eduardocesarfulldev/)
