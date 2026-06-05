# WASAC & REG Utility Billing — Project Documentation

Complete design and implementation documentation for the Spring Boot backend assignment.

---

## 1. Project Overview

The **WASAC & REG Utility Billing Management System** is a REST API backend for managing water and electricity utility billing in Rwanda. It supports customer self-registration, staff operations (meter readings, billing, payments), tariff configuration, and automated in-app notifications via PostgreSQL triggers.

| Item | Detail |
|------|--------|
| **Framework** | Spring Boot 4.0.6 |
| **Language** | Java 21 |
| **Build** | Gradle |
| **Database** | PostgreSQL (local) |
| **ORM** | Spring Data JPA + Hibernate |
| **Migrations** | Flyway (V1–V6) |
| **Auth** | JWT (access + refresh tokens) |
| **API docs** | Swagger UI (springdoc-openapi) |
| **Email** | Gmail SMTP (OTP + credentials) |

---

## 2. Assignment Requirements Checklist

| # | Requirement | Status | Evidence |
|---|-------------|--------|----------|
| 1 | Design ERD before coding (chosen DBMS) | ✅ Done | [db.digram.md](db.digram.md) — PostgreSQL, 14 tables |
| 2 | Backend using Spring Boot | ✅ Done | `JavaAppApplication.java`, `build.gradle` |
| 3 | Spring Data JPA for DB configuration | ✅ Done | `domain/repository/*`, `application.properties` datasource |
| 4 | Generate REST APIs for backend | ✅ Done | 10 controllers, 60 endpoints |
| 5 | Spring Boot flow / system diagram | ✅ Done | [architecture-flow.md](architecture-flow.md) |
| 6 | Manual record entry (Postman/Swagger/main/DBMS) | ✅ Done | See §7 below |
| 7 | Document APIs with Swagger UI | ✅ Done | http://localhost:8080/swagger-ui.html |
| 8 | JWT authentication & authorization | ✅ Done | `JwtService`, `SecurityConfig`, `@PreAuthorize` RBAC |

---

## 3. Documentation Index

| Document | Description |
|----------|-------------|
| **[db.digram.md](db.digram.md)** | Entity Relationship Diagram (ERD), table groups, triggers, enums |
| **[architecture-flow.md](architecture-flow.md)** | System architecture, Spring layers, JWT flow, user flows, RBAC matrix |
| **[postman/api-endpoints-test-data.json](postman/api-endpoints-test-data.json)** | Sample JSON body for every API endpoint |
| **[postman/WASAC-REG-Billing.postman_collection.json](postman/WASAC-REG-Billing.postman_collection.json)** | Importable Postman collection |
| **This file** | Project overview and quick-start guide |

---

## 4. Database Design Summary

**DBMS choice: PostgreSQL** — ACID compliance, triggers/procedures for billing automation, strong constraint support.

### Core entities

```
roles ←→ users ←→ customers → meters → meter_readings → bills → payments
                              ↘ notifications
tariffs → tariff_tiers
users → refresh_tokens, password_reset_otps (OTPs)
```

### Design decisions

- **Users vs Customers separated** — login identity (`users`) vs billing profile (`customers`); optional `user_id` link.
- **One reading → one bill** — `bills.reading_id` is UNIQUE.
- **Tariff versioning** — `version_no`, `effective_from`/`effective_to`, `active` flag.
- **DB triggers** — notifications and payment balance updates at database level (V2, V6 migrations).

Full diagram: **[db.digram.md](db.digram.md)**

---

## 5. System Architecture Summary

```
Client (Swagger / Postman)
        ↓ HTTP + JWT
Controller Layer (REST)
        ↓
Security Layer (JwtAuthenticationFilter, @PreAuthorize)
        ↓
Service Layer (business logic, BillingCalculator, OtpService)
        ↓
Repository Layer (Spring Data JPA)
        ↓
PostgreSQL (+ Flyway schema, triggers)
```

Full diagrams: **[architecture-flow.md](architecture-flow.md)**

---

## 6. User Flows

### Customer (self-service)

1. Register → email OTP → verify account → receive JWT  
2. Onboard (national ID + address) → customer profile created  
3. View own bills, payments, notifications  

### Admin

1. Login with seeded admin (`.env`)  
2. Create staff (operator, finance) via `/api/users`  
3. Configure tariffs, customers, meters  

### Operator

1. Complete first login (temp password from email)  
2. Capture meter readings  

### Finance

1. Generate bill from unbilled reading  
2. Approve bill → record payment  
3. Mark overdue bills (penalties)  
4. View dashboard stats  

Flow diagrams: **[architecture-flow.md §4](architecture-flow.md)**

---

## 7. Manual Record Entry

### Option A — Swagger UI (recommended)

