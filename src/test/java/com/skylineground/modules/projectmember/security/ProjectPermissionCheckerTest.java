package com.skylineground.modules.projectmember.security;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectPermissionCheckerTest {

    private final ProjectPermissionChecker checker = new ProjectPermissionChecker();

    @Test
    void shouldEnforceContributorPermissions() {
        ProjectMembership contributor = membershipWithRole(ProjectRole.CONTRIBUTOR);

        assertAllowed(checker::checkCanAccess, contributor);

        assertDenied(checker::checkCanListSolicitations, contributor);
        assertDenied(checker::checkCanReviewJoinSolicitation, contributor);
        assertDenied(checker::checkCanApproveCost, contributor);
        assertDenied(checker::checkCanApproveCapitalInjection, contributor);
        assertDenied(checker::checkCanChangeMemberRole, contributor);
    }

    @Test
    void shouldEnforceAdminPermissions() {
        ProjectMembership admin = membershipWithRole(ProjectRole.ADMIN);

        assertAllowed(checker::checkCanAccess, admin);
        assertAllowed(checker::checkCanListSolicitations, admin);
        assertAllowed(checker::checkCanReviewJoinSolicitation, admin);
        assertAllowed(checker::checkCanApproveCost, admin);
        assertAllowed(checker::checkCanApproveCapitalInjection, admin);

        assertDenied(checker::checkCanChangeMemberRole, admin);
    }

    @Test
    void shouldEnforceOwnerPermissions() {
        ProjectMembership owner = membershipWithRole(ProjectRole.OWNER);

        assertAllowed(checker::checkCanAccess, owner);
        assertAllowed(checker::checkCanListSolicitations, owner);
        assertAllowed(checker::checkCanReviewJoinSolicitation, owner);
        assertAllowed(checker::checkCanApproveCost, owner);
        assertAllowed(checker::checkCanApproveCapitalInjection, owner);
        assertAllowed(checker::checkCanChangeMemberRole, owner);
    }

    @Test
    void shouldDenyAllWhenMembershipIsNull() {
        assertEverythingDenied(null);
    }

    @Test
    void shouldDenyAllWhenRoleIsNull() {
        assertEverythingDenied(membershipWithRole(null));
    }

    private void assertEverythingDenied(ProjectMembership membership) {
        assertDenied(checker::checkCanAccess, membership);
        assertDenied(checker::checkCanListSolicitations, membership);
        assertDenied(checker::checkCanReviewJoinSolicitation, membership);
        assertDenied(checker::checkCanApproveCost, membership);
        assertDenied(checker::checkCanApproveCapitalInjection, membership);
        assertDenied(checker::checkCanChangeMemberRole, membership);
    }

    private void assertAllowed(Consumer<ProjectMembership> check, ProjectMembership membership) {
        assertThatCode(() -> check.accept(membership))
                .doesNotThrowAnyException();
    }

    private void assertDenied(Consumer<ProjectMembership> check, ProjectMembership membership) {
        assertThatThrownBy(() -> check.accept(membership))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    private ProjectMembership membershipWithRole(ProjectRole role) {
        return new ProjectMembership(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), role);
    }
}
