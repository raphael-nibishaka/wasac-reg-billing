-- WASAC & REG Utility Billing System - Schema

CREATE TABLE roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    phone_number  VARCHAR(20)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE customers (
    id           BIGSERIAL PRIMARY KEY,
    full_name    VARCHAR(200) NOT NULL,
    national_id  VARCHAR(50)  NOT NULL UNIQUE,
    email        VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(20)  NOT NULL UNIQUE,
    address      TEXT         NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    user_id      BIGINT UNIQUE REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE meters (
    id                BIGSERIAL PRIMARY KEY,
    meter_number      VARCHAR(50) NOT NULL UNIQUE,
    meter_type        VARCHAR(20) NOT NULL,
    installation_date DATE        NOT NULL,
    status            VARCHAR(20) NOT NULL,
    customer_id       BIGINT      NOT NULL REFERENCES customers(id) ON DELETE CASCADE,
    created_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE meter_readings (
    id                BIGSERIAL PRIMARY KEY,
    meter_id          BIGINT         NOT NULL REFERENCES meters(id) ON DELETE CASCADE,
    captured_by       BIGINT         NOT NULL REFERENCES users(id),
    previous_reading  NUMERIC(12, 2) NOT NULL,
    current_reading   NUMERIC(12, 2) NOT NULL,
    reading_date      DATE           NOT NULL,
    reading_month     INT            NOT NULL,
    reading_year      INT            NOT NULL,
    created_at        TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_meter_reading_period UNIQUE (meter_id, reading_month, reading_year)
);

CREATE TABLE tariffs (
    id                  BIGSERIAL PRIMARY KEY,
    tariff_name         VARCHAR(150)   NOT NULL,
    meter_type          VARCHAR(20)    NOT NULL,
    tariff_type         VARCHAR(20)    NOT NULL,
    fixed_charge        NUMERIC(12, 2) NOT NULL,
    vat_percentage      NUMERIC(5, 2)  NOT NULL,
    penalty_percentage  NUMERIC(5, 2)  NOT NULL,
    flat_rate_per_unit  NUMERIC(12, 2),
    version_no          INT            NOT NULL,
    effective_from      DATE           NOT NULL,
    effective_to        DATE,
    active              BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tariff_tiers (
    id            BIGSERIAL PRIMARY KEY,
    tariff_id     BIGINT         NOT NULL REFERENCES tariffs(id) ON DELETE CASCADE,
    min_unit      NUMERIC(12, 2) NOT NULL,
    max_unit      NUMERIC(12, 2),
    rate_per_unit NUMERIC(12, 2) NOT NULL
);

CREATE TABLE bills (
    id                  BIGSERIAL PRIMARY KEY,
    bill_reference      VARCHAR(50)    NOT NULL UNIQUE,
    customer_id         BIGINT         NOT NULL REFERENCES customers(id),
    meter_id            BIGINT         NOT NULL REFERENCES meters(id),
    reading_id          BIGINT         NOT NULL UNIQUE REFERENCES meter_readings(id),
    tariff_id           BIGINT         NOT NULL REFERENCES tariffs(id),
    billing_month       INT            NOT NULL,
    billing_year        INT            NOT NULL,
    units_consumed      NUMERIC(12, 2) NOT NULL,
    fixed_charge        NUMERIC(12, 2) NOT NULL,
    tax_amount          NUMERIC(12, 2) NOT NULL,
    penalty_amount      NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_amount        NUMERIC(12, 2) NOT NULL,
    outstanding_balance NUMERIC(12, 2) NOT NULL,
    status              VARCHAR(20)    NOT NULL,
    due_date            DATE           NOT NULL,
    generated_date      DATE           NOT NULL
);

CREATE TABLE payments (
    id                    BIGSERIAL PRIMARY KEY,
    bill_id               BIGINT         NOT NULL REFERENCES bills(id),
    amount_paid           NUMERIC(12, 2) NOT NULL,
    payment_method        VARCHAR(30)    NOT NULL,
    payment_date          DATE           NOT NULL,
    payment_status        VARCHAR(20)    NOT NULL,
    transaction_reference VARCHAR(100)
);

CREATE TABLE notifications (
    id                BIGSERIAL PRIMARY KEY,
    customer_id       BIGINT      NOT NULL REFERENCES customers(id),
    bill_id           BIGINT      REFERENCES bills(id),
    subject           VARCHAR(200) NOT NULL,
    message           TEXT         NOT NULL,
    notification_type VARCHAR(30)  NOT NULL,
    status            VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    sent_at           TIMESTAMP    DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bills_customer ON bills(customer_id);
CREATE INDEX idx_bills_status ON bills(status);
CREATE INDEX idx_payments_bill ON payments(bill_id);
CREATE INDEX idx_notifications_customer ON notifications(customer_id);
CREATE INDEX idx_meter_readings_meter ON meter_readings(meter_id);
CREATE INDEX idx_tariffs_meter_type ON tariffs(meter_type, active);
