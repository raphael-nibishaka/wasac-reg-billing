# Entity Relationship Diagram (ERD)

**DBMS:** PostgreSQL 18  
**Schema management:** Flyway migrations (`src/main/resources/db/migration/V1`–`V6`)  
**ORM:** Spring Data JPA (entities map 1:1 to these tables)

---

## Full ERD

```mermaid
erDiagram
    ROLES {
        bigint id PK
        varchar name UK "ROLE_ADMIN | ROLE_OPERATOR | ROLE_FINANCE | ROLE_CUSTOMER"
        varchar description
    }

    USERS {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar phone_number UK
        varchar password_hash
        varchar status "ACTIVE | INACTIVE"
        boolean email_verified
        boolean must_change_password
        timestamp created_at
        timestamp updated_at
    }

    USER_ROLES {
        bigint user_id PK,FK
        bigint role_id PK,FK
    }

    REFRESH_TOKENS {
        bigint id PK
        varchar token UK
        bigint user_id FK
        timestamp expires_at
        boolean revoked
        timestamp created_at
    }

    PASSWORD_RESET_OTPS {
        bigint id PK
        bigint user_id FK
        varchar otp_hash
        timestamp expires_at
        boolean used
        varchar purpose "EMAIL_VERIFICATION | PASSWORD_RESET"
        timestamp created_at
    }

    CUSTOMERS {
        bigint id PK
        varchar full_name
        varchar national_id UK "16 digits"
        varchar email UK
        varchar phone_number UK
        text address
        varchar status "ACTIVE | INACTIVE"
        bigint user_id FK,UK "nullable — portal link"
    }

    METERS {
        bigint id PK
        varchar meter_number UK
        varchar meter_type "WATER | ELECTRICITY"
        date installation_date
        varchar status "ACTIVE | INACTIVE"
        bigint customer_id FK
        timestamp created_at
    }

    METER_READINGS {
        bigint id PK
        bigint meter_id FK
        bigint captured_by FK
        numeric previous_reading
        numeric current_reading
        date reading_date
        int reading_month
        int reading_year
        timestamp created_at
    }

    TARIFFS {
        bigint id PK
        varchar tariff_name
        varchar meter_type
        varchar tariff_type "FLAT_RATE | TIER_BASED"
        numeric fixed_charge
        numeric vat_percentage
        numeric penalty_percentage
        numeric flat_rate_per_unit
        int version_no
        date effective_from
        date effective_to
        boolean active
        timestamp created_at
    }

    TARIFF_TIERS {
        bigint id PK
        bigint tariff_id FK
        numeric min_unit
        numeric max_unit
        numeric rate_per_unit
    }

    BILLS {
        bigint id PK
        varchar bill_reference UK
        bigint customer_id FK
        bigint meter_id FK
        bigint reading_id FK,UK
        bigint tariff_id FK
        int billing_month
        int billing_year
        numeric units_consumed
        numeric fixed_charge
        numeric tax_amount
        numeric penalty_amount
        numeric total_amount
        numeric outstanding_balance
        varchar status "PENDING | APPROVED | PAID | OVERDUE"
        date due_date
        date generated_date
    }

    PAYMENTS {
        bigint id PK
        bigint bill_id FK
        numeric amount_paid
        varchar payment_method "CASH | MOBILE_MONEY | BANK_TRANSFER | CARD"
        date payment_date
        varchar payment_status
        varchar transaction_reference
    }

    NOTIFICATIONS {
        bigint id PK
        bigint customer_id FK
        bigint bill_id FK
        varchar subject
        text message
        varchar notification_type "BILL_GENERATED | PAYMENT_RECEIVED | PAYMENT_COMPLETE"
        varchar status
        timestamp sent_at
    }

    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : assigned_to
    USERS ||--o{ REFRESH_TOKENS : owns
    USERS ||--o{ PASSWORD_RESET_OTPS : receives
    USERS ||--o| CUSTOMERS : "optional portal link"
    USERS ||--o{ METER_READINGS : captures

    CUSTOMERS ||--o{ METERS : owns
    METERS ||--o{ METER_READINGS : has
    METER_READINGS ||--o| BILLS : generates

    TARIFFS ||--o{ TARIFF_TIERS : contains
    TARIFFS ||--o{ BILLS : applied_on

    CUSTOMERS ||--o{ BILLS : billed_to
    METERS ||--o{ BILLS : billed_for
    BILLS ||--o{ PAYMENTS : paid_by
    CUSTOMERS ||--o{ NOTIFICATIONS : receives
    BILLS ||--o{ NOTIFICATIONS : triggers
```

---

## Table Groups

| Group | Tables | Purpose |
|-------|--------|---------|
| **Identity & access** | `roles`, `users`, `user_roles`, `refresh_tokens`, `password_reset_otps` | JWT auth, RBAC, OTP verification, session refresh |
| **Customer domain** | `customers`, `meters`, `meter_readings` | Utility subscribers, devices, consumption data |
| **Billing config** | `tariffs`, `tariff_tiers` | Pricing rules (flat or tiered) per meter type |
| **Billing transactions** | `bills`, `payments` | Invoicing and settlement |
| **Messaging** | `notifications` | In-app alerts (also driven by DB triggers) |

---

## Key Relationships

1. **User ↔ Customer (0..1)** — A customer billing record may exist without a login (`user_id` null). Self-registered customers link after onboarding.
2. **Meter Reading → Bill (1:1)** — Each reading produces at most one bill (`reading_id` unique on `bills`).
3. **Bill → Payments (1:N)** — Partial payments allowed; `outstanding_balance` updated by trigger.
4. **Tariff → Tiers (1:N)** — Required for `TIER_BASED`; omitted for `FLAT_RATE`.

---

## Database Automation (PostgreSQL)

| Object | Event | Effect |
|--------|-------|--------|
| `after_bill_insert` | INSERT on `bills` | Creates `BILL_GENERATED` notification |
| `after_payment_insert` | INSERT on `payments` | Updates `outstanding_balance`, sets `PAID` when zero, creates payment notification |
| `sp_generate_billing_summary` | Procedure | Cursor over readings for a billing period (audit/reporting) |
| `build_payment_complete_message` | Function (V6) | Dedicated message when bill fully paid |

---

## Indexes (performance)

- `idx_bills_customer`, `idx_bills_status`
- `idx_payments_bill`
- `idx_notifications_customer`
- `idx_meter_readings_meter`
- `idx_tariffs_meter_type`
- `idx_refresh_tokens_user`, `idx_refresh_tokens_token`
- `idx_password_reset_otps_user`, `idx_password_reset_otps_purpose`

---

## Enum Reference (application layer)

| Column | Values |
|--------|--------|
| `users.status` | `ACTIVE`, `INACTIVE` |
| `customers.status` | `ACTIVE`, `INACTIVE` |
| `meters.meter_type` | `WATER`, `ELECTRICITY` |
| `meters.status` | `ACTIVE`, `INACTIVE` |
| `tariffs.tariff_type` | `FLAT_RATE`, `TIER_BASED` |
| `bills.status` | `PENDING`, `APPROVED`, `PAID`, `OVERDUE` |
| `payments.payment_method` | `CASH`, `MOBILE_MONEY`, `BANK_TRANSFER`, `CARD` |
| `password_reset_otps.purpose` | `EMAIL_VERIFICATION`, `PASSWORD_RESET` |
