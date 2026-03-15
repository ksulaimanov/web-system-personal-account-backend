CREATE TABLE IF NOT EXISTS auth_users (
    user_id UUID PRIMARY KEY,
    phone VARCHAR(13) UNIQUE,
    email TEXT,
    password_hash TEXT,
    is_email_verified BOOLEAN NOT NULL,
    billing_account_id TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ
);