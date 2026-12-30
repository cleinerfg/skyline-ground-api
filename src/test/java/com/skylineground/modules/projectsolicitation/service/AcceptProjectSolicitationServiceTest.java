package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.provider.ProjectWritableProvider;
import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembershipFinder;
import com.skylineground.modules.projectmember.security.ProjectPermissionChecker;
import com.skylineground.modules.projectmember.service.AddProjectContributorService;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationAcceptedResponse;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import com.skylineground.modules.projectsolicitation.helper.ProjectSolicitationValidator;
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
class AcceptProjectSolicitationServiceTest {

    @Mock
    private ProjectSolicitationRepository repository;

    @Mock
    private ProjectMembershipFinder membershipFinder;

    @Mock
    private ProjectSolicitationValidator solicitationValidator;

    @Mock
    private ProjectPermissionChecker projectPermissionChecker;

    @Mock
    private AddProjectContributorService addProjectContributorService;

    @Mock
    private ProjectWritableProvider projectWritableProvider;

    @Mock
    private UserReferenceProvider userReferenceProvider;

    @Mock
    private ProjectSolicitationMapper mapper;

    @InjectMocks
    private AcceptProjectSolicitationService service;

    @Test
    void shouldThrowExceptionWhenSolicitationDoesNotExist() {
        UUID solicitationId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();

        when(repository.findById(solicitationId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(solicitationId, reviewerId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verifyNoInteractions(
                projectWritableProvider,
                membershipFinder,
                solicitationValidator,
                projectPermissionChecker,
                addProjectContributorService,
                userReferenceProvider,
                mapper
        );

        verify(repository).findById(solicitationId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldThrowWhenProjectIsNotWritable() {
        UUID solicitationId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        ProjectSolicitation solicitation = mock(ProjectSolicitation.class);
        Project project = mock(Project.class);
        RuntimeException exception = new RuntimeException("Project not writable");

        when(repository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);

        doThrow(exception)
                .when(projectWritableProvider)
                .ensureWritable(projectId);

        assertThatThrownBy(() -> service.execute(solicitationId, reviewerId))
                .isSameAs(exception);

        verify(repository).findById(solicitationId);
        verify(projectWritableProvider).ensureWritable(projectId);

        verifyNoInteractions(
                solicitationValidator,
                membershipFinder,
                projectPermissionChecker,
                addProjectContributorService,
                userReferenceProvider,
                mapper
        );

        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldValidateSolicitationBeforeCheckingPermission() {
        UUID solicitationId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        ProjectSolicitation solicitation = mock(ProjectSolicitation.class);
        Project project = mock(Project.class);

        when(repository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);

        doThrow(new ProjectSolicitationNotPendingException(solicitationId))
                .when(solicitationValidator)
                .checkStatusIsPending(solicitation);

        assertThatThrownBy(() -> service.execute(solicitationId, reviewerId))
                .isInstanceOf(ProjectSolicitationNotPendingException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitationValidator).checkStatusIsPending(solicitation);

        verifyNoInteractions(
                membershipFinder,
                projectPermissionChecker,
                addProjectContributorService,
                userReferenceProvider,
                mapper
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowForbiddenWhenReviewerMembershipIsNotFound() {
        UUID solicitationId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        ProjectSolicitation solicitation = mock(ProjectSolicitation.class);
        Project project = mock(Project.class);

        when(repository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(membershipFinder.findOrNull(reviewerId, projectId))
                .thenReturn(null);

        doThrow(new ForbiddenAccessException())
                .when(projectPermissionChecker)
                .checkCanReviewJoinSolicitation(null);

        assertThatThrownBy(() -> service.execute(solicitationId, reviewerId))
                .isInstanceOf(ForbiddenAccessException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitationValidator).checkStatusIsPending(solicitation);
        verify(membershipFinder).findOrNull(reviewerId, projectId);
        verify(projectPermissionChecker).checkCanReviewJoinSolicitation(null);

        verifyNoInteractions(
                userReferenceProvider,
                addProjectContributorService,
                mapper
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldCheckPermissionBeforeAcceptingSolicitation() {
        UUID solicitationId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        ProjectSolicitation solicitation = mock(ProjectSolicitation.class);
        Project project = mock(Project.class);
        ProjectMembership membership = new ProjectMembership(
                UUID.randomUUID(),
                reviewerId,
                projectId,
                ProjectRole.CONTRIBUTOR
        );

        when(repository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(membershipFinder.findOrNull(reviewerId, projectId))
                .thenReturn(membership);

        doThrow(new ForbiddenAccessException())
                .when(projectPermissionChecker)
                .checkCanReviewJoinSolicitation(membership);

        assertThatThrownBy(() -> service.execute(solicitationId, reviewerId))
                .isInstanceOf(ForbiddenAccessException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitationValidator).checkStatusIsPending(solicitation);
        verify(membershipFinder).findOrNull(reviewerId, projectId);
        verify(projectPermissionChecker)
                .checkCanReviewJoinSolicitation(membership);

        verifyNoInteractions(
                userReferenceProvider,
                addProjectContributorService,
                mapper
        );

        verify(repository, never()).save(any());
    }

    @Test
    void shouldAcceptSolicitationAndAddUserAsContributor() {
        UUID solicitationId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID projectMemberId = UUID.randomUUID();

        ProjectSolicitation solicitation = mock(ProjectSolicitation.class);
        Project project = mock(Project.class);
        ProjectMembership membership = new ProjectMembership(
                UUID.randomUUID(),
                reviewerId,
                projectId,
                ProjectRole.ADMIN
        );
        User reviewer = mock(User.class);
        User user = mock(User.class);

        ProjectSolicitationAcceptedResponse response =
                mock(ProjectSolicitationAcceptedResponse.class);

        when(repository.findById(solicitationId))
                .thenReturn(Optional.of(solicitation));
        when(solicitation.getProject()).thenReturn(project);
        when(project.getId()).thenReturn(projectId);
        when(membershipFinder.findOrNull(reviewerId, projectId))
                .thenReturn(membership);
        when(userReferenceProvider.provide(reviewerId)).thenReturn(reviewer);

        when(repository.save(solicitation)).thenReturn(solicitation);
        when(solicitation.getUser()).thenReturn(user);
        when(solicitation.getReviewer()).thenReturn(reviewer);

        when(addProjectContributorService.execute(project, user, reviewer))
                .thenReturn(projectMemberId);
        when(mapper.toAcceptedResponse(solicitation, projectMemberId))
                .thenReturn(response);

        ProjectSolicitationAcceptedResponse result =
                service.execute(solicitationId, reviewerId);

        assertThat(result).isSameAs(response);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(solicitationValidator).checkStatusIsPending(solicitation);
        verify(membershipFinder).findOrNull(reviewerId, projectId);
        verify(projectPermissionChecker)
                .checkCanReviewJoinSolicitation(membership);
        verify(userReferenceProvider).provide(reviewerId);

        verify(solicitation).accept(reviewer);

        verify(repository).save(solicitation);
        verify(addProjectContributorService)
                .execute(project, user, reviewer);

        verify(mapper).toAcceptedResponse(solicitation, projectMemberId);

        verifyNoMoreInteractions(repository);
    }
}
