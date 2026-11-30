package com.skylineground.projectsolicitation.dto;

import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.UUID;

@Builder
public record CreateProjectSolicitationResponse(
        UUID externalId,
        UUID projectId,
        UUID userId,
        ProjectSolicitationStatus status,
        UUID reviewerId,
        OffsetDateTime reviewedAt,
        OffsetDateTime createdAt
) {
}
