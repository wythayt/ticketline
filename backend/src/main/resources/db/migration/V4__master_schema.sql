-- Keep the newer master model when adopting the deployment schema.
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS deleted boolean NOT NULL DEFAULT false;
ALTER TABLE performance ALTER COLUMN event_id DROP NOT NULL;

-- V2 inserts explicit IDs into these identity-backed tables.
SELECT setval(pg_get_serial_sequence('application_user', 'id'),
              COALESCE((SELECT MAX(id) FROM application_user), 1),
              EXISTS (SELECT 1 FROM application_user));
