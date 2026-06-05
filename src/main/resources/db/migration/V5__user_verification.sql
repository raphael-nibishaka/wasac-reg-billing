ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE password_reset_otps
    ADD COLUMN purpose VARCHAR(30) NOT NULL DEFAULT 'PASSWORD_RESET';

UPDATE users SET email_verified = TRUE WHERE email_verified = FALSE;

CREATE INDEX idx_password_reset_otps_purpose ON password_reset_otps(user_id, purpose);
