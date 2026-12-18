package com.skylineground.modules.identity.user;

import com.skylineground.modules.identity.user.dto.CreateUserRequest;
import com.skylineground.modules.identity.user.dto.UserSummary;
import com.skylineground.modules.identity.user.persistence.User;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserMapper {
    public User toEntity(UUID id, CreateUserRequest request) {
        return User.builder()
                .id(id)
                .name(request.name())
                .email(request.email())
                .password(request.password())
                .build();
    }

    public UserSummary toSummary(User entity) {
        return UserSummary.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .build();
    }
}
