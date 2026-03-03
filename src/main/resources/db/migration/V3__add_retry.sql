ALTER TABLE IF EXISTS job
    ADD COLUMN attempt smallint DEFAULT 0,
    ADD COLUMN max_attempts smallint;
