CREATE TABLE IF NOT EXISTS support_tickets (
                                               ticket_id      UUID         PRIMARY KEY,
                                               user_id        UUID         NOT NULL REFERENCES auth_users(user_id),
    subject        VARCHAR(255) NOT NULL,
    description    TEXT         NOT NULL,
    category       VARCHAR(64)  NOT NULL,
    priority       VARCHAR(16),
    finance_subtype VARCHAR(32),
    status         VARCHAR(32)  NOT NULL,
    resolution     TEXT,
    rating          SMALLINT CHECK (rating BETWEEN 1 AND 5),
    jira_issue_key VARCHAR(64),
    created_at     TIMESTAMPTZ  NOT NULL,
    updated_at     TIMESTAMPTZ  NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_support_tickets_user_id ON support_tickets (user_id);