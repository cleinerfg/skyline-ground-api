CREATE TABLE project_solicitation
(
    id          UUID                        PRIMARY KEY,
    project_id  UUID                        NOT NULL,
    user_id     UUID                        NOT NULL,
    status      project_solicitation_status NOT NULL DEFAULT 'PENDING',
    reviewer_id UUID,
    reviewed_at TIMESTAMPTZ,
    created_at  TIMESTAMPTZ                 NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ,

    CONSTRAINT fk_project_solicitation_project FOREIGN KEY (project_id)
        REFERENCES project (id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_project_solicitation_user FOREIGN KEY (user_id)
        REFERENCES app_user (id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_project_solicitation_reviewer FOREIGN KEY (reviewer_id)
        REFERENCES app_user (id)
        ON DELETE RESTRICT
);

CREATE INDEX idx_project_solicitation_project_user ON project_solicitation (project_id, user_id);
CREATE INDEX idx_project_solicitation_user_status ON project_solicitation (user_id, status);
CREATE INDEX idx_project_solicitation_project_status ON project_solicitation (project_id, status);
