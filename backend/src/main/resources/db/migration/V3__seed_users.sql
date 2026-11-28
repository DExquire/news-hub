-- Default demo accounts. The password column stores BCrypt hashes; because SQL cannot
-- portably generate BCrypt, the runtime UserSeeder reconciles these rows on startup to the
-- documented demo credentials (admin/admin123, editor/editor123, reader/reader123) and only
-- re-encodes a password when it does not already match. The hash below is a valid BCrypt
-- placeholder that UserSeeder replaces with a correctly-encoded value on first boot.
insert into app_users (username, password, role) values
    ('admin',  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
    ('editor', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'EDITOR'),
    ('reader', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'READER');
