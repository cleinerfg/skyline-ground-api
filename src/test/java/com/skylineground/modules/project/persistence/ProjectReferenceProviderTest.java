package com.skylineground.modules.project.persistence;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectReferenceProviderTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private ProjectReferenceProvider provider;

    @Test
    void shouldProvideProjectReference() {
        var id = UUID.randomUUID();
        var project = new Project();

        when(entityManager.getReference(Project.class, id))
                .thenReturn(project);

        var result = provider.provide(id);

        assertThat(result).isSameAs(project);
        verify(entityManager).getReference(Project.class, id);
    }
}
