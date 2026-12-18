package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.exception.InvalidCurrentPasswordException;
import com.skylineground.modules.identity.user.exception.SamePasswordException;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.modules.identity.user.validator.PasswordValidator;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateUserPasswordService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void execute(UUID userId, String currentPassword, String newPassword) {
        User user = repository.findById(userId)
                .orElseThrow(() -> AppException.resourceNotFound("User", userId));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new InvalidCurrentPasswordException();
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new SamePasswordException();
        }

        PasswordValidator.validate(newPassword);

        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);

        repository.save(user);
    }
}
