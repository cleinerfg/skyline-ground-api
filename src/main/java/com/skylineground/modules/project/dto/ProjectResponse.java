package com.skylineground.modules.project.dto;

import com.skylineground.modules.identity.user.dto.UserResponse;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record ProjectResponse(
        UUID id,
        String name,
        String description,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate endDate,
        boolean isFinished,
        UserResponse creator
) {
}
