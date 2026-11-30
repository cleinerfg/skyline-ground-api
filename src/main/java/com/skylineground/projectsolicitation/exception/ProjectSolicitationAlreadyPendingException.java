package com.skylineground.projectsolicitation.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

import java.util.UUID;

public class ProjectSolicitationAlreadyPendingException extends AppException {

    public ProjectSolicitationAlreadyPendingException(UUID projectExternalId) {
        super(
                ErrorCode.PROJECT_SOLICITATION_ALREADY_PENDING,
                "A pending project solicitation already exists for project '%s'."
                        .formatted(projectExternalId)
        );
    }
}
