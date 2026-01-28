DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'admin') THEN
CREATE ROLE admin LOGIN PASSWORD 'password';
END IF;
END$$;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'ticketline') THEN
    CREATE DATABASE ticketline OWNER admin;
END IF;
END$$;
