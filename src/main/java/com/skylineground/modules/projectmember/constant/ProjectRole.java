package com.skylineground.modules.projectmember.constant;


public enum ProjectRole {
    CONTRIBUTOR(1),
    ADMIN(2),
    OWNER(3);

    private final int level;

    ProjectRole(int level) {
        this.level = level;
    }

    public boolean isAtLeast(ProjectRole required) {
        return level >= required.level;
    }
}
