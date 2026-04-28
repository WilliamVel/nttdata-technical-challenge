CREATE TABLE idempotency_keys (
    idempotency_key VARCHAR(36)     PRIMARY KEY,
    response_body   TEXT            NOT NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);
