package com.skylineground.modules.projectmember.security;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectPermissionChecker {

    private final ProjectMemberRepository repository;

    public void checkCanAccess(UUID projectId, UUID userId) {
        requireAtLeast(projectId, userId, ProjectRole.CONTRIBUTOR);
    }

    public void checkCanListSolicitations(UUID projectId, UUID userId) {
        requireAtLeast(projectId, userId, ProjectRole.ADMIN);
    }

    public void checkCanReviewJoinSolicitation(UUID projectId, UUID userId) {
        requireAtLeast(projectId, userId, ProjectRole.ADMIN);
    }

    public void checkCanApproveCost(UUID projectId, UUID userId) {
        requireAtLeast(projectId, userId, ProjectRole.ADMIN);
    }

    public void checkCanApproveCapitalInjection(UUID projectId, UUID userId) {
        requireAtLeast(projectId, userId, ProjectRole.ADMIN);
    }

    public void checkCanPromoteToAdmin(UUID projectId, UUID userId) {
        requireAtLeast(projectId, userId, ProjectRole.OWNER);
    }

    private void requireAtLeast(UUID projectId, UUID userId, ProjectRole required) {
        boolean hasPermission = repository.findRoleByProjectIdAndUserId(projectId, userId)
                .map(role -> role.isAtLeast(required))
                .orElse(false);

        if (!hasPermission) {
            throw new ForbiddenAccessException();
        }
    }
}
