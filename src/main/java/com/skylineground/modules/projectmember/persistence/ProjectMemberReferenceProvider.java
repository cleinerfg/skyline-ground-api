package com.skylineground.modules.projectmember.persistence;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectMemberReferenceProvider {

    private final EntityManager entityManager;

    public ProjectMember provide(UUID id) {
        return entityManager.getReference(ProjectMember.class, id);
    }
}
