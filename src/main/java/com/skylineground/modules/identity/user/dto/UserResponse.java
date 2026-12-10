package com.skylineground.modules.identity.user.dto;

import com.skylineground.modules.identity.user.constant.SystemRole;
import lombok.Builder;

import java.util.UUID;

@Builder
public record UserResponse(
        UUID id,
        String name,
        String email,
        SystemRole systemRole
) {
}
