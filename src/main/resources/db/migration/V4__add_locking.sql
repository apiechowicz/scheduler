ALTER TABLE IF EXISTS job
    ADD COLUMN locked_until timestamp;
