package com.skylineground.modules.projectmember.service;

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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferProjectOwnershipService {

    private final ProjectMemberRepository repository;
    private final ProjectMembershipFinder membershipFinder;
    private final ProjectPermissionChecker permissionChecker;
    private final ProjectWritableProvider projectWritableProvider;
    private final ProjectMemberReferenceProvider projectMemberReferenceProvider;
    private final AddProjectMemberRoleHistoryService addProjectMemberRoleHistoryService;
    private final ProjectMemberMapper mapper;

    @Transactional
    public ProjectMemberResponse execute(UUID newOwnerMemberId, UUID currentOwnerUserId) {
        ProjectMember newOwner = repository.findById(newOwnerMemberId)
                .orElseThrow(() -> AppException.resourceNotFound("Project Member", newOwnerMemberId));

        UUID projectId = newOwner.getProject().getId();
        projectWritableProvider.ensureWritable(projectId);
        ProjectMembership ownerMembership = membershipFinder.findOrNull(currentOwnerUserId, projectId);
        permissionChecker.checkCanChangeMemberRole(ownerMembership);

        checkNotTransferringToSelf(newOwner, ownerMembership);

        ProjectMember currentOwner = projectMemberReferenceProvider.provide(ownerMembership.memberId());
        changeRole(currentOwner, ProjectRole.ADMIN, currentOwner);
        repository.flush();

        ProjectMember savedNewOwner = changeRole(newOwner, ProjectRole.OWNER, currentOwner);

        return mapper.toResponse(savedNewOwner);
    }

    private void checkNotTransferringToSelf(ProjectMember newOwner, ProjectMembership ownerMembership) {
        if (ownerMembership.memberId().equals(newOwner.getId())) {
            throw new OwnerCannotChangeOwnRoleException();
        }
    }

    private ProjectMember changeRole(ProjectMember member, ProjectRole newRole, ProjectMember assigner) {
        member.setRole(newRole);
        ProjectMember savedMember = repository.save(member);
        addProjectMemberRoleHistoryService.execute(member, newRole, assigner);
        return savedMember;
    }
}
