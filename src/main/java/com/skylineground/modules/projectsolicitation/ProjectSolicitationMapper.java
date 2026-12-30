package com.skylineground.modules.projectsolicitation;

import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationAcceptedResponse;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationCreatedResponse;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProjectSolicitationMapper {

    public ProjectSolicitationCreatedResponse toCreatedResponse(ProjectSolicitation entity) {
        return ProjectSolicitationCreatedResponse.builder()
                .id(entity.getId())
                .projectId(entity.getProject().getId())
                .userId(entity.getUser().getId())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public ProjectSolicitationDetailsResponse toDetailsResponse(ProjectSolicitation entity) {
        return ProjectSolicitationDetailsResponse.builder()
                .id(entity.getId())
                .projectId(entity.getProject().getId())
                .userId(entity.getUser().getId())
                .status(entity.getStatus())
                .reviewerId(entity.getReviewer() != null ? entity.getReviewer().getId() : null)
                .reviewedAt(entity.getReviewedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public ProjectSolicitationAcceptedResponse toAcceptedResponse(
            ProjectSolicitation entity,
            UUID projectMemberId
    ) {
        return ProjectSolicitationAcceptedResponse.builder()
                .id(entity.getId())
                .projectId(entity.getProject().getId())
                .userId(entity.getUser().getId())
                .projectMemberId(projectMemberId)
                .status(entity.getStatus())
                .reviewerId(entity.getReviewer() != null ? entity.getReviewer().getId() : null)
                .reviewedAt(entity.getReviewedAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
