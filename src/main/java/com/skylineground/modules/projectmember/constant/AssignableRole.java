package com.skylineground.modules.projectmember.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum AssignableRole {
    ADMIN(ProjectRole.ADMIN),
    CONTRIBUTOR(ProjectRole.CONTRIBUTOR);

    private final ProjectRole projectRole;

    public ProjectRole toProjectRole() {
        return projectRole;
    }
}
