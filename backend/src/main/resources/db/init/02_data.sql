MERGE INTO application_user (id, email, password, role, enabled)
    KEY (id)
    VALUES (1, 'admin@email.com', '{noop}password', 'ADMIN', TRUE);

MERGE INTO app_user (email, first_name, last_name, password_hash, role,
    failed_attempts, locked, token_version, lock_reason, lock_timestamp,
    last_login_at, created_at, updated_at, stripe_customer_id, activation_pending, reword_points, deleted)
    KEY (email)
    VALUES
    ('alice@example.com', 'Alice', 'Customer',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('bob@example.com', 'Bob', 'Customer',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('admin@example.com', 'Admin', 'User',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('admin@google.com', 'Google', 'Admin',
    '$2a$10$/SPTAvB1fKsd5eRWLFa3Regu/ain/WkdvyCTNjo6HCTk.BE47iKy6',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('testuser@example.com', 'Test', 'User',
    '$2a$10$x7W.6C3lZ8S6V5NGJtEWGe5X0H3bT3vNeTygc6iNHy1gjlDWTJ7ne',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('marina@example.com', 'Marina', 'Klein',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('liam@example.com', 'Liam', 'Hughes',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('nora@example.com', 'Nora', 'Fischer',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('admin.ops@example.com', 'Olivia', 'Ops',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('admin.support@example.com', 'Sam', 'Support',
    '$2a$10$2q5sE2nC7H6pAqP4b0w0D.0w3pB2bS8qU8s1m3i9gM3mF3y1h2xIy',
    'ADMIN', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE),

    ('buyer@test.com', 'John', 'Snow',
     '$2a$10$/SPTAvB1fKsd5eRWLFa3Regu/ain/WkdvyCTNjo6HCTk.BE47iKy6',
     'CUSTOMER', 0, FALSE, 0, NULL, NULL, NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL, FALSE, 0, FALSE);

INSERT INTO unlock_request (user_id, email, status, created_at, resolved_at, resolved_by)
VALUES
    ((SELECT id FROM app_user WHERE email = 'alice@example.com'),
     'alice@example.com', 'OPEN', DATEADD('DAY', -3, CURRENT_TIMESTAMP), NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'bob@example.com'),
     'bob@example.com', 'RESOLVED', DATEADD('DAY', -10, CURRENT_TIMESTAMP),
     DATEADD('DAY', -8, CURRENT_TIMESTAMP), 'admin.support@example.com'),
    ((SELECT id FROM app_user WHERE email = 'testuser@example.com'),
     'testuser@example.com', 'OPEN', DATEADD('DAY', -1, CURRENT_TIMESTAMP), NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'marina@example.com'),
     'marina@example.com', 'RESOLVED', DATEADD('DAY', -15, CURRENT_TIMESTAMP),
     DATEADD('DAY', -12, CURRENT_TIMESTAMP), 'admin.ops@example.com'),
    ((SELECT id FROM app_user WHERE email = 'liam@example.com'),
     'liam@example.com', 'OPEN', DATEADD('DAY', -6, CURRENT_TIMESTAMP), NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'nora@example.com'),
     'nora@example.com', 'OPEN', DATEADD('DAY', -4, CURRENT_TIMESTAMP), NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'admin@example.com'),
     'admin@example.com', 'RESOLVED', DATEADD('DAY', -20, CURRENT_TIMESTAMP),
     DATEADD('DAY', -18, CURRENT_TIMESTAMP), 'admin.support@example.com'),
    ((SELECT id FROM app_user WHERE email = 'admin@google.com'),
     'admin@google.com', 'OPEN', DATEADD('DAY', -2, CURRENT_TIMESTAMP), NULL, NULL),
    ((SELECT id FROM app_user WHERE email = 'admin.ops@example.com'),
     'admin.ops@example.com', 'RESOLVED', DATEADD('DAY', -9, CURRENT_TIMESTAMP),
     DATEADD('DAY', -7, CURRENT_TIMESTAMP), 'admin.support@example.com'),
    ((SELECT id FROM app_user WHERE email = 'admin.support@example.com'),
     'admin.support@example.com', 'OPEN', DATEADD('DAY', -5, CURRENT_TIMESTAMP), NULL, NULL);


MERGE INTO app_user (
    id, first_name, last_name, email, password_hash, role,
    failed_attempts, locked, token_version,
    created_at, updated_at, activation_pending, reword_points, deleted
)
SELECT
    id,
    first_name,
    last_name,
    email,
    password_hash,
    role,
    failed_attempts,
    locked,
    token_version,
    created_at,
    created_at AS updated_at,
    activation_pending,
    reword_point AS reword_points,
    FALSE AS deleted
FROM CSVREAD('classpath:testData/users.csv', NULL, 'fieldSeparator=; charset=UTF-8');

MERGE INTO event (
                  event_id,
                  category,
                  description,
                  duration,
                  organization_name,
                  title
    )
    KEY (event_id)
    SELECT
        EVENT_ID            AS event_id,
        CATEGORY            AS category,
        DESCRIPTION         AS description,
        DURATION            AS duration,
        ORGANIZATION_NAME   AS organization_name,
        TITLE               AS title
    FROM CSVREAD(
        'classpath:testData/events.csv',
        NULL,
        'fieldSeparator=, charset=UTF-8'
         );

MERGE INTO performance (
                        performance_id,
                        event_id,
                        city,
                        venue,
                        date,
                        time
    )
    KEY (performance_id)
    SELECT
        PERFORMANCE_ID                                            AS performance_id,
        1                                                         AS event_id,
        CITY                                                      AS city,
        VENUE                                                     AS venue,
        CAST(PARSEDATETIME("DATE", 'yyyy/MM/dd') AS DATE)          AS date,
        CAST(PARSEDATETIME("TIME", 'H:mm:ss') AS TIME)             AS time
    FROM CSVREAD(
        'classpath:testData/performances.csv',
        NULL,
        'fieldSeparator=, charset=UTF-8'
         );

ALTER TABLE event ALTER COLUMN event_id RESTART WITH (SELECT MAX(event_id)+1 FROM event);
ALTER TABLE app_user   ALTER COLUMN id        RESTART WITH (SELECT COALESCE(MAX(id), 0) + 1 FROM app_user);
ALTER TABLE performance ALTER COLUMN performance_id RESTART WITH (SELECT COALESCE(MAX(performance_id), 0) + 1 FROM performance);
