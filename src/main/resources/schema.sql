CREATE TABLE IF NOT EXISTS customers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    document VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS wallets (
    id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    balance DECIMAL(15,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE IF NOT EXISTS pending_transactions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(100) NOT NULL UNIQUE,
    token VARCHAR(6) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    customer_id INT NOT NULL,
    expiration TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- test customer (change the email to your own to receive the token)
MERGE INTO customers (id,document,full_name,email,phone) VALUES (1,'123456789','John Doe','john@email.com','3001234567');
ALTER TABLE customers ALTER COLUMN id RESTART WITH 2;

MERGE INTO wallets (id,customer_id,balance) VALUES (1,1,50000.00);
ALTER TABLE wallets ALTER COLUMN id RESTART WITH 2;
