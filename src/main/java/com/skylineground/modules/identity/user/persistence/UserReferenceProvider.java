package com.skylineground.modules.identity.user.persistence;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserReferenceProvider {

    private final EntityManager entityManager;

    public User provide(UUID id) {
        return entityManager.getReference(User.class, id);
    }
}
