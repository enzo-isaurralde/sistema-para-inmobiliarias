-- Usuario admin inicial (password: admin123, hasheada con BCrypt)
INSERT INTO users (username, email, password, role, enabled)
VALUES ('admin', 'admin@inmobiliaria.local',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'ADMIN', TRUE);