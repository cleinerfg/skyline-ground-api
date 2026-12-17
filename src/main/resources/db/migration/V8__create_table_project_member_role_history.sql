CREATE TABLE project_member_role_history
(
    id                UUID         NOT NULL,
    project_member_id UUID         NOT NULL,
    role              project_role NOT NULL,
    assigner_id       UUID         NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_project_member_role_history PRIMARY KEY (id),

    CONSTRAINT fk_project_member_role_history_project_member FOREIGN KEY (project_member_id)
        REFERENCES project_member (id) ON DELETE RESTRICT,

    CONSTRAINT fk_project_member_role_history_assigner FOREIGN KEY (assigner_id)
        REFERENCES project_member (id) ON DELETE RESTRICT
);

CREATE INDEX idx_project_member_role_history_project_member_id
    ON project_member_role_history (project_member_id);

CREATE INDEX idx_project_member_role_history_assigner_id
    ON project_member_role_history (assigner_id);
