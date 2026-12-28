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

    public Project loadWritable(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> AppException.resourceNotFound("Project", projectId));

        if (project.isFinished()) {
            throw new ProjectFinishedException(projectId);
        }
        return project;
    }

    public Project loadWritableReference(UUID projectId) {
        boolean finished = projectRepository.isFinishedById(projectId)
                .orElseThrow(() -> AppException.resourceNotFound("Project", projectId));

        if (finished) {
            throw new ProjectFinishedException(projectId);
        }

        return projectRepository.getReferenceById(projectId);
    }
}
