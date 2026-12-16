
package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectReferenceProvider;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.modules.projectsolicitation.helper.ProjectSolicitationValidator;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import com.skylineground.shared.exception.AppException;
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
    private ProjectSolicitationValidator solicitationValidator;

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

    private final UUID userId = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();

    @Test
    void shouldCreateProjectSolicitationSuccessfully() {
        UUID solicitationId = UUID.randomUUID();

        User user = mock(User.class);
        Project project = mock(Project.class);

        CreateProjectSolicitationResponse expectedResponse =
                mock(CreateProjectSolicitationResponse.class);

        when(projectReferenceProvider.provideOrThrow(projectId)).thenReturn(project);
        when(uuidGenerator.generate()).thenReturn(solicitationId);
        when(userReferenceProvider.provide(userId)).thenReturn(user);
        when(repository.save(any(ProjectSolicitation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toCreateResponse(
                any(ProjectSolicitation.class),
                eq(userId),
                eq(projectId)
        )).thenReturn(expectedResponse);

        CreateProjectSolicitationResponse result = service.execute(userId, projectId);

        ArgumentCaptor<ProjectSolicitation> captor =
                ArgumentCaptor.forClass(ProjectSolicitation.class);

        verify(repository).save(captor.capture());

        ProjectSolicitation savedSolicitation = captor.getValue();

        assertThat(savedSolicitation.getId()).isEqualTo(solicitationId);
        assertThat(savedSolicitation.getUser()).isSameAs(user);
        assertThat(savedSolicitation.getProject()).isSameAs(project);
        assertThat(savedSolicitation.getStatus())
                .isEqualTo(ProjectSolicitationStatus.PENDING);

        assertThat(result).isSameAs(expectedResponse);

        verify(projectReferenceProvider).provideOrThrow(projectId);
        verify(solicitationValidator).checkUserIsNotProjectMember(userId, projectId);
        verify(solicitationValidator).checkExistsAlreadyPending(userId, projectId);
        verify(mapper).toCreateResponse(savedSolicitation, userId, projectId);
    }

    @Test
    void shouldPropagateExceptionWhenProjectDoesNotExist() {
        AppException exception = AppException.resourceNotFound("Project", projectId);

        when(projectReferenceProvider.provideOrThrow(projectId)).thenThrow(exception);

        assertThatThrownBy(() -> service.execute(userId, projectId))
                .isSameAs(exception);

        verify(projectReferenceProvider).provideOrThrow(projectId);

        verifyNoInteractions(
                solicitationValidator,
                repository,
                userReferenceProvider,
                uuidGenerator,
                mapper
        );
    }

    @Test
    void shouldPropagateExceptionWhenValidationFails() {
        Project project = mock(Project.class);
        RuntimeException exception = new RuntimeException("Validation failed.");

        when(projectReferenceProvider.provideOrThrow(projectId)).thenReturn(project);

        doThrow(exception).when(solicitationValidator)
                .checkUserIsNotProjectMember(userId, projectId);

        assertThatThrownBy(() -> service.execute(userId, projectId))
                .isSameAs(exception);

        verify(projectReferenceProvider).provideOrThrow(projectId);
        verify(solicitationValidator).checkUserIsNotProjectMember(userId, projectId);
        verify(solicitationValidator, never())
                .checkExistsAlreadyPending(any(), any());

        verifyNoInteractions(repository, userReferenceProvider, uuidGenerator, mapper);
    }
}
