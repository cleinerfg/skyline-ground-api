package com.skylineground.modules.project.persistence;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectReferenceProviderTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectReferenceProvider provider;

    @Test
    void shouldProvideProjectReference() {
        var id = UUID.randomUUID();
        var project = new Project();

        when(entityManager.getReference(Project.class, id)).thenReturn(project);

        var result = provider.provide(id);

        assertThat(result).isSameAs(project);
        verify(entityManager).getReference(Project.class, id);
        verifyNoInteractions(projectRepository);
    }

    @Test
    void shouldProvideReferenceWhenProjectExists() {
        var id = UUID.randomUUID();
        var project = new Project();

        when(projectRepository.existsById(id)).thenReturn(true);
        when(entityManager.getReference(Project.class, id)).thenReturn(project);

        var result = provider.provideOrThrow(id);

        assertThat(result).isSameAs(project);
        verify(projectRepository).existsById(id);
        verify(entityManager).getReference(Project.class, id);
    }

    @Test
    void shouldThrowResourceNotFoundWhenProjectDoesNotExist() {
        var id = UUID.randomUUID();

        when(projectRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> provider.provideOrThrow(id))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verifyNoInteractions(entityManager);
    }
}
