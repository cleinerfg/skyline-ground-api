
package com.skylineground.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.projectsolicitation.persistence.ProjectSolicitationRepository;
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
    private UserReferenceProvider userReferenceProvider;

    @Mock
    private User user;

    @Mock
    private ProjectSolicitation solicitation;

    @InjectMocks
    private CancelProjectSolicitationService service;

    private final UUID userExternalId = UUID.randomUUID();
    private final UUID solicitationExternalId = UUID.randomUUID();
    private final Long userId = 1L;

    @Test
    void shouldCancelSolicitationWhenPendingAndOwnedByUser() {
        when(userReferenceProvider.provide(userExternalId)).thenReturn(user);
        when(projectSolicitationRepository.findByExternalId(solicitationExternalId))
                .thenReturn(Optional.of(solicitation));
        when(user.getId()).thenReturn(userId);
        when(solicitation.getUser()).thenReturn(user);
        when(solicitation.getStatus()).thenReturn(ProjectSolicitationStatus.PENDING);

        service.execute(userExternalId, solicitationExternalId);

        verify(solicitation).cancel();
    }

    @Test
    void shouldThrowUnauthorizedAccessExceptionWhenSolicitationBelongsToAnotherUser() {
        User owner = mock(User.class);

        when(userReferenceProvider.provide(userExternalId)).thenReturn(user);
        when(projectSolicitationRepository.findByExternalId(solicitationExternalId))
                .thenReturn(Optional.of(solicitation));
        when(user.getId()).thenReturn(userId);
        when(solicitation.getUser()).thenReturn(owner);
        when(owner.getId()).thenReturn(2L);

        assertThatThrownBy(() -> service.execute(userExternalId, solicitationExternalId))
                .isInstanceOf(UnauthorizedAccessException.class);

        verify(solicitation, never()).cancel();
    }

    @Test
    void shouldThrowProjectSolicitationNotPendingExceptionWhenStatusIsNotPending() {
        when(userReferenceProvider.provide(userExternalId)).thenReturn(user);
        when(projectSolicitationRepository.findByExternalId(solicitationExternalId))
                .thenReturn(Optional.of(solicitation));
        when(user.getId()).thenReturn(userId);
        when(solicitation.getUser()).thenReturn(user);
        when(solicitation.getStatus()).thenReturn(ProjectSolicitationStatus.APPROVED);
        when(solicitation.getExternalId()).thenReturn(solicitationExternalId);

        assertThatThrownBy(() -> service.execute(userExternalId, solicitationExternalId))
                .isInstanceOf(ProjectSolicitationNotPendingException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROJECT_SOLICITATION_NOT_PENDING);

        verify(solicitation, never()).cancel();
    }

    @Test
    void shouldThrowResourceNotFoundWhenSolicitationDoesNotExist() {
        when(userReferenceProvider.provide(userExternalId)).thenReturn(user);
        when(projectSolicitationRepository.findByExternalId(solicitationExternalId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(userExternalId, solicitationExternalId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verifyNoInteractions(solicitation);
    }
}
