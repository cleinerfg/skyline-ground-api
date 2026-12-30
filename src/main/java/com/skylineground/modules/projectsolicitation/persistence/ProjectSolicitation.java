
package com.skylineground.modules.projectsolicitation.persistence;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "project_solicitation")
@Getter
@NoArgsConstructor
public class ProjectSolicitation extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "project_solicitation_status")
    private ProjectSolicitationStatus status = ProjectSolicitationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Builder
    public ProjectSolicitation(UUID id, Project project, User user) {
        super(id);
        this.project = project;
        this.user = user;
    }

    public void accept(User reviewer) {
        review(reviewer, ProjectSolicitationStatus.ACCEPTED);
    }

    public void reject(User reviewer) {
        review(reviewer, ProjectSolicitationStatus.REJECTED);
    }

    public void cancel() {
        review(this.user, ProjectSolicitationStatus.CANCELED);
    }

    private void review(User reviewer, ProjectSolicitationStatus status) {
        ensurePendingStatus();
        this.reviewer = reviewer;
        this.status = status;
        this.reviewedAt = Instant.now();
    }

    private void ensurePendingStatus() {
        if (this.status != ProjectSolicitationStatus.PENDING) {
            throw new ProjectSolicitationNotPendingException(getId());
        }
    }
}
