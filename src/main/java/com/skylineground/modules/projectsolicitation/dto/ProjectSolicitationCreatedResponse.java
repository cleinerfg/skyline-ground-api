package com.skylineground.modules.projectsolicitation.dto;

import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ProjectSolicitationCreatedResponse(
        UUID id,
        UUID projectId,
        UUID userId,
        ProjectSolicitationStatus status,
        Instant createdAt
) {
}
