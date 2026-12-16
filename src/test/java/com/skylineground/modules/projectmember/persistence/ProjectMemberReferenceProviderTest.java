package com.skylineground.modules.projectmember.persistence;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectMemberReferenceProviderTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private ProjectMember projectMember;

    @InjectMocks
    private ProjectMemberReferenceProvider provider;

    @Test
    void provide_shouldReturnReferenceFromEntityManager() {
        UUID id = UUID.randomUUID();
        when(entityManager.getReference(ProjectMember.class, id)).thenReturn(projectMember);

        ProjectMember result = provider.provide(id);

        assertThat(result).isSameAs(projectMember);
        verify(entityManager).getReference(ProjectMember.class, id);
        verifyNoMoreInteractions(entityManager);
    }
}
