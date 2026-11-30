package com.skylineground.modules.project.persistence;

import com.skylineground.modules.project.cache.CachedProjectIdProvider;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectReferenceProvider {

    private final CachedProjectIdProvider cachedProjectIdProvider;
    private final EntityManager entityManager;

    public Project provide(UUID externalId) {
        Long id = cachedProjectIdProvider.byExternalId(externalId);
        return entityManager.getReference(Project.class, id);
    }
}
