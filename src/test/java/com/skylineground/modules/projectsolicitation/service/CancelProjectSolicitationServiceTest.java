package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.provider.ProjectWritableProvider;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelProjectSolicitationServiceTest {

    @Mock
    private ProjectSolicitationRepository projectSolicitationRepository;

    @Mock
    private ProjectWritableProvider projectWritableProvider;

    @Mock
    private ProjectSolicitationMapper mapper;

    @Mock
    private ProjectSolicitation solicitation;

    @Mock
    private Project project;

    @Mock
    private User owner;

    @InjectMocks
    private CancelProjectSolicitationService service;

    private final UUID userId = UUID.randomUUID();
    private final UUID solicitationId = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();

    @Test
    void shouldCancelSolicitationWhenPendingAndOwnedByUser() {
        ProjectSolicitation savedSolicitation = mock(ProjectSolicitation.class);
        ProjectSolicitationDetailsResponse response = mock(ProjectSolicitationDetailsResponse.class);

        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);
        when(projectSolicitationRepository.save(solicitation)).thenReturn(savedSolicitation);
        when(mapper.toDetailsResponse(savedSolicitation)).thenReturn(response);

        ProjectSolicitationDetailsResponse result = service.execute(userId, solicitationId);

        assertThat(result).isSameAs(response);
        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitation).cancel();
        verify(projectSolicitationRepository).save(solicitation);
        verify(mapper).toDetailsResponse(savedSolicitation);
    }

    @Test
    void shouldThrowExceptionWhenProjectIsNotWritable() {
        RuntimeException exception = new RuntimeException("Project not writable.");

        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        doThrow(exception).when(projectWritableProvider).ensureWritable(projectId);

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isSameAs(exception);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNoInteractions(owner, mapper);
        verify(solicitation, never()).cancel();
        verify(projectSolicitationRepository, never()).save(any());
    }

    @Test
    void shouldThrowForbiddenAccessExceptionWhenSolicitationBelongsToAnotherUser() {
        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(UUID.randomUUID());

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isInstanceOf(ForbiddenAccessException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitation, never()).cancel();
        verify(projectSolicitationRepository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldPropagateExceptionWhenSolicitationIsNotPending() {
        RuntimeException exception = mock(RuntimeException.class);

        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);
        doThrow(exception).when(solicitation).cancel();

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isSameAs(exception);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitation).cancel();
        verify(projectSolicitationRepository, never()).save(any());
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldThrowResourceNotFoundWhenSolicitationDoesNotExist() {
        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verifyNoInteractions(projectWritableProvider, project, solicitation, owner, mapper);
        verify(projectSolicitationRepository, never()).save(any());
    }
}
