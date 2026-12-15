package com.skylineground.modules.projectmember.security;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectPermissionChecker {

    private final ProjectMemberRepository repository;

    public void checkCanAcceptJoinRequest(UUID projectId, UUID userId) {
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
        boolean hasPermission = repository.findByProjectIdAndUserId(projectId, userId)
                .map(ProjectMember::getRole)
                .filter(role -> role.isAtLeast(required))
                .isPresent();

        if (!hasPermission) {
            throw new ForbiddenAccessException();
        }
    }
}
