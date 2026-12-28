package com.skylineground.modules.projectmember.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangeProjectMemberRoleService {

    private final ProjectMemberRepository repository;
    private final ProjectMembershipFinder membershipFinder;
    private final ProjectPermissionChecker permissionChecker;
    private final ProjectWritableProvider projectWritableProvider;
    private final ProjectMemberReferenceProvider projectMemberReferenceProvider;
    private final AddProjectMemberRoleHistoryService addProjectMemberRoleHistoryService;
    private final ProjectMemberMapper mapper;

    @Transactional
    public ProjectMemberResponse execute(UUID memberId, AssignableRole newRole, UUID assignerId) {
        ProjectMember member = repository.findById(memberId)
                .orElseThrow(() -> AppException.resourceNotFound("Project Member", memberId));

        UUID projectId = member.getProject().getId();
        projectWritableProvider.ensureWritable(projectId);
        ProjectMembership ownerMembership = membershipFinder.findOrNull(assignerId, projectId);
        permissionChecker.checkCanChangeMemberRole(ownerMembership);

        ProjectRole role = newRole.toProjectRole();
        checkNotChangingOwnRole(member, ownerMembership);
        checkUpdateWithSameRole(member, role);

        member.setRole(role);
        ProjectMember savedMember = repository.save(member);

        ProjectMember owner = projectMemberReferenceProvider.provide(ownerMembership.memberId());
        addProjectMemberRoleHistoryService.execute(member, role, owner);

        return mapper.toResponse(savedMember);
    }

    private void checkNotChangingOwnRole(ProjectMember member, ProjectMembership ownerMembership) {
        if (ownerMembership.memberId().equals(member.getId())) {
            throw new OwnerCannotChangeOwnRoleException();
        }
    }

    private void checkUpdateWithSameRole(ProjectMember member, ProjectRole newRole) {
        if (member.getRole() == newRole) {
            throw new ProjectMemberAlreadyHasRoleException(newRole);
        }
    }
}
