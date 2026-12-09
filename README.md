# AI Contract Analyzer

AI-powered contract management and analysis system built with Java 21, Spring Boot, SQL Server and Spring AI.

## Overview

AI Contract Analyzer is a backend application designed to manage corporate contracts and leverage Generative AI to automate contract analysis, identify potential risks and generate actionable insights.

The project demonstrates modern Java development practices, REST API design, relational database management, T-SQL programming and Artificial Intelligence integration.

## Project Objectives

- Develop robust and scalable REST APIs.
- Implement persistence using JPA and Hibernate.
- Explore SQL Server and advanced T-SQL features.
- Integrate Generative AI into enterprise applications.
- Apply software engineering principles and best practices.
- Provide automated contract analysis and risk classification.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring AI 2.1.0 | Artificial Intelligence integration |
| Maven | Dependency management |
| SQL Server 2022 | Relational database |
| T-SQL | Database programming |
| Spring Data JPA | Data persistence |
| Hibernate | Object-relational mapping |
| Docker Compose | Database infrastructure |
| Flyway | Database migrations |
| Ollama | Local Large Language Model |
| MapStruct | Object mapping |
| Lombok | Boilerplate reduction |
| Swagger / OpenAPI | API documentation |
| Bean Validation | Data validation |
| Spring Boot Actuator | Application monitoring |
| JUnit 5 | Unit testing |
| Mockito | Mocking framework |
| Testcontainers | Integration testing |

## Architecture

The application follows a layered architecture, ensuring separation of concerns, maintainability and extensibility.

- **Controller:** REST endpoints and HTTP request handling.
- **Service:** Business logic and application rules.
- **Repository:** Database access and persistence.
- **Entity:** Domain and database models.
- **DTO:** Data transfer between application layers.
- **Mapper:** Entity and DTO conversion.
- **Exception:** Centralized exception handling.
- **Configuration:** Application and infrastructure configuration.
- **AI:** Generative AI integration and contract analysis.

## Planned Features

### Contract Management

- Company registration and management.
- Contract creation and modification.
- Contract status management.
- Contract expiration monitoring.
- Pagination and filtering.
- Financial reports.

### Artificial Intelligence

- Automated contract summarization.
- Potential risk identification.
- Contract clause analysis.
- Risk classification: LOW, MEDIUM and HIGH.
- AI-generated recommendations.
- Structured AI responses.
- Contract analysis history.

AI-generated analyses are intended to support human review and do not replace professional legal advice.

### SQL Server and T-SQL

- Stored procedures.
- Database views.
- Common Table Expressions (CTEs).
- Window functions.
- Clustered and nonclustered indexes.
- Native SQL queries.
- Transaction management.
- Query execution plan analysis.
- Database performance optimization.

## Database Model

The initial database model consists of three main entities:

| Entity | Description |
|---|---|
| Companies | Corporate customer information |
| Contracts | Contract information and content |
| Contract Analyses | AI-generated analysis results |

## API Documentation and Observability

- Interactive API documentation with Swagger UI and OpenAPI.
- 36 documented REST endpoints.
- Spring Boot Actuator health, liveness and readiness probes.
- Application and JVM monitoring with Micrometer.
- Custom AI metrics for requests, successes, failures, processing duration and risk classification.
- Standardized UTC timestamps using Java Instant.
- Centralized exception handling with ProblemDetail.
- Standardized logging with sensitive data exposure reduction.

### Monitoring Endpoints

| Endpoint | Description |
|---|---|
| `/swagger-ui.html` | Interactive API documentation |
| `/v3/api-docs` | OpenAPI specification |
| `/actuator/health` | Application health |
| `/actuator/info` | Application information |
| `/actuator/metrics` | Application and AI metrics |

## Development Roadmap

- [x] Project initialization
- [ ] Docker and SQL Server infrastructure
- [ ] Database configuration and Flyway migrations
- [ ] Domain model and entities
- [ ] Repository and persistence layer
- [ ] Service layer and business rules
- [ ] REST API implementation
- [ ] Global exception handling
- [ ] Advanced SQL Server and T-SQL
- [ ] Generative AI integration
- [ ] API documentation and observability
- [ ] Automated testing
- [ ] Final documentation

## Project Status

**Under active development.**

The project is being developed incrementally, with each stage focusing on specific backend engineering concepts and enterprise application requirements.

## Author

**Eduardo César**

Senior Software Engineer | Java | Spring Boot | Angular | Generative AI

- GitHub: https://github.com/edufulldev
- LinkedIn: https://www.linkedin.com/in/eduardocesarfulldev/
