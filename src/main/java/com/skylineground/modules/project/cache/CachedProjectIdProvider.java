package com.skylineground.modules.project.cache;


import com.skylineground.modules.project.persistence.ProjectRepository;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CachedProjectIdProvider {

    private final ProjectRepository repository;

    @Cacheable(value = ProjectCacheNames.PROJECT_INTERNAL_ID, key = "#externalId")
    public Long byExternalId(UUID externalId) {
        return repository.findIdByExternalId(externalId)
                .orElseThrow(() -> AppException.resourceNotFound("Project", externalId)
                );
    }
}
