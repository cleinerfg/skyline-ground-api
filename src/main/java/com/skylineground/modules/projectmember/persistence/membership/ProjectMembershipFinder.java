package com.skylineground.modules.projectmember.persistence.membership;

import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectMembershipFinder {

    private final ProjectMemberRepository repository;

    public Optional<ProjectMembership> find(UUID userId, UUID projectId) {
        return repository.findMembershipByUserIdAndProjectId(userId, projectId);
    }

    public ProjectMembership findOrNull(UUID userId, UUID projectId) {
        return find(userId, projectId).orElse(null);
    }
}
