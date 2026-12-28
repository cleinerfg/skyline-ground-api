package com.skylineground.modules.projectmember.service;

import com.skylineground.modules.project.exception.ProjectFinishedException;
import com.skylineground.modules.project.provider.ProjectWritableProvider;
import com.skylineground.modules.projectmember.ProjectMemberMapper;
import com.skylineground.modules.projectmember.constant.AssignableRole;
import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.dto.ProjectMemberResponse;
import com.skylineground.modules.projectmember.exception.OwnerCannotChangeOwnRoleException;
import com.skylineground.modules.projectmember.exception.ProjectMemberAlreadyHasRoleException;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChangeProjectMemberRoleServiceTest {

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
    private ChangeProjectMemberRoleService service;

    private final UUID memberId = UUID.randomUUID();
    private final UUID assignerId = UUID.randomUUID();
    private final UUID assignerMemberId = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();

    @Test
    void shouldThrowWhenMemberIsNotFound() {
        when(repository.findById(memberId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(memberId, AssignableRole.ADMIN, assignerId))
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
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowWhenProjectIsFinished() {
        ProjectMember member = givenExistingMember();
        ProjectFinishedException finishedException = new ProjectFinishedException(projectId);
        doThrow(finishedException).when(projectWritableProvider).ensureWritable(projectId);

        assertThatThrownBy(() -> service.execute(memberId, AssignableRole.ADMIN, assignerId))
                .isSameAs(finishedException);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNoInteractions(
                membershipFinder,
                permissionChecker,
                projectMemberReferenceProvider,
                addProjectMemberRoleHistoryService,
                mapper
        );
        verify(member, never()).setRole(any());
        verify(repository, never()).save(any());
    }

    @Test
    void shouldThrowForbiddenWhenAssignerIsNotProjectMember() {
        ProjectMember member = givenExistingMember();
        when(membershipFinder.findOrNull(assignerId, projectId)).thenReturn(null);

        RuntimeException denied = new ForbiddenAccessException();
        doThrow(denied).when(permissionChecker).checkCanChangeMemberRole(null);

        assertThatThrownBy(() -> service.execute(memberId, AssignableRole.ADMIN, assignerId))
                .isSameAs(denied);

        verify(projectWritableProvider).ensureWritable(projectId);
        verify(permissionChecker).checkCanChangeMemberRole(null);
        verifyNothingChanged(member);
    }

    @Test
    void shouldNotChangeRoleWhenAssignerHasNoPermission() {
        ProjectMember member = givenExistingMember();
        ProjectMembership assigner = givenAssignerMembership();

        RuntimeException denied = new ForbiddenAccessException();
        doThrow(denied).when(permissionChecker).checkCanChangeMemberRole(assigner);

        assertThatThrownBy(() -> service.execute(memberId, AssignableRole.ADMIN, assignerId))
                .isSameAs(denied);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNothingChanged(member);
    }

    @ParameterizedTest
    @EnumSource(AssignableRole.class)
    void shouldChangeRoleAndAddHistorySuccessfully(AssignableRole requestedRole) {
        ProjectRole expectedRole = requestedRole.toProjectRole();
        ProjectRole currentRole = requestedRole == AssignableRole.ADMIN
                ? ProjectRole.CONTRIBUTOR
                : ProjectRole.ADMIN;

        ProjectMember member = givenExistingMember();
        ProjectMembership assigner = givenAssignerMembership();
        when(assigner.memberId()).thenReturn(assignerMemberId);
        when(member.getId()).thenReturn(memberId);
        when(member.getRole()).thenReturn(currentRole);

        ProjectMember owner = mock(ProjectMember.class);
        ProjectMemberResponse response = mock(ProjectMemberResponse.class);
        when(repository.save(member)).thenReturn(member);
        when(projectMemberReferenceProvider.provide(assignerMemberId)).thenReturn(owner);
        when(mapper.toResponse(member)).thenReturn(response);

        ProjectMemberResponse result = service.execute(memberId, requestedRole, assignerId);

        assertThat(result).isSameAs(response);
        verify(projectWritableProvider).ensureWritable(projectId);
        InOrder order = inOrder(member, repository);
        order.verify(member).setRole(expectedRole);
        order.verify(repository).save(member);
        verify(addProjectMemberRoleHistoryService).execute(member, expectedRole, owner);
    }

    @Test
    void shouldNotAllowOwnerToChangeOwnRole() {
        ProjectMember member = givenExistingMember();
        ProjectMembership assigner = givenAssignerMembership();
        when(member.getId()).thenReturn(memberId);
        when(assigner.memberId()).thenReturn(memberId);

        assertThatThrownBy(() -> service.execute(memberId, AssignableRole.ADMIN, assignerId))
                .isInstanceOf(OwnerCannotChangeOwnRoleException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNothingChanged(member);
    }

    @ParameterizedTest
    @EnumSource(AssignableRole.class)
    void shouldNotChangeRoleWhenMemberAlreadyHasIt(AssignableRole requestedRole) {
        ProjectMember member = givenExistingMember();
        ProjectMembership assigner = givenAssignerMembership();
        when(member.getId()).thenReturn(memberId);
        when(assigner.memberId()).thenReturn(assignerMemberId);
        when(member.getRole()).thenReturn(requestedRole.toProjectRole());

        assertThatThrownBy(() -> service.execute(memberId, requestedRole, assignerId))
                .isInstanceOf(ProjectMemberAlreadyHasRoleException.class);

        verify(projectWritableProvider).ensureWritable(projectId);
        verifyNothingChanged(member);
    }

    private ProjectMember givenExistingMember() {
        ProjectMember member = mock(ProjectMember.class, RETURNS_DEEP_STUBS);
        when(member.getProject().getId()).thenReturn(projectId);
        when(repository.findById(memberId)).thenReturn(Optional.of(member));
        return member;
    }

    private ProjectMembership givenAssignerMembership() {
        ProjectMembership membership = mock(ProjectMembership.class);
        when(membershipFinder.findOrNull(assignerId, projectId)).thenReturn(membership);
        return membership;
    }

    private void verifyNothingChanged(ProjectMember member) {
        verify(member, never()).setRole(any());
        verify(repository, never()).save(any());
        verifyNoInteractions(projectMemberReferenceProvider, addProjectMemberRoleHistoryService, mapper);
    }
}
