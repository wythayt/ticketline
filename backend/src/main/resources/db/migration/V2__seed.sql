INSERT INTO application_user (id, email, password, role, enabled)
VALUES (1, 'admin@email.com', '{noop}password', 'ADMIN', TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO app_user (
    email, first_name, last_name, password_hash, role,
    failed_attempts, locked, token_version, lock_reason, lock_timestamp,
    last_login_at, created_at, updated_at, stripe_customer_id, activation_pending
)
VALUES
    ('alice@example.com', 'Alice', 'Customer',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('bob@example.com', 'Bob', 'Customer',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('admin@example.com', 'Admin', 'User',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('admin@google.com', 'Google', 'Admin',
    '$2a$10$/SPTAvB1fKsd5eRWLFa3Regu/ain/WkdvyCTNjo6HCTk.BE47iKy6',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('testuser@example.com', 'Test', 'User',
    '$2a$10$x7W.6C3lZ8S6V5NGJtEWGe5X0H3bT3vNeTygc6iNHy1gjlDWTJ7ne',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('marina@example.com', 'Marina', 'Klein',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('liam@example.com', 'Liam', 'Hughes',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('nora@example.com', 'Nora', 'Fischer',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('admin.ops@example.com', 'Olivia', 'Ops',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE),

    ('admin.support@example.com', 'Sam', 'Support',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE)
ON CONFLICT (email) DO NOTHING;

INSERT INTO unlock_request (user_id, email, status, created_at, resolved_at, resolved_by)
VALUES
    ((SELECT id FROM app_user WHERE email = 'alice@example.com'),
     'alice@example.com', 'OPEN', CURRENT_TIMESTAMP - INTERVAL '3 days', NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'bob@example.com'),
     'bob@example.com', 'RESOLVED', CURRENT_TIMESTAMP - INTERVAL '10 days',
     CURRENT_TIMESTAMP - INTERVAL '8 days', 'admin.support@example.com'),
    ((SELECT id FROM app_user WHERE email = 'testuser@example.com'),
     'testuser@example.com', 'OPEN', CURRENT_TIMESTAMP - INTERVAL '1 day', NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'marina@example.com'),
     'marina@example.com', 'RESOLVED', CURRENT_TIMESTAMP - INTERVAL '15 days',
     CURRENT_TIMESTAMP - INTERVAL '12 days', 'admin.ops@example.com'),
    ((SELECT id FROM app_user WHERE email = 'liam@example.com'),
     'liam@example.com', 'OPEN', CURRENT_TIMESTAMP - INTERVAL '6 days', NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'nora@example.com'),
     'nora@example.com', 'OPEN', CURRENT_TIMESTAMP - INTERVAL '4 days', NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'admin@example.com'),
     'admin@example.com', 'RESOLVED', CURRENT_TIMESTAMP - INTERVAL '20 days',
     CURRENT_TIMESTAMP - INTERVAL '18 days', 'admin.support@example.com'),
    ((SELECT id FROM app_user WHERE email = 'admin@google.com'),
     'admin@google.com', 'OPEN', CURRENT_TIMESTAMP - INTERVAL '2 days', NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'admin.ops@example.com'),
     'admin.ops@example.com', 'RESOLVED', CURRENT_TIMESTAMP - INTERVAL '9 days',
     CURRENT_TIMESTAMP - INTERVAL '7 days', 'admin.support@example.com'),
    ((SELECT id FROM app_user WHERE email = 'admin.support@example.com'),
     'admin.support@example.com', 'OPEN', CURRENT_TIMESTAMP - INTERVAL '5 days', NULL, NULL)
ON CONFLICT DO NOTHING;
