package com.skylineground.modules.project.dto;

import com.skylineground.shared.exception.ValidationMessage;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record CreateProjectRequest(

        @NotBlank(message = ValidationMessage.REQUIRED)
        @Size(max = 255, message = ValidationMessage.MAX_LENGTH_255)
        String name,

        String description,

        @NotNull(message = ValidationMessage.REQUIRED)
        @DecimalMin(value = "0.01", message = ValidationMessage.POSITIVE)
        @Digits(integer = 10, fraction = 2, message = ValidationMessage.INVALID_FORMAT)
        BigDecimal budget,

        @NotNull(message = ValidationMessage.REQUIRED)
        LocalDate startDate,

        LocalDate expectedEndDate
) {
}
