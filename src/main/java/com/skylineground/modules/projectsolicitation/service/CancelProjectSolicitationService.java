package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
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
    private final UserReferenceProvider userReferenceProvider;

    @Transactional
    public void execute(UUID userId, UUID solicitationId) {
        User user = userReferenceProvider.provide(userId);

        ProjectSolicitation solicitation = projectSolicitationRepository
                .findById(solicitationId)
                .orElseThrow(() -> AppException.resourceNotFound(
                        "Project solicitation",
                        solicitationId
                ));

        validateOwnership(user, solicitation);
        validatePendingStatus(solicitation);

        solicitation.cancel();
    }

    private void validateOwnership(User user, ProjectSolicitation solicitation) {
        if (!solicitation.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException();
        }
    }

    private void validatePendingStatus(ProjectSolicitation solicitation) {
        if (solicitation.getStatus() != ProjectSolicitationStatus.PENDING) {
            throw new ProjectSolicitationNotPendingException(
                    solicitation.getId()
            );
        }
    }
}
