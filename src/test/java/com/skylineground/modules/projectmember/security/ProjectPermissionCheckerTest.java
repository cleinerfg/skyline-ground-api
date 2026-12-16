
package com.skylineground.modules.projectmember.security;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectPermissionCheckerTest {

    @Mock
    private ProjectMemberRepository repository;

    @InjectMocks
    private ProjectPermissionChecker checker;

    private UUID projectId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        projectId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    @Test
    void shouldAllowAccessWhenUserIsContributor() {
        mockRole(ProjectRole.CONTRIBUTOR);

        checker.checkCanAccess(projectId, userId);
    }

    @Test
    void shouldAllowAcceptJoinRequestWhenUserIsAdmin() {
        mockRole(ProjectRole.ADMIN);

        checker.checkCanReviewJoinSolicitation(projectId, userId);
    }

    @Test
    void shouldAllowApproveCostWhenUserIsAdmin() {
        mockRole(ProjectRole.ADMIN);

        checker.checkCanApproveCost(projectId, userId);
    }

    @Test
    void shouldAllowApproveCapitalInjectionWhenUserIsAdmin() {
        mockRole(ProjectRole.ADMIN);

        checker.checkCanApproveCapitalInjection(projectId, userId);
    }

    @Test
    void shouldAllowPromoteToAdminWhenUserIsOwner() {
        mockRole(ProjectRole.OWNER);

        checker.checkCanPromoteToAdmin(projectId, userId);
    }

    @Test
    void shouldThrowForbiddenAccessExceptionWhenUserIsNotMember() {
        mockRole(null);

        assertThatThrownBy(() -> checker.checkCanAccess(projectId, userId))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    void shouldThrowForbiddenAccessExceptionWhenUserHasInsufficientRole() {
        mockRole(ProjectRole.CONTRIBUTOR);

        assertThatThrownBy(() -> checker.checkCanApproveCost(projectId, userId))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    private void mockRole(ProjectRole role) {
        when(repository.findRoleByProjectIdAndUserId(projectId, userId))
                .thenReturn(Optional.ofNullable(role));
    }
}
