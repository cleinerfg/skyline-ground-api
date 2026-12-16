package com.skylineground.modules.projectsolicitation.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

import java.util.UUID;

public class UserAlreadyProjectMemberException extends AppException {

    public UserAlreadyProjectMemberException(UUID projectId) {
        super(
                ErrorCode.USER_ALREADY_PROJECT_MEMBER,
                "User is already a member of project '%s'."
                        .formatted(projectId)
        );
    }
}
