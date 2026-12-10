package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import com.skylineground.shared.security.exception.UnauthorizedAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelProjectSolicitationServiceTest {

    @Mock
    private ProjectSolicitationRepository projectSolicitationRepository;

    @Mock
    private ProjectSolicitation solicitation;

    @Mock
    private User owner;

    @InjectMocks
    private CancelProjectSolicitationService service;

    private final UUID userId = UUID.randomUUID();
    private final UUID solicitationId = UUID.randomUUID();

    @Test
    void shouldCancelSolicitationWhenPendingAndOwnedByUser() {
        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);
        when(solicitation.getStatus()).thenReturn(ProjectSolicitationStatus.PENDING);

        service.execute(userId, solicitationId);

        verify(solicitation).cancel();
    }

    @Test
    void shouldThrowUnauthorizedAccessExceptionWhenSolicitationBelongsToAnotherUser() {
        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(UUID.randomUUID());

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isInstanceOf(UnauthorizedAccessException.class);

        verify(solicitation, never()).cancel();
    }

    @Test
    void shouldThrowProjectSolicitationNotPendingExceptionWhenStatusIsNotPending() {
        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);
        when(solicitation.getStatus()).thenReturn(ProjectSolicitationStatus.APPROVED);
        when(solicitation.getId()).thenReturn(solicitationId);

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isInstanceOf(ProjectSolicitationNotPendingException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROJECT_SOLICITATION_NOT_PENDING);

        verify(solicitation, never()).cancel();
    }

    @Test
    void shouldThrowResourceNotFoundWhenSolicitationDoesNotExist() {
        when(projectSolicitationRepository.findById(solicitationId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(userId, solicitationId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verifyNoInteractions(solicitation, owner);
    }
}
