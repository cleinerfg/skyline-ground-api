
package com.skylineground.modules.project.persistence;

import com.skylineground.modules.project.cache.CachedProjectIdProvider;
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
    private CachedProjectIdProvider cachedProjectIdProvider;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ProjectReferenceProvider provider;

    @Test
    void shouldReturnProjectReferenceWhenProjectExists() {
        UUID externalId = UUID.randomUUID();
        Long projectId = 1L;
        Project expectedProject = new Project();

        when(cachedProjectIdProvider.byExternalId(externalId))
                .thenReturn(projectId);

        when(entityManager.getReference(Project.class, projectId))
                .thenReturn(expectedProject);

        Project result = provider.provide(externalId);

        assertThat(result).isSameAs(expectedProject);

        verify(cachedProjectIdProvider).byExternalId(externalId);
        verify(entityManager).getReference(Project.class, projectId);
    }

    @Test
    void shouldNotReturnProjectReferenceWhenCacheFails() {
        UUID externalId = UUID.randomUUID();

        when(cachedProjectIdProvider.byExternalId(externalId))
                .thenThrow(new RuntimeException());

        assertThatThrownBy(() -> provider.provide(externalId))
                .isInstanceOf(RuntimeException.class);

        verifyNoInteractions(entityManager);
    }
}
