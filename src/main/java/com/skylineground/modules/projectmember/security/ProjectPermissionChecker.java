package com.skylineground.modules.projectmember.security;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.springframework.stereotype.Component;

@Component
public class ProjectPermissionChecker {

    public void checkCanAccess(ProjectMembership membership) {
        requireAtLeast(membership, ProjectRole.CONTRIBUTOR);
    }

    public void checkCanListSolicitations(ProjectMembership membership) {
        requireAtLeast(membership, ProjectRole.ADMIN);
    }

    public void checkCanReviewJoinSolicitation(ProjectMembership membership) {
        requireAtLeast(membership, ProjectRole.ADMIN);
    }

    public void checkCanApproveCost(ProjectMembership membership) {
        requireAtLeast(membership, ProjectRole.ADMIN);
    }

    public void checkCanApproveCapitalInjection(ProjectMembership membership) {
        requireAtLeast(membership, ProjectRole.ADMIN);
    }

    public void checkCanChangeMemberRole(ProjectMembership membership) {
        requireAtLeast(membership, ProjectRole.OWNER);
    }

    private void requireAtLeast(ProjectMembership membership, ProjectRole required) {
        if (membership == null || !membership.hasAtLeast(required)) {
            throw new ForbiddenAccessException();
        }
    }
}
