# AI Contract Analyzer

AI-powered contract management and risk analysis system built with Java 21, Spring Boot, SQL Server and Spring AI.

## Overview

AI Contract Analyzer is a backend application designed to manage corporate contracts and leverage Generative AI to automate contract analysis, identify potential risks and generate actionable recommendations.

The project demonstrates modern Java development, REST API design, advanced T-SQL, relational database management, observability and Artificial Intelligence integration.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring AI 2.1.0 | Generative AI integration |
| Maven | Dependency management |
| SQL Server 2022 | Relational database |
| T-SQL | Database programming |
| Spring Data JPA / Hibernate | Data persistence |
| Docker Compose | Database infrastructure |
| Flyway | Database migrations |
| Ollama / Qwen 2.5 3B | Local Large Language Model |
| MapStruct | Object mapping |
| Lombok | Boilerplate reduction |
| Swagger / OpenAPI | API documentation |
| Bean Validation | Data validation |
| Spring Boot Actuator | Application monitoring |
| Micrometer | Application metrics |

## Architecture

The application follows a layered architecture with separation of concerns and domain business rules.

```text
REST API / Swagger
        |
    Controller
        |
      Service -------- Spring AI / Ollama
        |
    Repository
        |
    SQL Server
```

- **Controller:** REST endpoints and HTTP request handling.
- **Service:** Business logic and application rules.
- **Repository:** Database access and persistence.
- **Domain:** Entities, relationships and business rules.
- **DTO:** Data transfer and validation.
- **Mapper:** Entity and DTO conversion.
- **Exception:** Centralized exception handling.
- **Configuration:** Application and infrastructure configuration.
- **Metrics:** Custom AI monitoring.

## Implemented Features

### Contract Management

- Company registration and management.
- Contract creation and modification.
- Contract lifecycle management: DRAFT, ACTIVE, EXPIRED and CANCELLED.
- Contract expiration monitoring.
- Pagination, filtering and search.
- Financial and statistical reports.

### Generative AI

- Local LLM integration using Spring AI and Ollama.
- Automated contract summarization.
- Potential risk identification.
- Risk classification: LOW, MEDIUM and HIGH.
- AI-generated recommendations.
- Prompt engineering and reusable prompt templates.
- Structured JSON responses and validation.
- Persistent contract analysis history.
- AI integration error handling.

AI-generated analyses may contain inaccuracies and require human review. They do not replace professional legal advice.

### Advanced SQL Server and T-SQL

- Stored procedures.
- Database views.
- Common Table Expressions (CTEs).
- Window functions.
- Financial aggregation and ranking.
- Clustered and nonclustered indexes.
- Native SQL queries.
- Interface-based projections.
- Transaction management.
- Database constraints.
- Versioned database migrations with Flyway.

## Database Model

| Entity | Description |
|---|---|
| Companies | Corporate customer information |
| Contracts | Contract information and content |
| Contract Analyses | AI-generated analysis results |

```text
Companies
    |
    | 1:N
    |
Contracts
    |
    | 1:N
    |
Contract Analyses
```

## Getting Started

### Prerequisites

- Java 21
- Git
- Docker and Docker Compose
- Ollama

### 1. Clone the repository

```bash
git clone https://github.com/edufulldev/ai-contract-analyzer.git
cd ai-contract-analyzer
```

### 2. Configure environment variables

```bash
cp .env.example .env
```

Configure the SQL Server password and environment variables in the `.env` file.

| Variable | Description |
|---|---|
| MSSQL_SA_PASSWORD | SQL Server administrator password |
| MSSQL_PORT | SQL Server port |
| MSSQL_DATABASE | Database name |
| OLLAMA_BASE_URL | Ollama server URL |
| OLLAMA_MODEL | AI model name |

### 3. Start SQL Server

```bash
docker compose up -d
docker compose ps
```

Create the `contract_db` database if it does not already exist.

Flyway automatically creates the application schema and executes database migrations when the application starts.

### 4. Configure Ollama

```bash
ollama pull qwen2.5:3b
```

Ensure the Ollama server is running on port `11434`.

### 5. Start the application

```bash
./mvnw clean compile
./mvnw spring-boot:run
```

The application runs at:

http://localhost:8095

Swagger UI:

http://localhost:8095/swagger-ui.html

## Main REST Endpoints

The application provides 36 documented REST endpoints.

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/companies | Register a company |
| GET | /api/companies | List companies |
| POST | /api/contracts | Create a contract |
| GET | /api/contracts | List contracts |
| PUT | /api/contracts/{id} | Update a contract |
| PATCH | /api/contracts/{id}/activate | Activate a contract |
| PATCH | /api/contracts/{id}/cancel | Cancel a contract |
| POST | /api/contracts/{id}/analyze | Analyze a contract using AI |
| GET | /api/analyses | List AI analyses |
| GET | /api/analyses/contract/{id}/latest | Retrieve the latest analysis |
| GET | /api/reports/contracts/details | Contract details |
| GET | /api/reports/contracts/risks | Contract risk report |
| GET | /api/reports/companies/financial | Financial report |
| GET | /api/reports/contracts/ranking | Contract ranking |
| POST | /api/reports/contracts/expire | Process expired contracts |

## AI Analysis Workflow

1. Retrieve contract information from SQL Server.
2. Validate contract content.
3. Build the analysis prompt.
4. Send the request to Ollama through Spring AI.
5. Convert the structured AI response into a Java object.
6. Validate the generated analysis.
7. Persist the analysis in SQL Server.
8. Return the analysis through the REST API.

## API Documentation and Observability

- Interactive Swagger UI and OpenAPI documentation.
- Application health, liveness and readiness probes.
- JVM, HTTP and database connection pool metrics.
- Custom AI metrics using Micrometer.
- Standardized UTC timestamps.
- Centralized exception handling with ProblemDetail.
- Standardized application logging.

### Monitoring Endpoints

| Endpoint | Description |
|---|---|
| /swagger-ui.html | Interactive API documentation |
| /v3/api-docs | OpenAPI specification |
| /actuator/health | Application health |
| /actuator/health/liveness | Liveness probe |
| /actuator/health/readiness | Readiness probe |
| /actuator/info | Application information |
| /actuator/metrics | Application metrics |

### Custom AI Metrics

- `ai.contract.analysis.requests`
- `ai.contract.analysis.success`
- `ai.contract.analysis.errors`
- `ai.contract.analysis.duration`
- `ai.contract.analysis.risk`

## Development Roadmap

- [x] Project initialization
- [x] Docker and SQL Server infrastructure
- [x] Database configuration and Flyway migrations
- [x] Domain model and entities
- [x] Repository and persistence layer
- [x] Service layer and business rules
- [x] REST API implementation
- [x] Global exception handling
- [x] Advanced SQL Server and T-SQL
- [x] Generative AI integration
- [x] API documentation and observability
- [ ] Automated testing — deferred
- [x] Final documentation

## Future Improvements

- Automated testing with JUnit, Mockito and Testcontainers.
- Authentication and authorization with Spring Security.
- Prometheus and Grafana integration.
- CI/CD automation.
- AI response accuracy improvements.
- Production security and deployment configuration.

## Project Status

**Core implementation completed.**

The application has been functionally validated through REST API requests, SQL Server queries, Swagger UI and Actuator endpoints.

This project was developed for educational and professional portfolio purposes, demonstrating enterprise backend engineering and Generative AI integration.

## Author

**Eduardo César**

Senior Software Engineer | Java | Spring Boot | Angular | Generative AI

- GitHub: https://github.com/edufulldev
- LinkedIn: https://www.linkedin.com/in/eduardocesarfulldev/
