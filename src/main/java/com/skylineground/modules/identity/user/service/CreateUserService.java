package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.UserMapper;
import com.skylineground.modules.identity.user.dto.CreateUserRequest;
import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.exception.EmailAlreadyExistsException;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.modules.identity.user.validator.PasswordValidator;
import com.skylineground.shared.config.uuid.UuidGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CreateUserService {

    private final UserRepository repository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final UuidGenerator uuidGenerator;

    @Transactional
    public UserResponse execute(CreateUserRequest request) {
        PasswordValidator.validate(request.password());

        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

        if (repository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        User user = mapper.toEntity(uuidGenerator.generate(), request);
        user.setEmail(normalizedEmail);

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        User savedUser = repository.save(user);

        return mapper.toSummary(savedUser);
    }
}
