CREATE TABLE project
(
    id                UUID           PRIMARY KEY,
    name              VARCHAR(255)   NOT NULL,
    description       TEXT,
    budget            NUMERIC(12, 2) NOT NULL,
    start_date        DATE           NOT NULL,
    expected_end_date DATE,
    end_date          DATE,
    creator_id        UUID           NOT NULL,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMPTZ,

    CONSTRAINT fk_project_creator FOREIGN KEY (creator_id)
        REFERENCES app_user (id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_project_dates CHECK (
        (expected_end_date IS NULL OR expected_end_date >= start_date)
        AND (end_date IS NULL OR end_date >= start_date)
    ),

    CONSTRAINT chk_project_budget CHECK (budget >= 0)
);

CREATE UNIQUE INDEX uk_project_creator_name_start
    ON project (creator_id, lower(name), start_date);

CREATE INDEX idx_project_active
    ON project (id)
    WHERE end_date IS NULL;
