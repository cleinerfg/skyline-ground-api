
package com.skylineground.modules.projectsolicitation.service;

import com.skylineground.modules.projectmember.security.ProjectPermissionChecker;
import com.skylineground.modules.projectsolicitation.ProjectSolicitationMapper;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitation;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import com.skylineground.shared.pagination.PageResponse;
import com.skylineground.shared.pagination.PageResponseMapper;
import com.skylineground.shared.security.exception.ForbiddenAccessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListProjectSolicitationsServiceTest {

    @Mock
    private ProjectSolicitationRepository repository;

    @Mock
    private ProjectPermissionChecker projectPermissionChecker;

    @Mock
    private ProjectSolicitationMapper solicitationMapper;

    private ListProjectSolicitationsService service;

    @BeforeEach
    void setUp() {
        service = new ListProjectSolicitationsService(
                repository,
                projectPermissionChecker,
                solicitationMapper,
                new PageResponseMapper()
        );
    }

    @Test
    void shouldCheckPermissionBeforeListingSolicitations() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        PageRequest pageable = PageRequest.of(0, 10);

        doThrow(new ForbiddenAccessException())
                .when(projectPermissionChecker)
                .checkCanListSolicitations(projectId, userId);

        assertThatThrownBy(() -> service.execute(projectId, userId, pageable))
                .isInstanceOf(ForbiddenAccessException.class);

        verify(projectPermissionChecker)
                .checkCanListSolicitations(projectId, userId);

        verifyNoInteractions(repository, solicitationMapper);
    }

    @Test
    void shouldListProjectSolicitations() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        PageRequest pageable = PageRequest.of(0, 10);

        ProjectSolicitation solicitation = mock(ProjectSolicitation.class);

        ProjectSolicitationDetailsResponse detailsResponse =
                mock(ProjectSolicitationDetailsResponse.class);

        Page<ProjectSolicitation> page = new PageImpl<>(
                List.of(solicitation),
                pageable,
                1
        );

        when(repository.findAllByProjectId(projectId, pageable))
                .thenReturn(page);

        when(solicitationMapper.toDetailsResponse(solicitation))
                .thenReturn(detailsResponse);

        PageResponse<ProjectSolicitationDetailsResponse> result =
                service.execute(projectId, userId, pageable);

        assertThat(result.content()).containsExactly(detailsResponse);
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();

        InOrder inOrder = inOrder(
                projectPermissionChecker,
                repository,
                solicitationMapper
        );

        inOrder.verify(projectPermissionChecker)
                .checkCanListSolicitations(projectId, userId);

        inOrder.verify(repository)
                .findAllByProjectId(projectId, pageable);

        inOrder.verify(solicitationMapper)
                .toDetailsResponse(solicitation);
    }

    @Test
    void shouldReturnEmptyPageWhenProjectHasNoSolicitations() {
        UUID projectId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        PageRequest pageable = PageRequest.of(0, 10);

        Page<ProjectSolicitation> page = Page.empty(pageable);

        when(repository.findAllByProjectId(projectId, pageable))
                .thenReturn(page);

        PageResponse<ProjectSolicitationDetailsResponse> result =
                service.execute(projectId, userId, pageable);

        assertThat(result.content()).isEmpty();
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isZero();
        assertThat(result.totalPages()).isZero();
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();

        verify(projectPermissionChecker)
                .checkCanListSolicitations(projectId, userId);

        verify(repository).findAllByProjectId(projectId, pageable);

        verifyNoInteractions(solicitationMapper);
    }
}
