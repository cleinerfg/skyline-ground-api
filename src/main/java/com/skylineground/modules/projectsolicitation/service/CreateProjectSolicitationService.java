package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectReferenceProvider;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.modules.projectsolicitation.helper.ProjectSolicitationValidator;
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

    private final ProjectSolicitationRepository repository;
    private final ProjectSolicitationValidator solicitationValidator;
    private final UserReferenceProvider userReferenceProvider;
    private final ProjectReferenceProvider projectReferenceProvider;
    private final UuidGenerator uuidGenerator;
    private final ProjectSolicitationMapper mapper;

    @Transactional
    public CreateProjectSolicitationResponse execute(UUID userId, UUID projectId) {

        Project project = projectReferenceProvider.provideOrThrow(projectId);

        solicitationValidator.checkUserIsNotProjectMember(userId, projectId);
        solicitationValidator.checkExistsAlreadyPending(userId, projectId);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(uuidGenerator.generate())
                .project(project)
                .user(userReferenceProvider.provide(userId))
                .build();

        ProjectSolicitation savedSolicitation = repository.save(solicitation);

        return mapper.toCreateResponse(savedSolicitation, userId, projectId);
    }
}
