-- Table name "user" is reserved in PostgreSQL, so we chose "app_user" instead.

CREATE TABLE app_user
(
    id            UUID         PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    system_role   system_role  NOT NULL DEFAULT 'MEMBER',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ
);

CREATE UNIQUE INDEX uk_app_user_email ON app_user (lower(email));
