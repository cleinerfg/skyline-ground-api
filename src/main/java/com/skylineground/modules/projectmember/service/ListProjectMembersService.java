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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListProjectMembersService {

    private final ProjectMemberRepository repository;
    private final ProjectMembershipFinder membershipFinder;
    private final ProjectPermissionChecker projectPermissionChecker;
    private final ProjectMemberMapper memberMapper;
    private final PageResponseMapper pageResponseMapper;

    @Transactional(readOnly = true)
    public PageResponse<ProjectMemberResponse> execute(
            UUID projectId,
            UUID userId,
            Pageable pageable
    ) {
        ProjectMembership membership = membershipFinder.findOrNull(userId, projectId);
        projectPermissionChecker.checkCanAccess(membership);

        Page<ProjectMember> page =
                repository.findAllByProjectId(projectId, pageable);

        return pageResponseMapper.toResponse(
                page,
                memberMapper::toResponse
        );
    }
}
