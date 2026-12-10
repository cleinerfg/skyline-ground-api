package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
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

        User user = userReferenceProvider.provide(userId);
        Project project = projectReferenceProvider.provide(projectId);

        validatePendingSolicitation(user, project, projectId);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(uuidGenerator.generate())
                .project(project)
                .user(user)
                .build();

        ProjectSolicitation savedSolicitation = projectSolicitationRepository.save(solicitation);

        return mapper.toCreateResponse(
                savedSolicitation,
                userId,
                projectId
        );
    }

    private void validatePendingSolicitation(User user, Project project, UUID projectId) {
        boolean alreadyExists = projectSolicitationRepository.existsByUserAndProjectAndStatus(
                user.getId(),
                project.getId(),
                ProjectSolicitationStatus.PENDING
        );

        if (alreadyExists) {
            throw new ProjectSolicitationAlreadyPendingException(projectId);
        }
    }
}
