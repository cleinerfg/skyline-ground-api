package com.skylineground.modules.projectsolicitation.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

import java.util.UUID;

public class ProjectSolicitationNotPendingException extends AppException {

    public ProjectSolicitationNotPendingException(UUID solicitationId) {
        super(
                ErrorCode.PROJECT_SOLICITATION_NOT_PENDING,
                "Project solicitation '%s' is not pending."
                        .formatted(solicitationId)
        );
    }
}
