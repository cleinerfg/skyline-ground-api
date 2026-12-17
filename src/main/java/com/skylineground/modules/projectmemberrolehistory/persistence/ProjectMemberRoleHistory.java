package com.skylineground.modules.projectmemberrolehistory.persistence;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "project_member_role_history")
@Getter
@NoArgsConstructor
public class ProjectMemberRoleHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_member_id", nullable = false, updatable = false)
    private ProjectMember projectMember;

    @NotNull
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "role", nullable = false, updatable = false, columnDefinition = "project_role")
    private ProjectRole role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigner_id", nullable = false, updatable = false)
    private ProjectMember assigner;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    public ProjectMemberRoleHistory(
            UUID id,
            ProjectMember projectMember,
            ProjectRole role,
            ProjectMember assigner
    ) {
        super(id);
        this.projectMember = projectMember;
        this.role = role;
        this.assigner = assigner;
    }
}
