# System Architecture & Flow Diagrams

**Project:** WASAC & REG Utility Billing Management System  
**Stack:** Spring Boot 4.0.6 · Java 21 · Spring Data JPA · PostgreSQL · JWT · Swagger UI · Flyway

---

## 1. System Architecture (High Level)

```mermaid
flowchart TB
    subgraph Clients["Client Layer"]
        SW[Swagger UI<br/>/swagger-ui.html]
        PM[Postman]
        APP[Future Web/Mobile App]
    end

    subgraph SpringBoot["Spring Boot Application"]
        subgraph Presentation["Presentation Layer — REST Controllers"]
            AUTH[/api/auth]
            USR[/api/users]
            CUS[/api/customers]
            MTR[/api/meters]
            RDG[/api/meter-readings]
            TAR[/api/tariffs]
            BIL[/api/bills]
            PAY[/api/payments]
            NOT[/api/notifications]
            DSH[/api/dashboard]
        end

        subgraph Security["Security Layer"]
            JWT[JwtAuthenticationFilter]
            JWS[JwtService]
            RBAC["@PreAuthorize RBAC"]
            SEC[SecurityConfig]
        end

        subgraph Business["Service Layer"]
            SVC[Auth · User · Customer · Meter · Reading<br/>Tariff · Bill · Payment · Notification · Dashboard]
            CALC[BillingCalculator]
            OTP[OtpService]
            MAIL[EmailService]
        end

        subgraph Persistence["Data Access Layer"]
            REPO[Spring Data JPA Repositories]
            ENT[JPA Entities]
        end
    end

    subgraph External["External Services"]
        SMTP[Gmail SMTP]
    end

    subgraph Database["PostgreSQL"]
        TBL[(Tables V1–V6)]
        TRG[Triggers & Stored Procedures]
    end

    SW --> Presentation
    PM --> Presentation
    APP --> Presentation

    Presentation --> JWT
    JWT --> JWS
    SEC --> RBAC
    RBAC --> Presentation
    Presentation --> Business
    Business --> REPO
    REPO --> ENT
    ENT --> TBL
    TBL --> TRG
    OTP --> MAIL
    MAIL --> SMTP
```

---

## 2. Spring Boot Layered Flow

Request lifecycle from HTTP to database:

```mermaid
flowchart LR
    A[HTTP Request] --> B{Public route?}
    B -->|Yes| D[Controller]
    B -->|No| C[JwtAuthenticationFilter]
    C -->|Invalid JWT| E[401 Unauthorized]
    C -->|Valid JWT| F[SecurityContext + Roles]
    F --> G["@PreAuthorize check"]
    G -->|Denied| H[403 Forbidden]
    G -->|Allowed| D
    D --> I["@Valid DTO validation"]
    I -->|Fail| J[400 Bad Request]
    I -->|Pass| K[Service Layer]
    K --> L[Repository / JPA]
    L --> M[(PostgreSQL)]
    M --> N[DB Triggers optional]
    K --> O[Response DTO]
    O --> P[JSON HTTP Response]
```

| Layer | Package | Responsibility |
|-------|---------|----------------|
| **Controller** | `rapha.dev.java_app.controller` | REST endpoints, input validation, HTTP status codes |
| **Service** | `rapha.dev.java_app.service` | Business rules, transactions, orchestration |
| **Repository** | `rapha.dev.java_app.domain.repository` | Spring Data JPA queries |
| **Entity** | `rapha.dev.java_app.domain.entity` | ORM mapping to PostgreSQL tables |
| **DTO** | `rapha.dev.java_app.dto` | API request/response contracts |
| **Security** | `rapha.dev.java_app.security` | JWT filter, user details, access guards |
| **Config** | `rapha.dev.java_app.config` | Security, OpenAPI, mail, data seeding |

---

