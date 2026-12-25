package com.skylineground.modules.identity.user.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record UserResponse(
        UUID id,
        String name,
        String email,
        Instant createdAt
) {
}
