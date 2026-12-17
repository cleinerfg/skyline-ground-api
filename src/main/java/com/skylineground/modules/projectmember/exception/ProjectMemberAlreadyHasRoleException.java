package com.skylineground.modules.projectmember.exception;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

public class ProjectMemberAlreadyHasRoleException extends AppException {

    public ProjectMemberAlreadyHasRoleException(ProjectRole role) {
        super(ErrorCode.PROJECT_MEMBER_ALREADY_HAS_ROLE, "Project member already has role %s".formatted(role));
    }
}
