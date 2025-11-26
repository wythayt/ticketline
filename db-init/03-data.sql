\c ticketline

SET search_path TO public;

INSERT INTO application_user (id, email, password, role, enabled)
VALUES (1, 'admin@email.com', '{noop}password', 'ADMIN', TRUE)
    ON CONFLICT (id) DO NOTHING;
