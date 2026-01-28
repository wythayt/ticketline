\c ticketline

SET search_path TO public;

CREATE TABLE IF NOT EXISTS application_user (
  id BIGSERIAL PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password  VARCHAR(255) NOT NULL,
  role VARCHAR(50)  NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS message (
  id BIGSERIAL PRIMARY KEY,
  text TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  author_id BIGINT REFERENCES application_user(id) ON DELETE SET NULL,
  image_path VARCHAR(500)
);