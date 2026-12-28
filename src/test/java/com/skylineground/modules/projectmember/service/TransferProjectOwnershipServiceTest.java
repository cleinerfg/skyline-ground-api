package com.skylineground.modules.projectmember.service;

import com.skylineground.modules.project.exception.ProjectFinishedException;
import com.skylineground.modules.project.provider.ProjectWritableProvider;
import com.skylineground.modules.projectmember.ProjectMemberMapper;
import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.dto.ProjectMemberResponse;
import com.skylineground.modules.projectmember.exception.OwnerCannotChangeOwnRoleException;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmember.persistence.ProjectMemberReferenceProvider;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembershipFinder;
import com.skylineground.modules.projectmember.security.ProjectPermissionChecker;
import com.skylineground.modules.projectmemberrolehistory.service.AddProjectMemberRoleHistoryService;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferProjectOwnershipServiceTest {

    @Mock
    private ProjectMemberRepository repository;
    @Mock
    private ProjectMembershipFinder membershipFinder;
    @Mock
    private ProjectPermissionChecker permissionChecker;
    @Mock
    private ProjectWritableProvider projectWritableProvider;
    @Mock
    private ProjectMemberReferenceProvider projectMemberReferenceProvider;
    @Mock
    private AddProjectMemberRoleHistoryService addProjectMemberRoleHistoryService;
    @Mock
    private ProjectMemberMapper mapper;

    @InjectMocks
    private TransferProjectOwnershipService service;

    private final UUID newOwnerMemberId = UUID.randomUUID();
    private final UUID currentOwnerUserId = UUID.randomUUID();
    private final UUID currentOwnerMemberId = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();

    @Test
    void shouldThrowWhenNewOwnerIsNotFound() {
        when(repository.findById(newOwnerMemberId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(newOwnerMemberId, currentOwnerUserId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verifyNoInteractions(
                projectWritableProvider,
                membershipFinder,
                permissionChecker,
                projectMemberReferenceProvider,
                addProjectMemberRoleHistoryService,
                mapper
        );
        verifyNoMoreInteractions(repository);
    }

    @Test
    void shouldThrowWhenProjectIsFinished() {
        givenExistingNewOwner();
        ProjectFinishedException finishedException = new ProjectFinishedException(projectId);
        doThrow(finishedException).when(projectWritableProvider).ensureWritable(projectId);

        assertThatThrownBy(() -> service.execute(newOwnerMemberId, currentOwnerUserId))
                .isSameAs(finishedException);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNoInteractions(
                membershipFinder,
                permissionChecker,
                projectMemberReferenceProvider,
                addProjectMemberRoleHistoryService,
                mapper
        );
        verifyNothingChanged();
    }

    @Test
    void shouldThrowForbiddenWhenAssignerIsNotProjectMember() {
        givenExistingNewOwner();
        when(membershipFinder.findOrNull(currentOwnerUserId, projectId)).thenReturn(null);

        RuntimeException denied = new ForbiddenAccessException();
        doThrow(denied).when(permissionChecker).checkCanChangeMemberRole(null);

        assertThatThrownBy(() -> service.execute(newOwnerMemberId, currentOwnerUserId))
                .isSameAs(denied);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(permissionChecker).checkCanChangeMemberRole(null);
        verifyNothingChanged();
    }

    @Test
    void shouldNotTransferWhenAssignerHasNoPermission() {
        givenExistingNewOwner();
        ProjectMembership membership = givenAssignerMembership();

        RuntimeException denied = new ForbiddenAccessException();
        doThrow(denied).when(permissionChecker).checkCanChangeMemberRole(membership);

        assertThatThrownBy(() -> service.execute(newOwnerMemberId, currentOwnerUserId))
                .isSameAs(denied);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNothingChanged();
    }

    @Test
    void shouldNotAllowOwnerToTransferOwnershipToSelf() {
        ProjectMember newOwner = givenExistingNewOwner();
        ProjectMembership membership = givenAssignerMembership();
        when(newOwner.getId()).thenReturn(newOwnerMemberId);
        when(membership.memberId()).thenReturn(newOwnerMemberId);

        assertThatThrownBy(() -> service.execute(newOwnerMemberId, currentOwnerUserId))
                .isInstanceOf(OwnerCannotChangeOwnRoleException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNothingChanged();
    }

    @Test
    void shouldTransferOwnershipAndAddHistorySuccessfully() {
        ProjectMember newOwner = givenExistingNewOwner();
        ProjectMembership membership = givenAssignerMembership();
        when(newOwner.getId()).thenReturn(newOwnerMemberId);
        when(membership.memberId()).thenReturn(currentOwnerMemberId);

        ProjectMember currentOwner = mock(ProjectMember.class);
        ProjectMemberResponse response = mock(ProjectMemberResponse.class);
        when(projectMemberReferenceProvider.provide(currentOwnerMemberId)).thenReturn(currentOwner);
        when(repository.save(currentOwner)).thenReturn(currentOwner);
        when(repository.save(newOwner)).thenReturn(newOwner);
        when(mapper.toResponse(newOwner)).thenReturn(response);

        ProjectMemberResponse result = service.execute(newOwnerMemberId, currentOwnerUserId);

        assertThat(result).isSameAs(response);
        verify(projectWritableProvider).ensureWritable(projectId);
        verify(permissionChecker).checkCanChangeMemberRole(membership);

        InOrder order = inOrder(currentOwner, newOwner, repository, addProjectMemberRoleHistoryService);
        order.verify(currentOwner).setRole(ProjectRole.ADMIN);
        order.verify(repository).save(currentOwner);
        order.verify(addProjectMemberRoleHistoryService)
                .execute(currentOwner, ProjectRole.ADMIN, currentOwner);
        order.verify(repository).flush();
        order.verify(newOwner).setRole(ProjectRole.OWNER);
        order.verify(repository).save(newOwner);
        order.verify(addProjectMemberRoleHistoryService)
                .execute(newOwner, ProjectRole.OWNER, currentOwner);
    }

    private ProjectMember givenExistingNewOwner() {
        ProjectMember newOwner = mock(ProjectMember.class, RETURNS_DEEP_STUBS);
        when(newOwner.getProject().getId()).thenReturn(projectId);
        when(repository.findById(newOwnerMemberId)).thenReturn(Optional.of(newOwner));
        return newOwner;
    }

    private ProjectMembership givenAssignerMembership() {
        ProjectMembership membership = mock(ProjectMembership.class);
        when(membershipFinder.findOrNull(currentOwnerUserId, projectId)).thenReturn(membership);
        return membership;
    }

    private void verifyNothingChanged() {
        verify(repository).findById(newOwnerMemberId);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(projectMemberReferenceProvider, addProjectMemberRoleHistoryService, mapper);
    }
}
