package com.skylineground.modules.projectmember.constant;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectRoleTest {

    @Test
    void shouldReturnTrueWhenRoleIsEqualToRequired() {
        assertThat(ProjectRole.ADMIN.isAtLeast(ProjectRole.ADMIN)).isTrue();
    }

    @Test
    void shouldReturnTrueWhenRoleIsHigherThanRequired() {
        assertThat(ProjectRole.OWNER.isAtLeast(ProjectRole.ADMIN)).isTrue();
    }

    @Test
    void shouldReturnFalseWhenRoleIsLowerThanRequired() {
        assertThat(ProjectRole.CONTRIBUTOR.isAtLeast(ProjectRole.ADMIN)).isFalse();
    }
}
