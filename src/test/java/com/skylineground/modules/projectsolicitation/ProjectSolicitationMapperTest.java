package com.skylineground.modules.projectsolicitation;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationAcceptedResponse;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationCreatedResponse;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProjectSolicitationMapperTest {

    private final ProjectSolicitationMapper mapper = new ProjectSolicitationMapper();

    @Test
    void shouldMapEntityToCreatedResponse() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        User user = mock(User.class);
        Project project = mock(Project.class);

        when(user.getId()).thenReturn(userId);
        when(project.getId()).thenReturn(projectId);

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .id(id)
                .user(user)
                .project(project)
                .build();

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        ProjectSolicitationCreatedResponse result = mapper.toCreatedResponse(entity);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.projectId()).isEqualTo(projectId);
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.PENDING);
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldMapEntityToDetailsResponseWithReviewer() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        User user = mock(User.class);
        User reviewer = mock(User.class);
        Project project = mock(Project.class);

        when(user.getId()).thenReturn(userId);
        when(reviewer.getId()).thenReturn(reviewerId);
        when(project.getId()).thenReturn(projectId);

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .id(id)
                .user(user)
                .project(project)
                .build();

        entity.accept(reviewer);

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        ProjectSolicitationDetailsResponse result = mapper.toDetailsResponse(entity);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.projectId()).isEqualTo(projectId);
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.ACCEPTED);
        assertThat(result.reviewerId()).isEqualTo(reviewerId);
        assertThat(result.reviewedAt()).isNotNull();
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldMapEntityToDetailsResponseWithoutReviewer() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        User user = mock(User.class);
        Project project = mock(Project.class);

        when(user.getId()).thenReturn(userId);
        when(project.getId()).thenReturn(projectId);

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .id(id)
                .user(user)
                .project(project)
                .build();

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        ProjectSolicitationDetailsResponse result = mapper.toDetailsResponse(entity);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.projectId()).isEqualTo(projectId);
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.PENDING);
        assertThat(result.reviewerId()).isNull();
        assertThat(result.reviewedAt()).isNull();
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldMapEntityToAcceptedResponseWithReviewer() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID projectMemberId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        User user = mock(User.class);
        User reviewer = mock(User.class);
        Project project = mock(Project.class);

        when(user.getId()).thenReturn(userId);
        when(reviewer.getId()).thenReturn(reviewerId);
        when(project.getId()).thenReturn(projectId);

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .id(id)
                .user(user)
                .project(project)
                .build();

        entity.accept(reviewer);

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        ProjectSolicitationAcceptedResponse result = mapper.toAcceptedResponse(entity, projectMemberId);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.projectId()).isEqualTo(projectId);
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.projectMemberId()).isEqualTo(projectMemberId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.ACCEPTED);
        assertThat(result.reviewerId()).isEqualTo(reviewerId);
        assertThat(result.reviewedAt()).isNotNull();
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldMapEntityToAcceptedResponseWithoutReviewer() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID projectMemberId = UUID.randomUUID();
        Instant createdAt = Instant.now();

        User user = mock(User.class);
        Project project = mock(Project.class);

        when(user.getId()).thenReturn(userId);
        when(project.getId()).thenReturn(projectId);

        ProjectSolicitation entity = ProjectSolicitation.builder()
                .id(id)
                .user(user)
                .project(project)
                .build();

        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        ProjectSolicitationAcceptedResponse result = mapper.toAcceptedResponse(entity, projectMemberId);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.projectId()).isEqualTo(projectId);
        assertThat(result.userId()).isEqualTo(userId);
        assertThat(result.projectMemberId()).isEqualTo(projectMemberId);
        assertThat(result.status()).isEqualTo(ProjectSolicitationStatus.PENDING);
        assertThat(result.reviewerId()).isNull();
        assertThat(result.reviewedAt()).isNull();
        assertThat(result.createdAt()).isEqualTo(createdAt);
    }
}
