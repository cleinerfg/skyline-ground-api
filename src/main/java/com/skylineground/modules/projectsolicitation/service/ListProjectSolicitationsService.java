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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListProjectSolicitationsService {

    private final ProjectSolicitationRepository repository;
    private final ProjectMembershipFinder membershipFinder;
    private final ProjectPermissionChecker projectPermissionChecker;
    private final ProjectSolicitationMapper solicitationMapper;
    private final PageResponseMapper pageResponseMapper;

    @Transactional(readOnly = true)
    public PageResponse<ProjectSolicitationDetailsResponse> execute(
            UUID projectId,
            UUID userId,
            Pageable pageable
    ) {
        ProjectMembership membership = membershipFinder.findOrThrow(userId, projectId);
        projectPermissionChecker.checkCanListSolicitations(membership);

        Page<ProjectSolicitation> page =
                repository.findAllByProjectId(projectId, pageable);

        return pageResponseMapper.toResponse(
                page,
                solicitationMapper::toDetailsResponse
        );
    }
}
