package com.skylineground.modules.project.provider;

import com.skylineground.modules.project.exception.ProjectNotActiveException;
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
        when(projectRepository.isActiveById(id)).thenReturn(Optional.of(true));

        provider.ensureWritable(id);

        verify(projectRepository).isActiveById(id);
    }

    @Test
    void ensureWritable_throwsNotFoundWhenProjectDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isActiveById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.ensureWritable(id))
                .isInstanceOf(AppException.class);
    }

    @Test
    void ensureWritable_throwsProjectNotActiveWhenProjectIsNotActive() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isActiveById(id)).thenReturn(Optional.of(false));

        assertThatThrownBy(() -> provider.ensureWritable(id))
                .isInstanceOf(ProjectNotActiveException.class);
    }

    @Test
    void loadWritable_returnsProjectWhenActive() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        when(project.isActive()).thenReturn(true);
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
    void loadWritable_throwsProjectNotActiveWhenProjectIsNotActive() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        when(project.isActive()).thenReturn(false);
        when(projectRepository.findById(id)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> provider.loadWritable(id))
                .isInstanceOf(ProjectNotActiveException.class);
    }

    @Test
    void loadWritableReference_returnsProxyWhenProjectIsActive() {
        UUID id = UUID.randomUUID();
        Project proxy = mock(Project.class);
        when(projectRepository.isActiveById(id)).thenReturn(Optional.of(true));
        when(projectRepository.getReferenceById(id)).thenReturn(proxy);

        Project result = provider.loadWritableReference(id);

        assertThat(result).isSameAs(proxy);
        verify(projectRepository).isActiveById(id);
        verify(projectRepository).getReferenceById(id);
    }

    @Test
    void loadWritableReference_throwsNotFoundWhenProjectDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isActiveById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.loadWritableReference(id))
                .isInstanceOf(AppException.class);

        verify(projectRepository, never()).getReferenceById(id);
    }

    @Test
    void loadWritableReference_throwsProjectNotActiveWhenProjectIsNotActive() {
        UUID id = UUID.randomUUID();
        when(projectRepository.isActiveById(id)).thenReturn(Optional.of(false));

        assertThatThrownBy(() -> provider.loadWritableReference(id))
                .isInstanceOf(ProjectNotActiveException.class);

        verify(projectRepository, never()).getReferenceById(id);
    }
}
