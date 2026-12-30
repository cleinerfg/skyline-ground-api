package com.skylineground.modules.projectsolicitation.dto;

import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ProjectSolicitationAcceptedResponse(
        UUID id,
        UUID projectId,
        UUID userId,
        UUID projectMemberId,
        ProjectSolicitationStatus status,
        UUID reviewerId,
        Instant reviewedAt,
        Instant createdAt
) {
}
