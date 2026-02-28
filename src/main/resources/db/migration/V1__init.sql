CREATE TABLE IF NOT EXISTS job
(
    id         UUID PRIMARY KEY,
    payload    jsonb     not null,
    status     varchar   not null,
    created_at timestamp not null,
    updated_at timestamp
);
