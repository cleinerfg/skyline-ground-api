package com.skylineground.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitationRepository;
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
    public void execute(UUID userExternalId, UUID solicitationExternalId) {
        User user = userReferenceProvider.provide(userExternalId);

        ProjectSolicitation solicitation = projectSolicitationRepository
                .findByExternalId(solicitationExternalId)
                .orElseThrow(() -> AppException.resourceNotFound(
                        "Project solicitation",
                        solicitationExternalId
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
                    solicitation.getExternalId()
            );
        }
    }
}
