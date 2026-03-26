CREATE TABLE IF NOT EXISTS auth_security_events (
    event_id UUID PRIMARY KEY,
    event_type VARCHAR(64) NOT NULL,
    user_id UUID REFERENCES auth_users(user_id),
    auth_method VARCHAR(32) NOT NULL,
    is_success  BOOLEAN,
    fail_reason VARCHAR(64),
    meta JSONB,
    ip_address  TEXT,
    user_agent  TEXT,
    created_at  TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_auth_event_type CHECK (
        event_type IN (
                       'PHONE_ENTERED',
                       'OTP_SENT', 'OTP_VERIFIED', 'OTP_FAILED', 'OTP_EXPIRED',
                       'LOGIN_SUCCESS', 'LOGIN_FAILED', 'LOGOUT',
                       'PASSWORD_LOGIN_ATTEMPT', 'PASSWORD_INVALID', 'PASSWORD_CHANGED',
                       'USER_CREATED', 'EMAIL_ADDED', 'EMAIL_CHANGED'
            )
        ),
    CONSTRAINT chk_auth_method CHECK (
        auth_method IN (
                        'EMAIL_OTP', 'TELEGRAM_OTP', 'PASSWORD')
        )
);

CREATE INDEX IF NOT EXISTS idx_auth_security_events_user_id ON auth_security_events (user_id);