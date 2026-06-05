# wasac-reg-billing

WASAC & REG Utility Billing Management System — Spring Boot REST API for water and electricity billing in Rwanda.

## Stack

- Java 21 · Spring Boot 4 · Spring Data JPA · PostgreSQL · JWT · Flyway · Swagger UI

## Quick start

1. Create PostgreSQL database `wasac_reg_billing`
2. Copy `.env` from your local config (not committed — see `.env.example` pattern in docs)
3. Run: `.\gradlew.bat bootRun`
4. Swagger: http://localhost:8080/swagger-ui.html

## Documentation

- [PROJECT-DOCUMENTATION.md](PROJECT-DOCUMENTATION.md) — overview & assignment checklist
- [architecture-flow.md](architecture-flow.md) — system & user flow diagrams
- [db.digram.md](db.digram.md) — ERD
- [postman/](postman/) — API collection & test data

## Tests

```bash
.\gradlew.bat test
```
