package com.skylineground.modules.projectmember.persistence.membership;

import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.shared.exception.AppException;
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

    public ProjectMembership findOrThrow(UUID userId, UUID projectId) {
        return find(userId, projectId)
                .orElseThrow(() -> AppException.resourceNotFound(
                        "Project Member", "User Id", userId, "Project Id", projectId));
    }
}
