package com.skylineground.modules.projectmember.persistence.membership;

import com.skylineground.modules.projectmember.constant.ProjectRole;

import java.util.UUID;

public record ProjectMembership(
        UUID memberId,
        UUID userId,
        UUID projectId,
        ProjectRole role
) {
    public boolean hasAtLeast(ProjectRole required) {
        return role != null && role.isAtLeast(required);
    }
}
