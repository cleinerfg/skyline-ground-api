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
    void ensureWritable_succeedsWhenProjectIsActive() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isFinishedById(id)).thenReturn(Optional.of(false));

        provider.ensureWritable(id);

        verify(projectRepository).isFinishedById(id);
    }

    @Test
    void ensureWritable_throwsNotFoundWhenProjectDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isFinishedById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.ensureWritable(id))
                .isInstanceOf(AppException.class);
    }

    @Test
    void ensureWritable_throwsProjectFinishedWhenProjectIsFinished() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isFinishedById(id)).thenReturn(Optional.of(true));

        assertThatThrownBy(() -> provider.ensureWritable(id))
                .isInstanceOf(ProjectFinishedException.class);
    }

    @Test
    void loadWritable_returnsProjectWhenActive() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        when(project.isFinished()).thenReturn(false);
        when(projectRepository.findById(id)).thenReturn(Optional.of(project));

        Project result = provider.loadWritable(id);

        assertThat(result).isSameAs(project);
        verify(projectRepository).findById(id);
    }

    @Test
    void loadWritable_throwsNotFoundWhenProjectDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(projectRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.loadWritable(id))
                .isInstanceOf(AppException.class);
    }

    @Test
    void loadWritable_throwsProjectFinishedWhenProjectIsFinished() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        when(project.isFinished()).thenReturn(true);
        when(projectRepository.findById(id)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> provider.loadWritable(id))
                .isInstanceOf(ProjectFinishedException.class);
    }

    @Test
    void loadWritableReference_returnsProxyWhenProjectIsActive() {
        UUID id = UUID.randomUUID();
        Project proxy = mock(Project.class);
        when(projectRepository.isFinishedById(id)).thenReturn(Optional.of(false));
        when(projectRepository.getReferenceById(id)).thenReturn(proxy);

        Project result = provider.loadWritableReference(id);

        assertThat(result).isSameAs(proxy);
        verify(projectRepository).isFinishedById(id);
        verify(projectRepository).getReferenceById(id);
    }

    @Test
    void loadWritableReference_throwsNotFoundWhenProjectDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isFinishedById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.loadWritableReference(id))
                .isInstanceOf(AppException.class);

        verify(projectRepository, never()).getReferenceById(id);
    }

    @Test
    void loadWritableReference_throwsProjectFinishedWhenProjectIsFinished() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isFinishedById(id)).thenReturn(Optional.of(true));

        assertThatThrownBy(() -> provider.loadWritableReference(id))
                .isInstanceOf(ProjectFinishedException.class);

        verify(projectRepository, never()).getReferenceById(id);
    }
}
