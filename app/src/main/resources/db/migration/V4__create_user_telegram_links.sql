CREATE TABLE IF NOT EXISTS user_telegram_links (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES auth_users(user_id),
    chat_id BIGINT UNIQUE,
    is_active BOOLEAN NOT NULL ,
    linked_at TIMESTAMPTZ NOT NULL
);
