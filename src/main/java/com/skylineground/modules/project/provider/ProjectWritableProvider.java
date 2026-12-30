package com.skylineground.modules.project.provider;

import com.skylineground.modules.project.exception.ProjectNotActiveException;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectRepository;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectWritableProvider {

    private final ProjectRepository projectRepository;

    public void ensureWritable(UUID id) {
        boolean active = projectRepository.isActiveById(id)
                .orElseThrow(() -> AppException.resourceNotFound("Project", id));

        if (!active) {
            throw new ProjectNotActiveException(id);
        }
    }

    public Project loadWritable(UUID id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> AppException.resourceNotFound("Project", id));

        if (!project.isActive()) {
            throw new ProjectNotActiveException(id);
        }
        return project;
    }

    public Project loadWritableReference(UUID id) {
        ensureWritable(id);
        return projectRepository.getReferenceById(id);
    }
}
