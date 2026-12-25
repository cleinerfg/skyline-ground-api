package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private GetUserService service;

    @Test
    void shouldReturnUserSummaryWhenUserExists() {
        UUID id = UUID.randomUUID();
        UserResponse expected = mock(UserResponse.class);
        when(repository.findSummaryById(id)).thenReturn(Optional.of(expected));

        UserResponse result = service.execute(id);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findSummaryById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(id))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
