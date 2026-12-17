package com.skylineground.modules.projectmember.constant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

class AssignableRoleTest {

    @ParameterizedTest
    @EnumSource(AssignableRole.class)
    void toProjectRole_shouldMapToMatchingProjectRole(AssignableRole assignableRole) {
        ProjectRole expected = ProjectRole.valueOf(assignableRole.name());

        ProjectRole result = assignableRole.toProjectRole();

        assertThat(result).isEqualTo(expected);
    }


    @Test
    void toProjectRole_shouldNeverReturnOwner() {
        assertThat(AssignableRole.values())
                .extracting(AssignableRole::toProjectRole)
                .doesNotContain(ProjectRole.OWNER);
    }
}
