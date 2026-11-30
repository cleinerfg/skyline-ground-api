package com.skylineground.projectsolicitation.persistence;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "project_solicitation")
@Getter
@NoArgsConstructor
public class ProjectSolicitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "external_id", nullable = false, unique = true, updatable = false)
    private UUID externalId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "project_solicitation_status")
    private ProjectSolicitationStatus status = ProjectSolicitationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Builder
    public ProjectSolicitation(UUID externalId, Project project, User user) {
        this.externalId = externalId;
        this.project = project;
        this.user = user;
    }

    public void applyReview(User reviewer, boolean approve) {
        this.reviewer = reviewer;
        this.status = approve ? ProjectSolicitationStatus.APPROVED : ProjectSolicitationStatus.REJECTED;
        this.reviewedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void cancelRequest() {
        this.status = ProjectSolicitationStatus.CANCELED;
    }
}
