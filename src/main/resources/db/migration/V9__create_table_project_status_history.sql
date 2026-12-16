CREATE TABLE project_status_history
(
    id            UUID           PRIMARY KEY,
    project_id    UUID           NOT NULL,
    status        project_status NOT NULL,
    changed_by_id UUID           NOT NULL,
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_project_status_history_project FOREIGN KEY (project_id)
        REFERENCES project (id) ON DELETE CASCADE,

    CONSTRAINT fk_project_status_history_changed_by FOREIGN KEY (changed_by_id)
        REFERENCES app_user (id) ON DELETE RESTRICT
);

CREATE INDEX idx_project_status_history_project_id ON project_status_history (project_id);
