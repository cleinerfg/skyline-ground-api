package com.skylineground.modules.projectsolicitation;

import com.skylineground.modules.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Component
public class ProjectSolicitationMapper {

    public CreateProjectSolicitationResponse toCreateResponse(
            ProjectSolicitation entity,
            UUID userId,
            UUID projectId
    ) {
        return CreateProjectSolicitationResponse.builder()
                .id(entity.getId())
                .projectId(projectId)
                .userId(userId)
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
