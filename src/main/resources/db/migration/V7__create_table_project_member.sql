CREATE TABLE project_member
(
    id         UUID         NOT NULL,
    user_id    UUID         NOT NULL,
    project_id UUID         NOT NULL,
    role       project_role NOT NULL DEFAULT 'CONTRIBUTOR',
    adder_id   UUID         NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,

    CONSTRAINT pk_project_member PRIMARY KEY (id),

    CONSTRAINT uk_project_member_user_project UNIQUE (user_id, project_id),

    CONSTRAINT fk_project_member_user FOREIGN KEY (user_id)
        REFERENCES app_user (id) ON DELETE RESTRICT,

    CONSTRAINT fk_project_member_project FOREIGN KEY (project_id)
        REFERENCES project (id) ON DELETE RESTRICT,

    CONSTRAINT fk_project_member_adder FOREIGN KEY (adder_id)
        REFERENCES app_user (id) ON DELETE RESTRICT
);

-- Index required to optimize reverse lookup queries (e.g., "get all users for a specific project")
CREATE INDEX idx_project_member_project_id ON project_member (project_id);

CREATE UNIQUE INDEX uk_project_member_single_owner
    ON project_member (project_id) WHERE role = 'OWNER';
