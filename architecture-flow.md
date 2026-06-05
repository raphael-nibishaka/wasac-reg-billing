# System Architecture & Flow Diagrams

**Project:** WASAC & REG Utility Billing Management System  
**Technology:** Spring Boot · Java 21 · PostgreSQL · JWT Authentication · Swagger UI

---

## Table of Contents

1. [System Overview](#1-system-overview)
2. [Spring Boot System Flow](#2-spring-boot-system-flow)
3. [Spring Boot Request Flow](#3-spring-boot-request-flow)
4. [System Actors & Roles](#4-system-actors--roles)
5. [Customer User Flow](#5-customer-user-flow)
6. [Admin User Flow](#6-admin-user-flow)
7. [Operator User Flow](#7-operator-user-flow)
8. [Finance User Flow](#8-finance-user-flow)
9. [Walk-In Customer Flow](#9-walk-in-customer-flow-no-portal)
10. [Password Reset Flow](#10-password-reset-flow)
11. [End-to-End Billing Flow](#11-end-to-end-billing-flow)
12. [Bill Status Flow](#12-bill-status-flow)
13. [Notification Flow](#13-notification-flow)
14. [Role Access Summary](#14-role-access-summary)
15. [Application Startup Flow](#15-application-startup-flow)

---

## 1. System Overview

The WASAC & REG Utility Billing Management System is a REST API backend that manages water and electricity utility billing in Rwanda. Users interact through Swagger UI, Postman, or a future web/mobile application. The Spring Boot application handles authentication, business rules, and data storage in PostgreSQL.

```mermaid
flowchart TB
    subgraph Users["People Using the System"]
        CUST[Customer]
        ADMIN[Administrator]
        OPER[Operator]
        FIN[Finance Officer]
    end

    subgraph Interface["How Users Access the System"]
        SWAGGER[Swagger UI]
        POSTMAN[Postman]
        FUTURE[Future Web or Mobile App]
    end

    subgraph Application["Spring Boot Application"]
        API[REST API Layer]
        BUSINESS[Business Logic Layer]
        SECURITY[Security & Authentication]
        DATA[Data Access Layer]
    end

    subgraph External["External Services"]
        DB[(PostgreSQL Database)]
        EMAIL[Email Service]
    end

    CUST & ADMIN & OPER & FIN --> SWAGGER & POSTMAN & FUTURE
    SWAGGER & POSTMAN & FUTURE --> API
    API --> SECURITY
    SECURITY --> BUSINESS
    BUSINESS --> DATA
    DATA --> DB
    BUSINESS --> EMAIL
```

---

## 2. Spring Boot System Flow

This diagram shows how the Spring Boot application is organised internally and how data moves between layers.

```mermaid
flowchart TB
    subgraph Client["Client Layer"]
        USER[User / Tester]
        SW[Swagger UI or Postman]
    end

    subgraph SpringBoot["Spring Boot Application"]
        direction TB

        subgraph Presentation["Presentation Layer"]
            REST[REST Controllers<br/>Receive HTTP requests]
            VALID[Input Validation<br/>Check required fields and formats]
        end

        subgraph SecurityLayer["Security Layer"]
            JWT[JWT Token Verification]
            AUTH[Role-Based Access Control]
            GUARD[Customer Data Protection<br/>Users see only their own data]
        end

        subgraph ServiceLayer["Service Layer"]
            AUTH_SVC[Authentication Service]
            USER_SVC[User Management Service]
            CUST_SVC[Customer Service]
            METER_SVC[Meter Service]
            READ_SVC[Meter Reading Service]
            TARIFF_SVC[Tariff Service]
            BILL_SVC[Billing Service]
            PAY_SVC[Payment Service]
            NOTIF_SVC[Notification Service]
            DASH_SVC[Dashboard Service]
            CALC[Billing Calculator]
            OTP[OTP Service]
            MAIL[Email Service]
        end

        subgraph DataLayer["Data Access Layer"]
            REPO[Repositories<br/>Database queries]
            ENT[Entity Models<br/>Table mappings]
        end

        subgraph ErrorLayer["Error Handling"]
            ERR[Global Error Handler<br/>Safe messages to client]
        end
    end

    subgraph Storage["Storage & External"]
        PG[(PostgreSQL)]
        SMTP[Gmail SMTP]
    end

    USER --> SW
    SW --> REST
    REST --> JWT
    JWT --> AUTH
    AUTH --> GUARD
    GUARD --> VALID
    VALID --> AUTH_SVC & USER_SVC & CUST_SVC & METER_SVC & READ_SVC & TARIFF_SVC & BILL_SVC & PAY_SVC & NOTIF_SVC & DASH_SVC
    BILL_SVC --> CALC
    AUTH_SVC --> OTP
    OTP --> MAIL
    USER_SVC --> MAIL
    AUTH_SVC & USER_SVC & CUST_SVC & METER_SVC & READ_SVC & TARIFF_SVC & BILL_SVC & PAY_SVC & NOTIF_SVC & DASH_SVC --> REPO
    REPO --> ENT
    ENT --> PG
    MAIL --> SMTP
    REST & AUTH_SVC & USER_SVC & CUST_SVC & BILL_SVC -.-> ERR
```

### What each layer does

| Layer | Responsibility |
|-------|----------------|
| **Presentation** | Receives HTTP requests, validates input, returns JSON responses |
| **Security** | Verifies JWT tokens, checks user roles, protects customer data |
| **Service** | Applies business rules — billing calculations, approvals, OTP, emails |
| **Data Access** | Reads and writes records in PostgreSQL |
| **Error Handling** | Converts errors into safe, readable messages for the client |

---

## 3. Spring Boot Request Flow

Every request from a client passes through this pipeline before a response is returned.

```mermaid
flowchart TD
    START([User sends HTTP request]) --> A{Is this a public route?}

    A -->|Yes — login, register, forgot password| D[Go to Controller]
    A -->|No — protected route| B[Check JWT Bearer Token]

    B --> C{Token valid?}
    C -->|No or missing| E{Route needs login?}
    E -->|Yes| F[Return 401 Unauthorized]
    E -->|No| D

    C -->|Yes| G[Identify user and their role]
    G --> H{Does user role have permission?}
    H -->|No| I[Return 403 Forbidden]
    H -->|Yes| D

    D --> J{Is input data valid?}
    J -->|No| K[Return 400 Bad Request with field errors]
    J -->|Yes| L{Is this customer-specific data?}

    L -->|Yes| M{Does customer own this data?}
    M -->|No| I
    M -->|Yes| N[Execute business logic]
    L -->|No| N

    N --> O[Read or write to database]
    O --> P{Database trigger needed?}
    P -->|Yes| Q[Trigger runs automatically<br/>e.g. notification created]
    P -->|No| R[Build response]
    Q --> R
    R --> S([Return JSON response to user])

    N -.->|Error occurs| T[Error Handler]
    T --> U([Return safe error message])
```

---

## 4. System Actors & Roles

```mermaid
flowchart LR
    subgraph Roles["Four User Roles"]
        R1[Administrator]
        R2[Operator]
        R3[Finance Officer]
        R4[Customer]
    end

    R1 --> A1[Manage staff accounts]
    R1 --> A2[Configure tariffs]
    R1 --> A3[Manage meters]
    R1 --> A4[View all system data]

    R2 --> B1[Capture meter readings]
    R2 --> B2[View customers and meters]

    R3 --> C1[Generate and approve bills]
    R3 --> C2[Record payments]
    R3 --> C3[Mark overdue bills]
    R3 --> C4[View dashboard statistics]

    R4 --> D1[Register and manage own profile]
    R4 --> D2[View own bills and payments]
    R4 --> D3[View own notifications]
```

### Login account vs billing profile

The system separates two concepts:

| Concept | Purpose |
|---------|---------|
| **Login Account** | Email and password used to sign in. Holds the user's role. |
| **Billing Profile** | Customer record with national ID, address, meters, and bills. |

A person can have a billing profile **without** a login account (walk-in customers). Self-registered customers get both — they sign up, then complete onboarding to create their billing profile.

---

## 5. Customer User Flow

Detailed step-by-step journey for a customer using the self-service portal.

```mermaid
flowchart TD
    START([Customer wants to use the portal]) --> REG

    subgraph Phase1["Phase 1 — Account Creation"]
        REG[Fill registration form<br/>Name, email, phone, password]
        REG --> CHECK1{Email or phone already used?}
        CHECK1 -->|Yes| ERR1[Show error — already registered]
        CHECK1 -->|No| SAVE1[Account created with Customer role]
        SAVE1 --> OTP1[6-digit verification code sent to email]
        OTP1 --> VERIFY[Enter email, password, and OTP code]
        VERIFY --> CHECK2{OTP correct?}
        CHECK2 -->|No| ERR2[Show error — invalid or expired code]
        CHECK2 -->|Yes| ACTIVE[Email marked as verified]
        ACTIVE --> TOKENS[Access token and refresh token issued]
    end

    TOKENS --> ONBOARD

    subgraph Phase2["Phase 2 — Profile Onboarding"]
        ONBOARD[Complete billing profile<br/>Full name, national ID, address]
        ONBOARD --> CHECK3{National ID already registered?}
        CHECK3 -->|Yes| ERR3[Show error — duplicate national ID]
        CHECK3 -->|No| LINK[Billing profile linked to login account]
    end

    LINK --> PORTAL

    subgraph Phase3["Phase 3 — Using the Portal"]
        PORTAL[Customer is fully set up]
        PORTAL --> VIEW1[View my profile]
        PORTAL --> VIEW2[View my meters]
        PORTAL --> VIEW3[View my bills]
        PORTAL --> VIEW4[View my payment history]
        PORTAL --> VIEW5[View my notifications]
        PORTAL --> CHANGE[Change password]
        PORTAL --> LOGOUT[Log out]
    end

    LOGOUT --> END([Session ended])
```

### Customer login after registration

```mermaid
flowchart TD
    A([Customer returns to portal]) --> B[Enter email and password]
    B --> C{Email verified?}
    C -->|No| D[New verification code sent to email]
    D --> E[Must verify account first]
    C -->|Yes| F{Password change required?}
    F -->|Yes| G[Must complete first login password change]
    F -->|No| H[Access token issued]
    H --> I{Billing profile exists?}
    I -->|No| J[Redirect to onboarding]
    I -->|Yes| K[Full portal access]
```

### Customer forgot password

```mermaid
flowchart TD
    A([Customer forgot password]) --> B[Enter registered email]
    B --> C[Reset code sent to email if account exists]
    C --> D[Enter email, reset code, and new password]
    D --> E{Code valid?}
    E -->|No| F[Show error]
    E -->|Yes| G[Password updated]
    G --> H[All active sessions revoked]
    H --> I[Customer logs in with new password]
```

---

## 6. Admin User Flow

Detailed journey for the system administrator.

```mermaid
flowchart TD
    START([System starts for the first time]) --> SEED[Default admin account created automatically]
    SEED --> LOGIN[Admin logs in with credentials from environment config]

    LOGIN --> HUB{What does admin need to do?}

    HUB --> STAFF[Manage Staff]
    HUB --> TARIFF[Configure Tariffs]
    HUB --> CUSTOMER[Manage Customers]
    HUB --> METER[Manage Meters]
    HUB --> VIEW[View System Data]

    subgraph StaffFlow["Creating Staff Accounts"]
        STAFF --> CREATE[Create new user<br/>Name, email, phone, role]
        CREATE --> ROLE{Select role}
        ROLE -->|Operator| OP[Operator account created]
        ROLE -->|Finance| FN[Finance account created]
        ROLE -->|Customer| BLOCK[Not allowed — customers self-register]
        OP & FN --> TEMP[Temporary password generated]
        TEMP --> EMAIL[Credentials emailed to new staff member]
        EMAIL --> DONE1[Staff must change password on first login]
    end

    subgraph TariffFlow["Setting Up Tariffs"]
        TARIFF --> TCREATE[Create tariff<br/>Name, meter type, rate type]
        TCREATE --> TYPE{Rate type?}
        TYPE -->|Flat rate| FLAT[Set price per unit + fixed charge]
        TYPE -->|Tier based| TIER[Set multiple usage tiers with different rates]
        FLAT & TIER --> TVAT[Set VAT percentage and penalty percentage]
        TVAT --> TDATE[Set effective dates and version number]
        TDATE --> TACTIVE[Tariff activated]
    end

    subgraph CustomerFlow["Managing Customers"]
        CUSTOMER --> CCREATE[Create customer billing record<br/>Name, national ID, email, phone, address]
        CCREATE --> CLINK{Link to login account?}
        CLINK -->|No| WALKIN[Walk-in customer — billing only]
        CLINK -->|Yes| LINKED[Linked to existing user account]
        WALKIN & LINKED --> CACTIVE[Customer record active]
    end

    subgraph MeterFlow["Managing Meters"]
        METER --> MCREATE[Register meter<br/>Meter number, type, customer, install date]
        MCREATE --> MACTIVE[Meter assigned to customer]
        MACTIVE --> MSTATUS[Can activate or deactivate meter]
    end

    subgraph ViewFlow["Viewing Data"]
        VIEW --> V1[List all users]
        VIEW --> V2[List all customers]
        VIEW --> V3[List all meters and readings]
        VIEW --> V4[List all bills and payments]
        VIEW --> V5[View dashboard statistics]
    end
```

---

## 7. Operator User Flow

Detailed journey for the field operator who captures meter readings.

```mermaid
flowchart TD
    START([Operator starts work day]) --> LOGIN[Log in with email and password]

    LOGIN --> FIRST{First time login?}
    FIRST -->|Yes| CHANGE[Change temporary password]
    CHANGE --> READY
    FIRST -->|No| READY[Operator dashboard ready]

    READY --> TASK{Today's task}

    TASK --> FIND[Find customer or meter]
    FIND --> SEARCH1[Search by customer national ID]
    FIND --> SEARCH2[Browse customer list]
    FIND --> SEARCH3[Look up meter by meter number]

    SEARCH1 & SEARCH2 & SEARCH3 --> METER[Meter found and verified]

    METER --> CAPTURE[Capture meter reading]
    CAPTURE --> ENTER[Enter previous reading and current reading]
    ENTER --> DATE[Set reading date]
    DATE --> VALIDATE{Current reading greater than previous?}
    VALIDATE -->|No| ERROR[Show validation error]
    VALIDATE -->|Yes| SAVE[Reading saved to database]
    SAVE --> NEXT{More meters to read?}
    NEXT -->|Yes| TASK
    NEXT -->|No| DONE([All readings captured for the day])

    READY --> VIEW[View past readings]
    VIEW --> V1[List all readings]
    VIEW --> V2[View readings for a specific meter]
```

---

## 8. Finance User Flow

Detailed journey for the finance officer who manages billing and payments.

```mermaid
flowchart TD
    START([Finance officer starts work]) --> LOGIN[Log in]

    LOGIN --> FIRST{First time login?}
    FIRST -->|Yes| CHANGE[Change temporary password]
    CHANGE --> HUB
    FIRST -->|No| HUB{Finance task}

    HUB --> BILLING[Billing Operations]
    HUB --> PAYMENT[Payment Operations]
    HUB --> OVERDUE[Overdue Management]
    HUB --> DASH[Dashboard & Reports]

    subgraph BillingOps["Generating Bills"]
        BILLING --> UNBILLED[View list of unbilled meter readings]
        UNBILLED --> SELECT[Select a reading to bill]
        SELECT --> GENERATE[System calculates bill automatically]
        GENERATE --> CALC[Calculate units consumed]
        CALC --> RATE[Apply active tariff — flat or tier rate]
        RATE --> VAT[Add VAT and fixed charge]
        VAT --> PENDING[Bill created with Pending status]
        PENDING --> NOTIFY1[Customer receives bill generated notification]
        NOTIFY1 --> REVIEW[Finance reviews bill]
        REVIEW --> APPROVE{Approve bill?}
        APPROVE -->|Yes| APPROVED[Bill status changed to Approved]
        APPROVE -->|No| CANCEL[Cancel pending bill]
    end

    subgraph PaymentOps["Recording Payments"]
        PAYMENT --> FIND[Find customer bill]
        FIND --> RECORD[Record payment<br/>Amount, method, date, reference]
        RECORD --> PARTIAL{Full or partial payment?}
        PARTIAL -->|Partial| P1[Outstanding balance reduced]
        P1 --> NOTIFY2[Payment received notification sent]
        PARTIAL -->|Full| P2[Outstanding balance becomes zero]
        P2 --> PAID[Bill status changed to Paid]
        PAID --> NOTIFY3[Payment complete notification sent]
    end

    subgraph OverdueOps["Managing Overdue Bills"]
        OVERDUE --> RUN[System checks all approved bills past due date]
        RUN --> PENALTY[Penalty applied based on tariff penalty rate]
        PENALTY --> OSTATUS[Bill status changed to Overdue]
        OSTATUS --> COLLECT[Finance follows up for payment collection]
    end

    subgraph DashboardOps["Dashboard"]
        DASH --> D1[Total active customers]
        DASH --> D2[Total active meters]
        DASH --> D3[Pending and approved bills count]
        DASH --> D4[Overdue bills count]
        DASH --> D5[Total revenue collected]
        DASH --> D6[Total outstanding balance]
    end
```

---

## 9. Walk-In Customer Flow (No Portal)

For customers who visit the office and do not need online access.

```mermaid
flowchart TD
    START([Customer visits WASAC office in person]) --> ADMIN[Admin or Finance officer assists]

    ADMIN --> CREATE[Create customer billing record<br/>No login account needed]
    CREATE --> METER[Register water or electricity meter]
    METER --> ASSIGN[Meter assigned to customer]

    ASSIGN --> MONTHLY[Each billing period]

    subgraph MonthlyCycle["Monthly Billing Cycle"]
        MONTHLY --> READ[Operator visits premises and captures meter reading]
        READ --> GEN[Finance generates bill from reading]
        GEN --> APP[Finance approves bill]
        APP --> NOTIFY[In-app notification created for customer record]
        NOTIFY --> PAY[Customer pays at office or bank]
        PAY --> REC[Finance records payment in system]
        REC --> SETTLE{Fully paid?}
        SETTLE -->|Yes| DONE[Bill marked as Paid]
        SETTLE -->|Partial| PART[Outstanding balance updated]
        PART --> PAY
    end

    DONE --> MONTHLY
```

---

## 10. Password Reset Flow

Applies to all users — customers and staff.

```mermaid
flowchart TD
    A([User forgot password]) --> B[Enter registered email address]
    B --> C[System sends reset code to email<br/>Same message shown whether email exists or not]
    C --> D[User receives 6-digit code]
    D --> E[Enter email, code, and new password]
    E --> F{Code valid and not expired?}
    F -->|No| G[Show error — try again or request new code]
    G --> H[Request new code]
    H --> C
    F -->|Yes| I[Password updated in database]
    I --> J[All refresh tokens revoked for security]
    J --> K[User logs in with new password]
    K --> L([Access restored])
```

---

## 11. End-to-End Billing Flow

Complete billing cycle from system setup to payment, involving all roles.

```mermaid
flowchart TD
    subgraph Setup["System Setup — Administrator"]
        S1[Configure tariffs for water and electricity]
        S2[Create customer billing records]
        S3[Register and assign meters to customers]
        S1 --> S2 --> S3
    end

    S3 --> CYCLE

    subgraph Cycle["Monthly Billing Cycle"]
        direction TB
        C1[Operator captures meter reading at customer premises]
        C2[Finance views unbilled readings]
        C3[Finance generates bill — system calculates charges automatically]
        C4[Customer receives bill generated notification]
        C5[Finance reviews and approves bill]
        C6{Bill past due date?}
        C7[Finance runs overdue check — penalty applied if applicable]
        C8[Customer makes payment]
        C9[Finance records payment in system]
        C10{Fully paid?}
        C11[Bill marked as Paid — payment complete notification sent]
        C12[Outstanding balance updated — partial payment notification sent]

        C1 --> C2 --> C3 --> C4 --> C5 --> C6
        C6 -->|Yes| C7 --> C8
        C6 -->|No| C8
        C8 --> C9 --> C10
        C10 -->|Yes| C11
        C10 -->|No| C12 --> C8
    end

    C11 --> NEXT([Next billing period begins])
    NEXT --> C1
```

### How a bill amount is calculated

```mermaid
flowchart LR
    A[Meter Reading Captured] --> B[Units Consumed<br/>Current minus Previous reading]
    B --> C{Tariff Type?}
    C -->|Flat Rate| D[Units × Price per unit]
    C -->|Tier Based| E[Each tier priced separately<br/>and summed together]
    D --> F[Add Fixed Charge]
    E --> F
    F --> G[Add VAT percentage]
    G --> H[Total Bill Amount]
    H --> I[Bill saved as Pending]

    I --> J{Bill becomes overdue?}
    J -->|Yes| K[Penalty added to total<br/>based on tariff penalty rate]
    J -->|No| L[Awaiting payment]
    K --> L
```

---

## 12. Bill Status Flow

Every bill moves through these statuses during its lifecycle.

```mermaid
stateDiagram-v2
    [*] --> Pending : Finance generates bill from meter reading
    Pending --> Approved : Finance approves bill
    Pending --> Cancelled : Finance cancels incorrect bill
    Approved --> Overdue : Due date passed and overdue check runs
    Approved --> Paid : Full payment received
    Overdue --> Paid : Full payment received including penalty
    Cancelled --> [*]
    Paid --> [*]
```

| Status | Meaning | Who acts next |
|--------|---------|---------------|
| **Pending** | Bill generated, awaiting finance review | Finance approves or cancels |
| **Approved** | Bill confirmed, awaiting customer payment | Customer pays, finance records payment |
| **Overdue** | Payment deadline passed, penalty applied | Finance collects payment |
| **Paid** | Fully settled, no outstanding balance | Complete — next billing cycle |
| **Cancelled** | Bill removed before approval | Finance generates a new bill if needed |

---

## 13. Notification Flow

Customers receive in-app notifications automatically when key billing events occur.

```mermaid
flowchart TD
    subgraph Triggers["Events That Create Notifications"]
        E1[Bill is generated]
        E2[Payment is recorded]
        E3[Bill is fully paid]
    end

    E1 --> N1[BILL GENERATED notification<br/>Dear customer, your utility bill has been processed]
    E2 --> N2[PAYMENT RECEIVED notification<br/>A payment has been received for your bill]
    E3 --> N3[PAYMENT COMPLETE notification<br/>Your bill has been paid in full. Account settled]

    N1 & N2 & N3 --> STORE[Notification stored in database]
    STORE --> VIEW[Customer views notifications in portal]
    STORE --> STAFF[Admin and Finance can also view customer notifications]
```

---

## 14. Role Access Summary

What each role can and cannot do in the system.

| Action | Admin | Operator | Finance | Customer |
|--------|:-----:|:--------:|:-------:|:--------:|
| Register own account | — | — | — | ✓ |
| Log in / log out | ✓ | ✓ | ✓ | ✓ |
| Reset own password | ✓ | ✓ | ✓ | ✓ |
| Create staff accounts | ✓ | — | — | — |
| Create customer billing records | ✓ | — | ✓ | — |
| Complete own billing profile | — | — | — | ✓ |
| View all customers | ✓ | ✓ | ✓ | Own only |
| Configure tariffs | ✓ | — | — | — |
| Register and manage meters | ✓ | — | — | — |
| View meters | ✓ | ✓ | ✓ | Own only |
| Capture meter readings | — | ✓ | — | — |
| View meter readings | ✓ | ✓ | ✓ | — |
| Generate and approve bills | ✓ | — | ✓ | — |
| View bills | ✓ | — | ✓ | Own only |
| Mark bills overdue | ✓ | — | ✓ | — |
| Record payments | — | — | ✓ | — |
| View payments | ✓ | — | ✓ | Own only |
| View notifications | ✓ | — | ✓ | Own only |
| View dashboard statistics | ✓ | — | ✓ | — |

---

## 15. Application Startup Flow

What happens when the Spring Boot application is started.

```mermaid
flowchart TD
    A([Application started]) --> B[Load environment configuration]
    B --> C[Connect to PostgreSQL database]
    C --> D[Run database migrations<br/>Create and update tables, triggers, and procedures]
    D --> E[Seed default roles<br/>Admin, Operator, Finance, Customer]
    E --> F[Create default administrator account if not exists]
    F --> G[Start web server on configured port]
    G --> H([System ready<br/>Swagger UI available for testing])
```

---

## Related Documentation

| Document | Contents |
|----------|----------|
| [db.digram.md](db.digram.md) | Database entity relationship diagram |
| [PROJECT-DOCUMENTATION.md](PROJECT-DOCUMENTATION.md) | Project overview and setup guide |
| [postman/api-endpoints-test-data.json](postman/api-endpoints-test-data.json) | Sample test data for all API endpoints |
| [README.md](README.md) | How to run the application |
