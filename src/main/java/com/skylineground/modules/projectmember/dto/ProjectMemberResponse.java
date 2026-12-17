package com.skylineground.modules.projectmember.dto;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ProjectMemberResponse(
        UUID id,
        UUID userId,
        UUID projectId,
        ProjectRole role,
        UUID adderId
) {
}