## 3. JWT Authentication & Authorization Flow

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant AC as AuthController
    participant AS as AuthService
    participant DB as PostgreSQL
    participant JWT as JwtService
    participant F as JwtAuthenticationFilter
    participant API as Protected Controller

    Note over C,API: Registration (customer)
    C->>AC: POST /api/auth/register
    AC->>AS: register()
    AS->>DB: Save User (ROLE_CUSTOMER, emailVerified=false)
    AS->>DB: Save OTP (EMAIL_VERIFICATION)
    AS-->>C: "Check email for OTP"

    C->>AC: POST /api/auth/verify-account
    AC->>AS: verifyAccount(email, password, otp)
    AS->>DB: Mark emailVerified=true
    AS->>JWT: generateAccessToken + generateRefreshToken
    AS->>DB: Save refresh_tokens
    AS-->>C: accessToken + refreshToken

    Note over C,API: Authenticated API call
    C->>F: GET /api/bills + Authorization Bearer
    F->>JWT: validateToken()
    JWT-->>F: username + roles
    F->>API: SecurityContext set
    API->>API: @PreAuthorize hasRole('FINANCE')
    API-->>C: 200 OK + data
```

### Token model

| Token | Lifetime | Storage | Use |
|-------|----------|---------|-----|
| **Access token** | Configurable (`JWT_EXPIRATION_MS`) | Client memory | `Authorization: Bearer {token}` on every API call |
| **Refresh token** | Configurable (`JWT_REFRESH_EXPIRATION_MS`) | Client + `refresh_tokens` table | `POST /api/auth/refresh` to rotate |

### Roles (RBAC)

| Role | Scope |
|------|-------|
| `ROLE_ADMIN` | Users, tariffs, meters, full system config |
| `ROLE_OPERATOR` | Capture meter readings, view customers/meters |
| `ROLE_FINANCE` | Generate/approve bills, record payments, dashboard |
| `ROLE_CUSTOMER` | Own profile, bills, payments, notifications |

---

## 4. User Flow Diagrams

### 4a. Customer self-registration (portal user)

```mermaid
flowchart TD
    A[POST /api/auth/register] --> B[OTP emailed]
    B --> C[POST /api/auth/verify-account]
    C --> D[JWT tokens issued]
    D --> E[POST /api/customers/onboard]
    E --> F[Customer profile linked to User]
    F --> G[GET /api/customers/me]
    F --> H[GET /api/bills/customer/id]
    F --> I[GET /api/notifications/customer/id]
```

### 4b. Admin — staff provisioning

```mermaid
flowchart TD
    A[Admin logs in] --> B[POST /api/users]
    B --> C[User created OPERATOR or FINANCE]
    C --> D[Credentials emailed]
    D --> E[POST /api/auth/complete-first-login]
    E --> F[New password set]
    F --> G[JWT tokens issued]
    G --> H[Staff performs role duties]
```

### 4c. Admin — walk-in customer (billing only, no portal)

```mermaid
flowchart TD
    A[Admin/Finance logs in] --> B[POST /api/customers]
    B --> C[Customer record created userId=null]
    C --> D[POST /api/meters]
    D --> E[Meter assigned to customer]
    E --> F[Operator captures reading]
    F --> G[Finance generates & approves bill]
    G --> H[Finance records payment]
```

### 4d. End-to-end billing workflow

```mermaid
sequenceDiagram
    participant AD as Admin
    participant OP as Operator
    participant FN as Finance
    participant API as Spring Boot API
    participant DB as PostgreSQL

    AD->>API: POST /api/tariffs
    API->>DB: Insert tariff + tiers

    AD->>API: POST /api/customers
    AD->>API: POST /api/meters

    OP->>API: POST /api/meter-readings
    API->>DB: Insert reading

    FN->>API: POST /api/bills/generate
    API->>DB: Insert bill (PENDING)
    DB->>DB: Trigger → BILL_GENERATED notification

    FN->>API: PUT /api/bills/id/approve
    API->>DB: status = APPROVED

    FN->>API: POST /api/bills/mark-overdue
    API->>DB: OVERDUE + penalty applied

    FN->>API: POST /api/payments
    API->>DB: Insert payment
    DB->>DB: Trigger → update balance, PAID, notification
