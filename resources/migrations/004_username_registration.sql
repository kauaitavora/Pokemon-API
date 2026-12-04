ALTER TABLE trainers
    DROP CONSTRAINT trainers_credentials_check,
    ADD CONSTRAINT trainers_name_key UNIQUE (name);
