package com.skylineground.modules.project.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

import java.util.UUID;

public class ProjectNotActiveException extends AppException {

    public ProjectNotActiveException(UUID projectId) {
        super(
                ErrorCode.PROJECT_NOT_ACTIVE,
                "Project is not active and does not accept write operations, id: " + projectId
        );
    }
}