```
1. .\gradlew.bat bootRun
2. Open http://localhost:8080/swagger-ui.html
3. POST /api/auth/login → copy accessToken
4. Click Authorize → Bearer {token}
5. Execute endpoints in order (see recommendedTestFlow in api-endpoints-test-data.json)
```

### Option B — Postman

Import `postman/WASAC-REG-Billing.postman_collection.json`.  
Use `postman/api-endpoints-test-data.json` for full request bodies.

### Option C — Application main class (DataInitializer)

On first startup, `DataInitializer` automatically:

- Seeds all roles (`ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE`, `ROLE_CUSTOMER`)
- Creates default admin user from `ADMIN_EMAIL` / `ADMIN_PASSWORD` in `.env`

### Option D — DBMS level (PostgreSQL)

```bash
psql -U postgres -h localhost -d wasac_reg_billing
```

Schema is owned by Flyway — prefer API for data; use SQL for inspection:

```sql
SELECT * FROM customers;
SELECT * FROM bills ORDER BY id DESC;
```

---

## 8. JWT Authentication & Authorization

### Public endpoints (no JWT)

```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/verify-account
POST /api/auth/resend-verification-otp
POST /api/auth/complete-first-login
POST /api/auth/refresh
POST /api/auth/logout
POST /api/auth/forgot-password
POST /api/auth/resend-otp
POST /api/auth/reset-password
```

### Protected endpoints

All other `/api/**` routes require:

```
Authorization: Bearer <accessToken>
```

### Authorization

Method-level `@PreAuthorize` enforces role checks, e.g.:

- `@PreAuthorize("hasRole('ADMIN')")` — tariffs, meters
- `@PreAuthorize("hasRole('OPERATOR')")` — capture readings
- `@PreAuthorize("hasRole('FINANCE')")` — bills, payments
- `@PreAuthorize("hasRole('CUSTOMER')")` — own profile

Implementation: `SecurityConfig.java`, `JwtAuthenticationFilter.java`, `JwtService.java`

---

## 9. API Surface (60 endpoints)

| Controller | Base path | Count |
|------------|-----------|------:|
| AuthController | `/api/auth` | 12 |
| UserController | `/api/users` | 4 |
| CustomerController | `/api/customers` | 9 |
| MeterController | `/api/meters` | 7 |
| MeterReadingController | `/api/meter-readings` | 5 |
| TariffController | `/api/tariffs` | 6 |
| BillController | `/api/bills` | 10 |
| PaymentController | `/api/payments` | 5 |
| NotificationController | `/api/notifications` | 2 |
| DashboardController | `/api/dashboard` | 1 |

Sample payloads: **postman/api-endpoints-test-data.json**

---

## 10. Project Structure

```
java_app/
├── src/main/java/rapha/dev/java_app/
│   ├── config/          Security, OpenAPI, mail, data seeding
│   ├── controller/      REST API (10 controllers)
│   ├── service/         Business logic
│   ├── domain/
│   │   ├── entity/      JPA entities
│   │   ├── repository/  Spring Data JPA
│   │   └── enums/       Status, roles, types
│   ├── dto/             Request & response records
│   ├── security/        JWT filter, guards
│   ├── exception/       Global error handling
│   └── validation/      Shared regex patterns
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/    V1–V6 Flyway SQL
├── src/test/java/       Unit tests (114 tests)
├── postman/             Collections + test data JSON
├── db.digram.md         ERD
├── architecture-flow.md System & user flow diagrams
└── PROJECT-DOCUMENTATION.md  (this file)
```

---

## 11. Environment Setup

### Prerequisites

- Java 21
- PostgreSQL running locally
- `.env` file in project root (see `.env.example` pattern)

### Run

```powershell
.\gradlew.bat bootRun
```

### Verify

| Check | URL / command |
|-------|---------------|
| App running | http://localhost:8080/actuator/health |
| Swagger | http://localhost:8080/swagger-ui.html |
| Tests | `.\gradlew.bat test` |

---

## 12. Technology Mapping to Assignment

| Assignment term | Implementation |
|-----------------|----------------|
| ERD | `db.digram.md` + `V1__schema.sql` |
| Spring Boot | `JavaAppApplication`, auto-configuration |
| Spring Data JPA | `JpaRepository` interfaces, `@Entity` classes |
| REST APIs | `@RestController` + `@RequestMapping` |
| Flow diagram | `architecture-flow.md` mermaid diagrams |
| Swagger | `OpenApiConfig` + springdoc → `/swagger-ui.html` |
| JWT auth | `jjwt` library, `JwtService`, Bearer filter |
| Authorization | Spring Security `@PreAuthorize` + roles |

---

*WASAC & REG Utility Billing — Backend Documentation v1.0*
