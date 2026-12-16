package com.skylineground.modules.projectmember.security;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProjectPermissionCheckerTest {

    private ProjectPermissionChecker checker;

    private UUID memberId;
    private UUID projectId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        checker = new ProjectPermissionChecker();
        memberId = UUID.randomUUID();
        projectId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    @Test
    void shouldAllowAccessWhenUserIsContributor() {
        ProjectMembership membership = membershipWithRole(ProjectRole.CONTRIBUTOR);

        assertThatCode(() -> checker.checkCanAccess(membership))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowListSolicitationsWhenUserIsAdmin() {
        ProjectMembership membership = membershipWithRole(ProjectRole.ADMIN);

        assertThatCode(() -> checker.checkCanListSolicitations(membership))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowReviewJoinSolicitationWhenUserIsAdmin() {
        ProjectMembership membership = membershipWithRole(ProjectRole.ADMIN);

        assertThatCode(() -> checker.checkCanReviewJoinSolicitation(membership))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowApproveCostWhenUserIsAdmin() {
        ProjectMembership membership = membershipWithRole(ProjectRole.ADMIN);

        assertThatCode(() -> checker.checkCanApproveCost(membership))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowApproveCapitalInjectionWhenUserIsAdmin() {
        ProjectMembership membership = membershipWithRole(ProjectRole.ADMIN);

        assertThatCode(() -> checker.checkCanApproveCapitalInjection(membership))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowChangeMemberRoleWhenUserIsOwner() {
        ProjectMembership membership = membershipWithRole(ProjectRole.OWNER);

        assertThatCode(() -> checker.checkCanChangeMemberRole(membership))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldThrowForbiddenAccessExceptionWhenMembershipIsNull() {
        assertThatThrownBy(() -> checker.checkCanAccess(null))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    void shouldThrowForbiddenAccessExceptionWhenRoleIsNull() {
        ProjectMembership membership = membershipWithRole(null);

        assertThatThrownBy(() -> checker.checkCanAccess(membership))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    void shouldThrowForbiddenAccessExceptionWhenUserHasInsufficientRole() {
        ProjectMembership membership = membershipWithRole(ProjectRole.CONTRIBUTOR);

        assertThatThrownBy(() -> checker.checkCanApproveCost(membership))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    private ProjectMembership membershipWithRole(ProjectRole role) {
        return new ProjectMembership(memberId, userId, projectId, role);
    }
}
