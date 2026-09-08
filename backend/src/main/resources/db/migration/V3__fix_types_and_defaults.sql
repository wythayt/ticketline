-- Fix incorrect column types and defaults

-- Ensure performance city/venue are text columns
ALTER TABLE performance
  ALTER COLUMN city TYPE VARCHAR(255);

ALTER TABLE performance
  ALTER COLUMN venue TYPE VARCHAR(255);

-- Ensure app_user reword_points is non-null with default 0
UPDATE app_user SET reword_points = 0 WHERE reword_points IS NULL;

ALTER TABLE app_user
  ALTER COLUMN reword_points SET DEFAULT 0;

ALTER TABLE app_user
  ALTER COLUMN reword_points SET NOT NULL;
