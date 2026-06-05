-- Run against your local PostgreSQL instance (psql or pgAdmin)
-- Example: psql -U postgres -f scripts/create-local-database.sql

CREATE DATABASE wasac_reg_billing
    WITH OWNER = postgres
    ENCODING = 'UTF8';
