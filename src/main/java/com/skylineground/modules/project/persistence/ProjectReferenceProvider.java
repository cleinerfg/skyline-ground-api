package com.skylineground.modules.project.persistence;

import com.skylineground.shared.exception.AppException;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectReferenceProvider {

    private final EntityManager entityManager;
    private final ProjectRepository projectRepository;

    public Project provide(UUID id) {
        return entityManager.getReference(Project.class, id);
    }

    public Project provideOrThrow(UUID id) {
        if (!projectRepository.existsById(id)) {
            throw AppException.resourceNotFound("Project", id);
        }
        return provide(id);
    }
}
