-- passwords are BCrypt-hashed (plain: "1234")
INSERT INTO customers (name, gender, identification, address, phone, password, status) VALUES
('Jose Lema',          'MALE',   '1234567890', 'Otavalo sn y principal', '098254785', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE),
('Marianela Montalvo', 'FEMALE', '0987654321', 'Amazonas y NNUU',        '097548965', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE),
('Juan Osorio',        'MALE',   '1122334455', '13 junio y Equinoccial', '098645852', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE);
