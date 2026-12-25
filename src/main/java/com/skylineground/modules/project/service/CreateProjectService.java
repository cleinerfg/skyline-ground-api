package com.skylineground.modules.project.service;

import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.modules.project.ProjectMapper;
import com.skylineground.modules.project.dto.CreateProjectRequest;
import com.skylineground.modules.project.dto.ProjectResponse;
import com.skylineground.modules.project.exception.ProjectAlreadyExistsException;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectRepository;
import com.skylineground.modules.projectmember.service.AddProjectOwnerService;
import com.skylineground.shared.config.uuid.UuidGenerator;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final UserReferenceProvider userReferenceProvider;
    private final AddProjectOwnerService addProjectOwnerService;
    private final UuidGenerator uuidGenerator;
    private final ProjectMapper mapper;

    @Transactional
    public ProjectResponse execute(UUID creatorId, CreateProjectRequest request) {
        validateDates(
                request.startDate(),
                request.expectedEndDate()
        );

        projectRepository.findDuplicate(
                creatorId,
                request.name(),
                request.startDate()
        ).ifPresent(existingId -> {
            throw new ProjectAlreadyExistsException(existingId);
        });


        User creator = userReferenceProvider.provide(creatorId);

        Project project = mapper.toEntity(uuidGenerator.generate(), request, creator);
        Project savedProject = projectRepository.save(project);

        addProjectOwnerService.execute(savedProject, creator);

        UserResponse creatorSummary = userRepository
                .findSummaryById(creatorId)
                .orElseThrow(() -> AppException.resourceNotFound("User", creatorId));

        return mapper.toResponse(
                savedProject,
                creatorSummary
        );
    }

    private void validateDates(LocalDate startDate, LocalDate expectedEndDate) {
        if (startDate.isAfter(expectedEndDate)) {
            throw AppException.invalidPeriod(
                    startDate.toString(),
                    expectedEndDate.toString()
            );
        }
    }
}
