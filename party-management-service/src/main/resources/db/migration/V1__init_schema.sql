CREATE TABLE customers (
    id             BIGSERIAL    PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    gender         VARCHAR(10)  NOT NULL,
    identification VARCHAR(20)  NOT NULL UNIQUE,
    address        VARCHAR(200),
    phone          VARCHAR(20),
    password       VARCHAR(255) NOT NULL,
    status         BOOLEAN      NOT NULL DEFAULT TRUE
);
