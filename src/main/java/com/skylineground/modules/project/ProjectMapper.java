package com.skylineground.modules.project;

import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.dto.CreateProjectRequest;
import com.skylineground.modules.project.dto.ProjectResponse;
import com.skylineground.modules.project.persistence.Project;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProjectMapper {

    public Project toEntity(UUID id, CreateProjectRequest request, User creator) {
        return Project.builder()
                .id(id)
                .name(request.name())
                .description(request.description())
                .budget(request.budget())
                .startDate(request.startDate())
                .expectedEndDate(request.expectedEndDate())
                .creator(creator)
                .build();
    }

    public ProjectResponse toResponse(Project entity, UserResponse creatorSummary) {
        return ProjectResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .budget(entity.getBudget())
                .startDate(entity.getStartDate())
                .expectedEndDate(entity.getExpectedEndDate())
                .endDate(entity.getEndDate())
                .isFinished(entity.isFinished())
                .creator(creatorSummary)
                .build();
    }
}
