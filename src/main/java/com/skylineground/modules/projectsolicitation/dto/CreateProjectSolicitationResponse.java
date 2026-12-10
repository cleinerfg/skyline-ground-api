package com.skylineground.modules.projectsolicitation.dto;

import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
public record CreateProjectSolicitationResponse(
        UUID id,
        UUID projectId,
        UUID userId,
        ProjectSolicitationStatus status,
        UUID reviewerId,
        OffsetDateTime reviewedAt,
        OffsetDateTime createdAt
) {
}