```

---

## 5. Component Interaction Map

```mermaid
flowchart TB
    subgraph AuthDomain
        AuthController --> AuthService
        AuthService --> UserRepository
        AuthService --> OtpService
        AuthService --> JwtService
        AuthService --> EmailService
        OtpService --> UserOtpRepository
    end

    subgraph BillingDomain
        BillController --> BillService
        BillService --> BillingCalculator
        BillService --> BillRepository
        PaymentController --> PaymentService
        MeterReadingController --> MeterReadingService
        TariffController --> TariffService
    end

    subgraph Shared
        BillRepository --> PostgreSQL
        PaymentRepository --> PostgreSQL
        NotificationRepository --> PostgreSQL
    end
```

---

## 6. Role-Based Endpoint Access

| Endpoint group | ADMIN | OPERATOR | FINANCE | CUSTOMER |
|----------------|:-----:|:--------:|:-------:|:--------:|
| `/api/auth/*` (public routes) | ✓ | ✓ | ✓ | ✓ |
| `/api/auth/me`, `/change-password` | ✓ | ✓ | ✓ | ✓ |
| `/api/users/*` | ✓ | — | — | — |
| `/api/customers/*` | ✓ | Read | ✓ | Own |
| `/api/meters/*` | ✓ | Read | Read | Own |
| `/api/meter-readings/*` | Read | **Create** | Read | — |
| `/api/tariffs/*` | ✓ | — | — | — |
| `/api/bills/*` | ✓ | — | ✓ | Own |
| `/api/payments/*` | Read | — | **Create** | Own |
| `/api/notifications/*` | Read | — | Read | Own |
| `/api/dashboard/*` | ✓ | — | ✓ | — |

---

## 7. Configuration & Environment

```
.env (gitignored)
    ├── DB_URL, DB_USERNAME, DB_PASSWORD
    ├── JWT_SECRET, JWT_EXPIRATION_MS, JWT_REFRESH_EXPIRATION_MS
    ├── SMTP_HOST, SMTP_EMAIL, SMTP_PASSWORD
    └── ADMIN_EMAIL, ADMIN_PASSWORD

application.properties → ${ENV_VAR} placeholders only
Flyway → runs V1–V6 on startup
DataInitializer → seeds roles + default admin
```

---

## 8. API Documentation (Swagger UI)

| Item | Value |
|------|-------|
| **URL** | http://localhost:8080/swagger-ui.html |
| **OpenAPI JSON** | http://localhost:8080/api-docs |
| **Security scheme** | Bearer JWT (configured in `OpenApiConfig`) |
| **How to authorize** | Login via `/api/auth/login` or `/verify-account` → copy `accessToken` → Swagger **Authorize** button |

---

## 9. Manual Data Entry Methods

Records can be created through any of these (per assignment requirements):

| Method | When to use |
|--------|-------------|
| **Swagger UI** | Interactive testing with built-in auth |
| **Postman** | Collection: `postman/WASAC-REG-Billing.postman_collection.json` |
| **Test data JSON** | `postman/api-endpoints-test-data.json` — all 60 endpoints with sample bodies |
| **Application startup** | `DataInitializer` seeds roles + admin from `.env` |
| **PostgreSQL directly** | `psql` / pgAdmin for raw SQL (Flyway owns schema) |

### Recommended bootstrap sequence

1. Start app → Flyway migrates → admin seeded  
2. `POST /api/auth/login` (admin)  
3. `POST /api/users` (create operator + finance)  
4. `POST /api/tariffs`  
5. `POST /api/customers` + `POST /api/meters`  
6. Login as operator → `POST /api/meter-readings`  
7. Login as finance → `POST /api/bills/generate` → approve → pay  

---

## Related documentation

| File | Contents |
|------|----------|
| [db.digram.md](db.digram.md) | Full ERD with all tables and relationships |
| [PROJECT-DOCUMENTATION.md](PROJECT-DOCUMENTATION.md) | Assignment checklist & project overview |
| [postman/api-endpoints-test-data.json](postman/api-endpoints-test-data.json) | Sample JSON for every endpoint |
