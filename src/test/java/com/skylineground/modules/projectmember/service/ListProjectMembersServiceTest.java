package com.skylineground.modules.projectmember.service;

import com.skylineground.modules.projectmember.ProjectMemberMapper;
import com.skylineground.modules.projectmember.dto.ProjectMemberResponse;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembershipFinder;
import com.skylineground.modules.projectmember.security.ProjectPermissionChecker;
import com.skylineground.shared.pagination.PageResponse;
import com.skylineground.shared.pagination.PageResponseMapper;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListProjectMembersServiceTest {

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @Mock
    private ProjectMemberRepository repository;

    @Mock
    private ProjectMembershipFinder membershipFinder;

    @Mock
    private ProjectPermissionChecker projectPermissionChecker;

    @Mock
    private ProjectMemberMapper memberMapper;

    @Mock
    private PageResponseMapper pageResponseMapper;

    @Mock
    private Pageable pageable;

    @Mock
    private ProjectMembership membership;

    @Mock
    private ProjectMember member;

    @Mock
    private ProjectMemberResponse memberResponse;

    @Mock
    private Page<ProjectMember> page;

    @Mock
    private PageResponse<ProjectMemberResponse> expectedResponse;

    @Captor
    private ArgumentCaptor<Function<ProjectMember, ProjectMemberResponse>> mapperCaptor;

    @InjectMocks
    private ListProjectMembersService service;

    @Test
    void shouldThrowForbiddenWhenMembershipIsNotFound(@Mock ForbiddenAccessException exception) {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(null);

        doThrow(exception)
                .when(projectPermissionChecker)
                .checkCanAccess(null);

        assertThatThrownBy(() -> service.execute(projectId, userId, pageable))
                .isSameAs(exception);

        InOrder inOrder = inOrder(membershipFinder, projectPermissionChecker);
        inOrder.verify(membershipFinder).findOrNull(userId, projectId);
        inOrder.verify(projectPermissionChecker).checkCanAccess(null);
        verifyNoInteractions(repository, memberMapper, pageResponseMapper);
    }

    @Test
    void shouldCheckPermissionBeforeListingMembers(@Mock ForbiddenAccessException exception) {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(membership);

        doThrow(exception)
                .when(projectPermissionChecker)
                .checkCanAccess(membership);

        assertThatThrownBy(() -> service.execute(projectId, userId, pageable))
                .isSameAs(exception);

        InOrder inOrder = inOrder(membershipFinder, projectPermissionChecker);
        inOrder.verify(membershipFinder).findOrNull(userId, projectId);
        inOrder.verify(projectPermissionChecker).checkCanAccess(membership);

        verifyNoInteractions(repository, memberMapper, pageResponseMapper);
    }

    @Test
    void shouldListProjectMembers() {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(membership);
        when(repository.findAllByProjectId(projectId, pageable))
                .thenReturn(page);
        when(pageResponseMapper.toResponse(eq(page), mapperCaptor.capture()))
                .thenReturn(expectedResponse);
        when(memberMapper.toResponse(member))
                .thenReturn(memberResponse);

        PageResponse<ProjectMemberResponse> result =
                service.execute(projectId, userId, pageable);

        assertThat(result).isSameAs(expectedResponse);
        assertThat(mapperCaptor.getValue().apply(member)).isSameAs(memberResponse);

        InOrder inOrder = inOrder(
                membershipFinder,
                projectPermissionChecker,
                repository,
                pageResponseMapper
        );
        inOrder.verify(membershipFinder).findOrNull(userId, projectId);
        inOrder.verify(projectPermissionChecker).checkCanAccess(membership);
        inOrder.verify(repository).findAllByProjectId(projectId, pageable);
        inOrder.verify(pageResponseMapper).toResponse(eq(page), any());
    }

    @Test
    void shouldReturnEmptyPageWhenProjectHasNoMembers() {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(membership);
        when(repository.findAllByProjectId(projectId, pageable))
                .thenReturn(page);
        doReturn(expectedResponse)
                .when(pageResponseMapper)
                .toResponse(eq(page), any());

        PageResponse<ProjectMemberResponse> result =
                service.execute(projectId, userId, pageable);

        assertThat(result).isSameAs(expectedResponse);
        verifyNoInteractions(memberMapper);
    }
}
