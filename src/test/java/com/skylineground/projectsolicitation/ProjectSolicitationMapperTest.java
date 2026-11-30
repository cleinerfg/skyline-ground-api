package com.skylineground.projectsolicitation;

import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitation;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectSolicitationMapperTest {

    private final ProjectSolicitationMapper mapper = new ProjectSolicitationMapper();

    @Test
    void shouldMapEntityToCreateResponse() {
        UUID externalId = UUID.randomUUID();
        UUID userExternalId = UUID.randomUUID();
        UUID projectExternalId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now();

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .externalId(externalId)
                .build();

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        CreateProjectSolicitationResponse result = mapper.toCreateResponse(
                entity,
                userExternalId,
                projectExternalId
        );

        assertThat(result.externalId()).isEqualTo(externalId);
        assertThat(result.projectId()).isEqualTo(projectExternalId);
        assertThat(result.userId()).isEqualTo(userExternalId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.PENDING);
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }
}
