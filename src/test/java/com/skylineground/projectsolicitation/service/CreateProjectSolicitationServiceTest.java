
package com.skylineground.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectReferenceProvider;
import com.skylineground.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import com.skylineground.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProjectSolicitationServiceTest {

    @Mock
    private ProjectSolicitationRepository repository;

    @Mock
    private UserReferenceProvider userReferenceProvider;

    @Mock
    private ProjectReferenceProvider projectReferenceProvider;

    @Mock
    private UuidGenerator uuidGenerator;

    @Mock
    private ProjectSolicitationMapper mapper;

    @InjectMocks
    private CreateProjectSolicitationService service;

    @Test
    void shouldCreateProjectSolicitationSuccessfully() {
        UUID userExternalId = UUID.randomUUID();
        UUID projectExternalId = UUID.randomUUID();
        UUID solicitationExternalId = UUID.randomUUID();

        Long userId = 1L;
        Long projectId = 2L;

        User user = mock(User.class);
        Project project = mock(Project.class);

        CreateProjectSolicitationResponse expectedResponse =
                mock(CreateProjectSolicitationResponse.class);

        when(userReferenceProvider.provide(userExternalId))
                .thenReturn(user);

        when(projectReferenceProvider.provide(projectExternalId))
                .thenReturn(project);

        when(user.getId()).thenReturn(userId);
        when(project.getId()).thenReturn(projectId);

        when(repository.existsByUserAndProjectAndStatus(
                userId,
                projectId,
                ProjectSolicitationStatus.PENDING
        )).thenReturn(false);

        when(uuidGenerator.generate()).thenReturn(solicitationExternalId);

        when(repository.save(any(ProjectSolicitation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(mapper.toCreateResponse(
                any(ProjectSolicitation.class),
                eq(userExternalId),
                eq(projectExternalId)
        )).thenReturn(expectedResponse);

        CreateProjectSolicitationResponse result =
                service.execute(userExternalId, projectExternalId);

        ArgumentCaptor<ProjectSolicitation> captor =
                ArgumentCaptor.forClass(ProjectSolicitation.class);

        verify(repository).save(captor.capture());

        ProjectSolicitation savedSolicitation = captor.getValue();

        assertThat(savedSolicitation.getExternalId()).isEqualTo(solicitationExternalId);
        assertThat(savedSolicitation.getUser()).isSameAs(user);
        assertThat(savedSolicitation.getProject()).isSameAs(project);
        assertThat(savedSolicitation.getStatus())
                .isEqualTo(ProjectSolicitationStatus.PENDING);

        assertThat(result).isSameAs(expectedResponse);

        verify(mapper).toCreateResponse(
                savedSolicitation,
                userExternalId,
                projectExternalId
        );
    }

    @Test
    void shouldThrowExceptionWhenPendingSolicitationAlreadyExists() {
        UUID userExternalId = UUID.randomUUID();
        UUID projectExternalId = UUID.randomUUID();

        User user = mock(User.class);
        Project project = mock(Project.class);

        when(userReferenceProvider.provide(userExternalId))
                .thenReturn(user);

        when(projectReferenceProvider.provide(projectExternalId))
                .thenReturn(project);

        when(user.getId()).thenReturn(1L);
        when(project.getId()).thenReturn(2L);

        when(repository.existsByUserAndProjectAndStatus(
                1L,
                2L,
                ProjectSolicitationStatus.PENDING
        )).thenReturn(true);

        assertThatThrownBy(() -> service.execute(userExternalId, projectExternalId))
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROJECT_SOLICITATION_ALREADY_PENDING);

        verify(repository, never()).save(any(ProjectSolicitation.class));
        verifyNoInteractions(uuidGenerator, mapper);
    }
}
