package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.UserMapper;
import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.exception.EmailAlreadyExistsException;
import com.skylineground.modules.identity.user.exception.SameEmailException;
import com.skylineground.modules.identity.user.persistence.User;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateUserEmailServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @InjectMocks
    private UpdateUserEmailService updateUserEmailService;

    @Test
    void shouldUpdateEmailSuccessfully() {
        UUID userId = UUID.randomUUID();
        String currentEmail = "jeremy@example.com";
        String newEmail = "jeremy123@example.com";

        User user = createUser(currentEmail);
        UserResponse expectedResponse = mock(UserResponse.class);

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.existsByEmail(newEmail)).thenReturn(false);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponse(user)).thenReturn(expectedResponse);

        UserResponse response = updateUserEmailService.execute(userId, newEmail);

        assertThat(response).isEqualTo(expectedResponse);
        assertThat(user.getEmail()).isEqualTo(newEmail);

        verify(repository).findById(userId);
        verify(repository).existsByEmail(newEmail);
        verify(repository).save(user);
        verify(mapper).toResponse(user);
    }

    @Test
    void shouldNormalizeEmailToLowercaseBeforeUpdating() {
        UUID userId = UUID.randomUUID();
        String currentEmail = "jeremy@example.com";
        String email = "Jeremy123@Example.COM";
        String normalizedEmail = "jeremy123@example.com";

        User user = createUser(currentEmail);
        UserResponse expectedResponse = mock(UserResponse.class);

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.existsByEmail(normalizedEmail)).thenReturn(false);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponse(user)).thenReturn(expectedResponse);

        UserResponse response = updateUserEmailService.execute(userId, email);

        assertThat(response).isEqualTo(expectedResponse);
        assertThat(user.getEmail()).isEqualTo(normalizedEmail);

        verify(repository).findById(userId);
        verify(repository).existsByEmail(normalizedEmail);
        verify(repository).save(user);
        verify(mapper).toResponse(user);
    }

    @Test
    void shouldThrowSameEmailExceptionWhenEmailIsUnchanged() {
        UUID userId = UUID.randomUUID();
        String currentEmail = "jeremy@example.com";
        String email = "Jeremy@Example.COM";

        User user = createUser(currentEmail);

        when(repository.findById(userId)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> updateUserEmailService.execute(userId, email))
                .isInstanceOf(SameEmailException.class);

        verify(repository).findById(userId);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldThrowEmailAlreadyExistsExceptionWhenEmailBelongsToAnotherUser() {
        UUID userId = UUID.randomUUID();
        String currentEmail = "jeremy@example.com";
        String email = "Jeremy123@Example.COM";
        String normalizedEmail = "jeremy123@example.com";

        User user = createUser(currentEmail);

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(repository.existsByEmail(normalizedEmail)).thenReturn(true);

        assertThatThrownBy(() -> updateUserEmailService.execute(userId, email))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verify(repository).findById(userId);
        verify(repository).existsByEmail(normalizedEmail);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldThrowAppExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        String email = "jeremy@example.com";

        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateUserEmailService.execute(userId, email))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verify(repository).findById(userId);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(mapper);
    }

    private User createUser(String email) {
        User user = new User();
        user.setEmail(email);
        return user;
    }
}
