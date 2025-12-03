\c ticketline

SET search_path TO public;

INSERT INTO application_user (id, email, password, role, enabled)
VALUES (1, 'admin@email.com', '{noop}password', 'ADMIN', TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO app_user
(first_name, last_name, email, phone, password_hash, role,
 failed_attempts, locked, token_version, lock_reason, lock_timestamp, last_login_at, created_at, updated_at)
VALUES ('Alice', 'Customer', 'alice@example.com', NULL,
        '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
        'CUSTOMER',
        0, FALSE, 0, NULL, NULL, NULL, NOW(), NOW()),

       ('Bob', 'Customer', 'bob@example.com', NULL,
        '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
        'CUSTOMER',
        0, FALSE, 0, NULL, NULL, NULL, NOW(), NOW()),

       ('Admin', 'User', 'admin@example.com', NULL,
        '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
        'ADMIN',
        0, FALSE, 0, NULL, NULL, NULL, NOW(), NOW());

INSERT INTO app_user
(first_name, last_name, email, phone, password_hash, role,
 failed_attempts, locked, token_version, lock_reason, lock_timestamp, last_login_at, created_at, updated_at)
VALUES (
           'Test', 'User', 'testuser@example.com', NULL,
           '$2a$10$x7W.6C3lZ8S6V5NGJtEWGe5X0H3bT3vNeTygc6iNHy1gjlDWTJ7ne',
           'CUSTOMER',
           0, FALSE, 0, NULL, NULL, NULL, NOW(), NOW()
       );
