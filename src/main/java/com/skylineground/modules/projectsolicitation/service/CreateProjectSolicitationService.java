package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectReferenceProvider;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationAlreadyPendingException;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateProjectSolicitationService {

    private final ProjectSolicitationRepository projectSolicitationRepository;
    private final UserReferenceProvider userReferenceProvider;
    private final ProjectReferenceProvider projectReferenceProvider;
    private final UuidGenerator uuidGenerator;
    private final ProjectSolicitationMapper mapper;

    @Transactional
    public CreateProjectSolicitationResponse execute(UUID userId, UUID projectId) {
        Project project = projectReferenceProvider.provideOrThrow(projectId);

        validateNoPendingSolicitation(userId, projectId);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(uuidGenerator.generate())
                .project(project)
                .user(userReferenceProvider.provide(userId))
                .build();

        ProjectSolicitation savedSolicitation = projectSolicitationRepository.save(solicitation);

        return mapper.toCreateResponse(savedSolicitation, userId, projectId);
    }

    private void validateNoPendingSolicitation(UUID userId, UUID projectId) {
        boolean alreadyExists = projectSolicitationRepository.existsByUserAndProjectAndStatus(
                userId,
                projectId,
                ProjectSolicitationStatus.PENDING
        );

        if (alreadyExists) {
            throw new ProjectSolicitationAlreadyPendingException(projectId);
        }
    }
}
