package com.skylineground.modules.project.persistence;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectReferenceProvider {

    private final EntityManager entityManager;

    public Project provide(UUID id) {
        return entityManager.getReference(Project.class, id);
    }
}
