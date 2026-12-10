package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.security.exception.UnauthorizedAccessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CancelProjectSolicitationService {

    private final ProjectSolicitationRepository projectSolicitationRepository;

    @Transactional
    public void execute(UUID userId, UUID solicitationId) {
        ProjectSolicitation solicitation = projectSolicitationRepository
                .findById(solicitationId)
                .orElseThrow(() -> AppException.resourceNotFound(
                        "Project solicitation",
                        solicitationId
                ));

        validateOwnership(userId, solicitation);
        validatePendingStatus(solicitation);

        solicitation.cancel();
    }

    private void validateOwnership(UUID userId, ProjectSolicitation solicitation) {
        if (!userId.equals(solicitation.getUser().getId())) {
            throw new UnauthorizedAccessException();
        }
    }

    private void validatePendingStatus(ProjectSolicitation solicitation) {
        if (solicitation.getStatus() != ProjectSolicitationStatus.PENDING) {
            throw new ProjectSolicitationNotPendingException(solicitation.getId());
        }
    }
}
