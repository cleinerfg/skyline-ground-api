package com.skylineground.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectReferenceProvider;
import com.skylineground.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.projectsolicitation.exception.ProjectSolicitationAlreadyPendingException;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitationRepository;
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
    public CreateProjectSolicitationResponse execute(UUID userExternalId, UUID projectExternalId) {

        User user = userReferenceProvider.provide(userExternalId);
        Project project = projectReferenceProvider.provide(projectExternalId);

        validatePendingSolicitation(user, project, projectExternalId);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .externalId(uuidGenerator.generate())
                .project(project)
                .user(user)
                .build();

        ProjectSolicitation savedSolicitation = projectSolicitationRepository.save(solicitation);

        return mapper.toCreateResponse(
                savedSolicitation,
                userExternalId,
                projectExternalId
        );
    }

    private void validatePendingSolicitation(User user, Project project, UUID projectExternalId) {
        boolean alreadyExists = projectSolicitationRepository.existsByUserAndProjectAndStatus(
                user.getId(),
                project.getId(),
                ProjectSolicitationStatus.PENDING
        );

        if (alreadyExists) {
            throw new ProjectSolicitationAlreadyPendingException(projectExternalId);
        }
    }
}
