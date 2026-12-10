package com.skylineground.modules.identity.user;

import com.skylineground.modules.identity.user.constant.SystemRole;
import com.skylineground.modules.identity.user.dto.CreateUserRequest;
import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.persistence.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserMapperTest {

    private final UserMapper mapper = new UserMapper();

    @Test
    void shouldMapRequestToEntity() {
        UUID id = UUID.randomUUID();

        CreateUserRequest request = CreateUserRequest.builder()
                .name("Jeremy Gilbert")
                .email("jeremy@example.com")
                .password("SecurePassword123!")
                .build();

        User result = mapper.toEntity(id, request);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo(request.name());
        assertThat(result.getEmail()).isEqualTo(request.email());
        assertThat(result.getPassword()).isEqualTo(request.password());
    }

    @Test
    void shouldMapEntityToResponse() {
        User entity = mock(User.class);

        UUID id = UUID.randomUUID();
        SystemRole systemRole = SystemRole.MEMBER;

        when(entity.getId()).thenReturn(id);
        when(entity.getName()).thenReturn("Jeremy Gilbert");
        when(entity.getEmail()).thenReturn("jeremy@example.com");
        when(entity.getSystemRole()).thenReturn(systemRole);

        UserResponse result = mapper.toResponse(entity);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Jeremy Gilbert");
        assertThat(result.email()).isEqualTo("jeremy@example.com");
        assertThat(result.systemRole()).isEqualTo(systemRole);
    }
}
