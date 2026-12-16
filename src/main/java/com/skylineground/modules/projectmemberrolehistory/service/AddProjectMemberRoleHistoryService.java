package com.skylineground.modules.projectmemberrolehistory.service;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmemberrolehistory.persistence.ProjectMemberRoleHistory;
import com.skylineground.modules.projectmemberrolehistory.persistence.ProjectMemberRoleHistoryRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AddProjectMemberRoleHistoryService {

    private final ProjectMemberRoleHistoryRepository repository;
    private final UuidGenerator uuidGenerator;

    @Transactional(propagation = Propagation.MANDATORY)
    public void execute(ProjectMember member, ProjectRole newRole, ProjectMember assigner) {
        ProjectMemberRoleHistory historyEntry = ProjectMemberRoleHistory.builder()
                .id(uuidGenerator.generate())
                .projectMember(member)
                .role(newRole)
                .assigner(assigner)
                .build();

        repository.save(historyEntry);
    }
}
