-- =============================================================================
-- BaseDatos.sql
-- =============================================================================

-- -----------------------------------------------------------------------------
-- DATABASE: party_management_db (party-management-service)
-- -----------------------------------------------------------------------------

\c party_management_db;

CREATE TABLE IF NOT EXISTS customers (
    id             BIGSERIAL    PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    gender         VARCHAR(10)  NOT NULL,
    identification VARCHAR(20)  NOT NULL UNIQUE,
    address        VARCHAR(200),
    phone          VARCHAR(20),
    password       VARCHAR(255) NOT NULL,
    status         BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Seed data (passwords are BCrypt-hashed — plain: "1234")
INSERT INTO customers (name, gender, identification, address, phone, password, status) VALUES
('Jose Lema',          'MALE',   '1234567890', 'Otavalo sn y principal', '098254785', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE),
('Marianela Montalvo', 'FEMALE', '0987654321', 'Amazonas y NNUU',        '097548965', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE),
('Juan Osorio',        'MALE',   '1122334455', '13 junio y Equinoccial', '098645852', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE);


-- -----------------------------------------------------------------------------
-- DATABASE: account_ledger_db (account-ledger-service)
-- -----------------------------------------------------------------------------

\c account_ledger_db;

CREATE TABLE IF NOT EXISTS customer_cache (
    id             BIGSERIAL    PRIMARY KEY,
    customer_id    BIGINT       NOT NULL UNIQUE,
    name           VARCHAR(100) NOT NULL,
    identification VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS accounts (
    id                BIGSERIAL      PRIMARY KEY,
    account_number    VARCHAR(20)    NOT NULL UNIQUE,
    account_type      VARCHAR(10)    NOT NULL,
    initial_balance   DECIMAL(15, 2) NOT NULL,
    available_balance DECIMAL(15, 2) NOT NULL,
    status            BOOLEAN        NOT NULL DEFAULT TRUE,
    customer_id       BIGINT         NOT NULL
);

CREATE TABLE IF NOT EXISTS movements (
    id            BIGSERIAL      PRIMARY KEY,
    date          TIMESTAMP      NOT NULL DEFAULT NOW(),
    movement_type VARCHAR(10)    NOT NULL,
    value         DECIMAL(15, 2) NOT NULL,
    balance       DECIMAL(15, 2) NOT NULL,
    account_id    BIGINT         NOT NULL REFERENCES accounts (id),
    active        BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS idempotency_keys (
    idempotency_key VARCHAR(36) PRIMARY KEY,
    response_body   TEXT        NOT NULL,
    created_at      TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- Seed: customer cache (mirrors party_management_db customers)
INSERT INTO customer_cache (customer_id, name, identification) VALUES
(1, 'Jose Lema',          '1234567890'),
(2, 'Marianela Montalvo', '0987654321'),
(3, 'Juan Osorio',        '1122334455');

-- Seed: accounts
INSERT INTO accounts (account_number, account_type, initial_balance, available_balance, status, customer_id) VALUES
('478758',  'SAVINGS',  2000.00, 1425.00, TRUE,  1),
('225487',  'CHECKING',  100.00,  700.00, TRUE,  2),
('495878',  'SAVINGS',    0.00,    0.00,  TRUE,  3),
('496825',  'SAVINGS',  540.00,  540.00, TRUE,  2),
('585545',  'CHECKING', 1000.00, 1000.00, TRUE,  1);

-- Seed: movements
INSERT INTO movements (date, movement_type, value, balance, account_id, active) VALUES
('2022-04-10 00:00:00', 'DEBIT',  575.00, 1425.00, 1, TRUE),
('2022-04-10 00:00:00', 'CREDIT', 600.00,  700.00, 2, TRUE),
('2022-04-10 00:00:00', 'CREDIT', 150.00,  150.00, 3, TRUE),
('2022-04-10 00:00:00', 'CREDIT', 540.00,  540.00, 4, TRUE),
('2022-04-10 00:00:00', 'DEBIT',  200.00,  800.00, 5, TRUE);
