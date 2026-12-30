package com.skylineground.modules.projectmember.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddProjectContributorService {

    private final ProjectMemberRepository repository;
    private final UuidGenerator uuidGenerator;

    @Transactional(propagation = Propagation.MANDATORY)
    public UUID execute(Project project, User user, User adder) {
        ProjectMember contributor = ProjectMember.createContributor(
                uuidGenerator.generate(),
                project,
                user,
                adder
        );
        return repository.save(contributor).getId();
    }
}
