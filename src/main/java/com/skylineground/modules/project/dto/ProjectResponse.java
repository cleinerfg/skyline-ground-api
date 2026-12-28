package com.skylineground.modules.project.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Builder
public record ProjectResponse(
        UUID id,
        String name,
        String description,
        BigDecimal budget,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate endDate,
        boolean isFinished,
        UUID creatorId
) {
}
