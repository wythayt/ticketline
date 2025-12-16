\c ticketline

SET search_path TO public;

CREATE TABLE IF NOT EXISTS application_user
(
    id       BIGSERIAL PRIMARY KEY,
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(50)  NOT NULL,
    enabled  BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS message
(
    id         BIGSERIAL PRIMARY KEY,
    text       TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    author_id  BIGINT      REFERENCES application_user (id) ON DELETE SET NULL,
    image_path VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS app_user
(
    id              BIGSERIAL PRIMARY KEY,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(320) NOT NULL UNIQUE,
    password_hash   VARCHAR(100) NOT NULL,
    role            VARCHAR(30)  NOT NULL DEFAULT 'CUSTOMER',
    failed_attempts INT          NOT NULL DEFAULT 0,
    locked          BOOLEAN      NOT NULL DEFAULT FALSE,
    token_version   INT          NOT NULL DEFAULT 0,
    lock_reason     VARCHAR(255),
    lock_timestamp  TIMESTAMPTZ,
    last_login_at   TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    stripe_customer_id VARCHAR(255),

    CONSTRAINT ux_app_user_email UNIQUE (email)
);