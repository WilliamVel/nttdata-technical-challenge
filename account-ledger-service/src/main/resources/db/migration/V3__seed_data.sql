INSERT INTO customer_cache (customer_id, name, identification) VALUES
(1, 'Jose Lema',          '1234567890'),
(2, 'Marianela Montalvo', '0987654321'),
(3, 'Juan Osorio',        '1122334455');

INSERT INTO accounts (account_number, account_type, initial_balance, available_balance, status, customer_id) VALUES
('478758', 'SAVINGS',   2000.00, 1425.00, TRUE, 1),
('225487', 'CHECKING',   100.00,  700.00, TRUE, 2),
('495878', 'SAVINGS',      0.00,    0.00, TRUE, 3),
('496825', 'SAVINGS',    540.00,  540.00, TRUE, 2),
('585545', 'CHECKING',  1000.00, 1000.00, TRUE, 1);

INSERT INTO movements (date, movement_type, value, balance, account_id) VALUES
('2022-04-10 00:00:00', 'DEBIT',  575.00, 1425.00, 1),
('2022-04-10 00:00:00', 'CREDIT', 600.00,  700.00, 2),
('2022-04-10 00:00:00', 'CREDIT', 150.00,  150.00, 3),
('2022-04-10 00:00:00', 'CREDIT', 540.00,  540.00, 4),
('2022-04-10 00:00:00', 'DEBIT',  200.00,  800.00, 5);
