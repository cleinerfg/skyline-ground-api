package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.UserMapper;
import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.exception.EmailAlreadyExistsException;
import com.skylineground.modules.identity.user.exception.SameEmailException;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateUserEmailService {

    private final UserRepository repository;
    private final UserMapper mapper;

    @Transactional
    public UserResponse execute(UUID userId, String email) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);

        User user = repository.findById(userId)
                .orElseThrow(() -> AppException.resourceNotFound("User", userId));

        if (user.getEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new SameEmailException(normalizedEmail);
        }

        if (repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        user.setEmail(normalizedEmail);

        return mapper.toResponse(repository.save(user));
    }
}
