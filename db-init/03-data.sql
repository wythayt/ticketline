\c ticketline

SET search_path TO public;

INSERT INTO application_user (id, email, password, role, enabled)
VALUES (1, 'admin@email.com', '{noop}password', 'ADMIN', TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO app_user (first_name, last_name, email, phone, password_hash, role)
VALUES ('Alice', 'Customer', 'alice@example.com', NULL,
        '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy', 'CUSTOMER'),
       ('Bob', 'Customer', 'bob@example.com', NULL,
        '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy', 'CUSTOMER'),
       ('Admin', 'User', 'admin@example.com', NULL,
        '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy', 'ADMIN');