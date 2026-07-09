CREATE TABLE IF NOT EXISTS customers (
    id        BIGSERIAL     PRIMARY KEY,
    document  VARCHAR(20)   NOT NULL UNIQUE,
    full_name VARCHAR(100)  NOT NULL,
    email     VARCHAR(100)  NOT NULL,
    phone     VARCHAR(20)   NOT NULL
);

CREATE TABLE IF NOT EXISTS wallets (
    id          BIGSERIAL     PRIMARY KEY,
    customer_id BIGINT        NOT NULL REFERENCES customers(id),
    balance     DECIMAL(15,2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS pending_transactions (
    id          BIGSERIAL     PRIMARY KEY,
    session_id  VARCHAR(100)  NOT NULL UNIQUE,
    token       VARCHAR(6)    NOT NULL,
    amount      DECIMAL(15,2) NOT NULL,
    customer_id BIGINT        NOT NULL REFERENCES customers(id),
    expiration  TIMESTAMP     NOT NULL,
    status      VARCHAR(20)   NOT NULL
);
