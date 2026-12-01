package com.skylineground.modules.project.dto;

import com.skylineground.modules.identity.user.dto.UserSummary;
import com.skylineground.modules.project.constant.ProjectStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record ProjectResponse(
        UUID externalId,
        String name,
        String description,
        ProjectStatus status,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate endDate,
        UserSummary creator
) {
}
