package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.project.provider.ProjectWritableProvider;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CancelProjectSolicitationService {

    private final ProjectSolicitationRepository repository;
    private final ProjectWritableProvider projectWritableProvider;
    private final ProjectSolicitationMapper mapper;

    @Transactional
    public ProjectSolicitationDetailsResponse execute(UUID userId, UUID solicitationId) {
        ProjectSolicitation solicitation = repository
                .findById(solicitationId)
                .orElseThrow(() -> AppException.resourceNotFound(
                        "Project solicitation",
                        solicitationId
                ));

        projectWritableProvider.ensureWritable(solicitation.getProject().getId());
        validateOwnership(userId, solicitation);

        solicitation.cancel();
        return mapper.toDetailsResponse(repository.save(solicitation));
    }

    private void validateOwnership(UUID userId, ProjectSolicitation solicitation) {
        if (!userId.equals(solicitation.getUser().getId())) {
            throw new ForbiddenAccessException();
        }
    }
}
