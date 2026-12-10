CREATE TABLE IF NOT EXISTS currencies
(
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    code      VARCHAR(3)  NOT NULL UNIQUE,
    full_name VARCHAR(50) NOT NULL,
    sign      VARCHAR(5)  NOT NULL
);

CREATE TABLE IF NOT EXISTS exchange_rates
(
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    base_currency_id   INTEGER NOT NULL,
    target_currency_id INTEGER NOT NULL,
    rate               TEXT    NOT NULL,
    FOREIGN KEY (base_currency_id) REFERENCES currencies (id),
    FOREIGN KEY (target_currency_id) REFERENCES currencies (id),
    UNIQUE (base_currency_id, target_currency_id)
);

INSERT OR IGNORE INTO currencies (code, full_name, sign)
VALUES ('USD', 'US Dollar', '$'),
       ('EUR', 'Euro', '€'),
       ('RUB', 'Russian Ruble', '₽');

INSERT OR IGNORE INTO exchange_rates (base_currency_id, target_currency_id, rate)
VALUES (1, 2, '0.92'),
       (1, 3, '95.50');