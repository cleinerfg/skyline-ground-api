package com.skylineground.projectsolicitation;

import com.skylineground.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitation;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Component
public class ProjectSolicitationMapper {

    public CreateProjectSolicitationResponse toCreateResponse(
            ProjectSolicitation entity,
            UUID userExternalId,
            UUID projectExternalId
    ) {
        return CreateProjectSolicitationResponse.builder()
                .externalId(entity.getExternalId())
                .projectId(projectExternalId)
                .userId(userExternalId)
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
