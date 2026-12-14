package com.skylineground.modules.projectmember.persistence;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "project_member")
@Getter
@NoArgsConstructor
public class ProjectMember extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @NotNull
    @Setter
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "role", nullable = false, columnDefinition = "project_role")
    private ProjectRole role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "adder_id", nullable = false, updatable = false)
    private User adder;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Builder(access = AccessLevel.PRIVATE)
    private ProjectMember(UUID id, User user, Project project, ProjectRole role, User adder) {
        super(id);
        this.user = user;
        this.project = project;
        this.role = role;
        this.adder = adder;
    }

    public static ProjectMember createOwner(UUID id, Project project, User creator) {
        return ProjectMember.builder()
                .id(id)
                .project(project)
                .user(creator)
                .adder(creator)
                .role(ProjectRole.OWNER)
                .build();
    }

    public static ProjectMember createContributor(UUID id, Project project, User user, User adder) {
        return ProjectMember.builder()
                .id(id)
                .project(project)
                .user(user)
                .adder(adder)
                .role(ProjectRole.CONTRIBUTOR)
                .build();
    }

}
