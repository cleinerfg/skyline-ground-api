package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.dto.UserSummary;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.shared.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetUserService {

    private final UserRepository repository;

    @Transactional(readOnly = true)
    public UserSummary execute(UUID id) {
        return repository.findSummaryById(id)
                .orElseThrow(() -> AppException.resourceNotFound("User", id));
    }
}
