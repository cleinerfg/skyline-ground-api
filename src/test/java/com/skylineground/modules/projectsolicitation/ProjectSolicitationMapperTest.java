package com.skylineground.modules.projectsolicitation;

import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectSolicitationMapperTest {

    private final ProjectSolicitationMapper mapper = new ProjectSolicitationMapper();

    @Test
    void shouldMapEntityToCreateResponse() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.now();

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .id(id)
                .build();

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        CreateProjectSolicitationResponse result = mapper.toCreateResponse(
                entity,
                userId,
                projectId
        );

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.projectId()).isEqualTo(projectId);
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.PENDING);
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }
}
