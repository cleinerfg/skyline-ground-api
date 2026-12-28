package com.skylineground.modules.project.provider;

import com.skylineground.modules.project.exception.ProjectFinishedException;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectRepository;
import com.skylineground.shared.exception.AppException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectWritableProviderTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectWritableProvider provider;

    @Test
    void loadWritable_returnsProjectWhenActive() {
        UUID projectId = UUID.randomUUID();
        Project project = mock(Project.class);
        when(project.isFinished()).thenReturn(false);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        Project result = provider.loadWritable(projectId);

        assertThat(result).isSameAs(project);
        verify(projectRepository).findById(projectId);
    }

    @Test
    void loadWritable_throwsNotFoundWhenProjectDoesNotExist() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.loadWritable(projectId))
                .isInstanceOf(AppException.class);
    }

    @Test
    void loadWritable_throwsProjectFinishedWhenProjectIsFinished() {
        UUID projectId = UUID.randomUUID();
        Project project = mock(Project.class);
        when(project.isFinished()).thenReturn(true);
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> provider.loadWritable(projectId))
                .isInstanceOf(ProjectFinishedException.class);
    }

    @Test
    void loadWritableReference_returnsProxyWhenProjectIsActive() {
        UUID projectId = UUID.randomUUID();
        Project proxy = mock(Project.class);
        when(projectRepository.isFinishedById(projectId)).thenReturn(Optional.of(false));
        when(projectRepository.getReferenceById(projectId)).thenReturn(proxy);

        Project result = provider.loadWritableReference(projectId);

        assertThat(result).isSameAs(proxy);
        verify(projectRepository).isFinishedById(projectId);
        verify(projectRepository).getReferenceById(projectId);
    }

    @Test
    void loadWritableReference_throwsNotFoundWhenProjectDoesNotExist() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.isFinishedById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.loadWritableReference(projectId))
                .isInstanceOf(AppException.class);

        verify(projectRepository, never()).getReferenceById(projectId);
    }

    @Test
    void loadWritableReference_throwsProjectFinishedWhenProjectIsFinished() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.isFinishedById(projectId)).thenReturn(Optional.of(true));

        assertThatThrownBy(() -> provider.loadWritableReference(projectId))
                .isInstanceOf(ProjectFinishedException.class);

        verify(projectRepository, never()).getReferenceById(projectId);
    }
}
