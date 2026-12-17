package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.projectmember.persistence.membership.ProjectMembership;
import com.skylineground.modules.projectmember.persistence.membership.ProjectMembershipFinder;
import com.skylineground.modules.projectmember.security.ProjectPermissionChecker;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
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
class ListProjectSolicitationsServiceTest {

    private final UUID projectId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @Mock
    private ProjectSolicitationRepository repository;

    @Mock
    private ProjectMembershipFinder membershipFinder;

    @Mock
    private ProjectPermissionChecker projectPermissionChecker;

    @Mock
    private ProjectSolicitationMapper solicitationMapper;

    @Mock
    private PageResponseMapper pageResponseMapper;

    @Mock
    private Pageable pageable;

    @Mock
    private ProjectMembership membership;

    @Mock
    private ProjectSolicitation solicitation;

    @Mock
    private ProjectSolicitationDetailsResponse detailsResponse;

    @Mock
    private Page<ProjectSolicitation> page;

    @Mock
    private PageResponse<ProjectSolicitationDetailsResponse> expectedResponse;

    @Captor
    private ArgumentCaptor<Function<ProjectSolicitation, ProjectSolicitationDetailsResponse>> mapperCaptor;

    @InjectMocks
    private ListProjectSolicitationsService service;

    @Test
    void shouldThrowForbiddenWhenMembershipIsNotFound(@Mock ForbiddenAccessException exception) {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(null);

        doThrow(exception)
                .when(projectPermissionChecker)
                .checkCanListSolicitations(null);

        assertThatThrownBy(() -> service.execute(projectId, userId, pageable))
                .isSameAs(exception);

        InOrder inOrder = inOrder(membershipFinder, projectPermissionChecker);
        inOrder.verify(membershipFinder).findOrNull(userId, projectId);
        inOrder.verify(projectPermissionChecker).checkCanListSolicitations(null);
        verifyNoInteractions(repository, solicitationMapper, pageResponseMapper);
    }

    @Test
    void shouldCheckPermissionBeforeListingSolicitations(@Mock ForbiddenAccessException exception) {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(membership);

        doThrow(exception)
                .when(projectPermissionChecker)
                .checkCanListSolicitations(membership);

        assertThatThrownBy(() -> service.execute(projectId, userId, pageable))
                .isSameAs(exception);

        InOrder inOrder = inOrder(membershipFinder, projectPermissionChecker);
        inOrder.verify(membershipFinder).findOrNull(userId, projectId);
        inOrder.verify(projectPermissionChecker).checkCanListSolicitations(membership);

        verifyNoInteractions(repository, solicitationMapper, pageResponseMapper);
    }

    @Test
    void shouldListProjectSolicitations() {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(membership);
        when(repository.findAllByProjectId(projectId, pageable))
                .thenReturn(page);
        when(pageResponseMapper.toResponse(eq(page), mapperCaptor.capture()))
                .thenReturn(expectedResponse);
        when(solicitationMapper.toDetailsResponse(solicitation))
                .thenReturn(detailsResponse);

        PageResponse<ProjectSolicitationDetailsResponse> result =
                service.execute(projectId, userId, pageable);

        assertThat(result).isSameAs(expectedResponse);
        assertThat(mapperCaptor.getValue().apply(solicitation)).isSameAs(detailsResponse);

        InOrder inOrder = inOrder(
                membershipFinder,
                projectPermissionChecker,
                repository,
                pageResponseMapper
        );
        inOrder.verify(membershipFinder).findOrNull(userId, projectId);
        inOrder.verify(projectPermissionChecker).checkCanListSolicitations(membership);
        inOrder.verify(repository).findAllByProjectId(projectId, pageable);
        inOrder.verify(pageResponseMapper).toResponse(eq(page), any());
    }

    @Test
    void shouldReturnEmptyPageWhenProjectHasNoSolicitations() {
        when(membershipFinder.findOrNull(userId, projectId))
                .thenReturn(membership);
        when(repository.findAllByProjectId(projectId, pageable))
                .thenReturn(page);
        doReturn(expectedResponse)
                .when(pageResponseMapper)
                .toResponse(eq(page), any());

        PageResponse<ProjectSolicitationDetailsResponse> result =
                service.execute(projectId, userId, pageable);

        assertThat(result).isSameAs(expectedResponse);
        verifyNoInteractions(solicitationMapper);
    }
}
