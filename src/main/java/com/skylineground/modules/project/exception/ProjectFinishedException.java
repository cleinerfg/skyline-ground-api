package com.skylineground.modules.project.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

import java.util.UUID;

public class ProjectFinishedException extends AppException {

    public ProjectFinishedException(UUID projectId) {
        super(
                ErrorCode.PROJECT_FINISHED,
                "Project is finished and does not accept write operations, id: " + projectId
        );
    }
}
