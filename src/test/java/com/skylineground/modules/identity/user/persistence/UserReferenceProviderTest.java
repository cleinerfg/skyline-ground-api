package com.skylineground.modules.identity.user.persistence;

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
class UserReferenceProviderTest {

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private UserReferenceProvider userReferenceProvider;

    @Test
    void shouldProvideUserReference() {
        var id = UUID.randomUUID();
        var user = mock(User.class);

        when(entityManager.getReference(User.class, id)).thenReturn(user);

        var result = userReferenceProvider.provide(id);

        assertThat(result).isSameAs(user);
        verify(entityManager).getReference(User.class, id);
    }
}
