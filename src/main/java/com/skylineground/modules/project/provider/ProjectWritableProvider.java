package com.skylineground.modules.project.provider;

import com.skylineground.modules.project.exception.ProjectFinishedException;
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
        boolean finished = projectRepository.isFinishedById(id)
                .orElseThrow(() -> AppException.resourceNotFound("Project", id));

        if (finished) {
            throw new ProjectFinishedException(id);
        }
    }

    public Project loadWritable(UUID id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> AppException.resourceNotFound("Project", id));

        if (project.isFinished()) {
            throw new ProjectFinishedException(id);
        }
        return project;
    }

    public Project loadWritableReference(UUID id) {
        ensureWritable(id);
        return projectRepository.getReferenceById(id);
    }
}
