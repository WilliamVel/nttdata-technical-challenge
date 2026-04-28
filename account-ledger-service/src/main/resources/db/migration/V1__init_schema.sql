CREATE TABLE customer_cache (
    id             BIGSERIAL    PRIMARY KEY,
    customer_id    BIGINT       NOT NULL UNIQUE,
    name           VARCHAR(100) NOT NULL,
    identification VARCHAR(20)
);

CREATE TABLE accounts (
    id                BIGSERIAL      PRIMARY KEY,
    account_number    VARCHAR(20)    NOT NULL UNIQUE,
    account_type      VARCHAR(10)    NOT NULL,
    initial_balance   DECIMAL(15, 2) NOT NULL,
    available_balance DECIMAL(15, 2) NOT NULL,
    status            BOOLEAN        NOT NULL DEFAULT TRUE,
    customer_id       BIGINT         NOT NULL
);

CREATE TABLE movements (
    id            BIGSERIAL      PRIMARY KEY,
    date          TIMESTAMP      NOT NULL DEFAULT NOW(),
    movement_type VARCHAR(10)    NOT NULL,
    value         DECIMAL(15, 2) NOT NULL,
    balance       DECIMAL(15, 2) NOT NULL,
    account_id    BIGINT         NOT NULL REFERENCES accounts (id)
);
