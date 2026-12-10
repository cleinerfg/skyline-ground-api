CREATE TABLE project
(
    id                UUID           PRIMARY KEY,
    name              VARCHAR(255)   NOT NULL,
    description       TEXT,
    status            project_status NOT NULL DEFAULT 'PLANNING',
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

    CONSTRAINT chk_project_end_date_matches_status CHECK (
        (status IN ('COMPLETED', 'CANCELED')) = (end_date IS NOT NULL)
    )
);

CREATE INDEX idx_project_status ON project (status);

CREATE UNIQUE INDEX uk_project_creator_name_start
    ON project (creator_id, lower(name), start_date);
