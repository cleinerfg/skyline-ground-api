package com.skylineground.modules.projectmember.dto;

import com.skylineground.modules.projectmember.constant.AssignableRole;
import jakarta.validation.constraints.NotNull;

public record ChangeProjectMemberRoleRequest(
        @NotNull AssignableRole role
) {
}
