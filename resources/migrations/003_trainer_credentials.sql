ALTER TABLE trainers
    ADD COLUMN email TEXT UNIQUE,
    ADD COLUMN password_hash TEXT,
    ADD CONSTRAINT trainers_credentials_check
        CHECK ((email IS NULL) = (password_hash IS NULL));
