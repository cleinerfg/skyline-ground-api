package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.exception.InvalidCurrentPasswordException;
import com.skylineground.modules.identity.user.exception.InvalidPasswordException;
import com.skylineground.modules.identity.user.exception.SamePasswordException;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateUserPasswordServiceTest {

    private static final String CURRENT_PASSWORD = "CurrentPass#23!";
    private static final String NEW_PASSWORD = "NewPass#23!";
    private static final String ENCODED_PASSWORD = "encodedPassword";

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UpdateUserPasswordService updatePasswordService;

    @Test
    void shouldUpdatePasswordSuccessfully() {
        UUID userId = UUID.randomUUID();
        User user = createUser();

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CURRENT_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(passwordEncoder.matches(NEW_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);
        when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn("newEncodedPassword");

        updatePasswordService.execute(userId, CURRENT_PASSWORD, NEW_PASSWORD);

        assertThat(user.getPassword()).isEqualTo("newEncodedPassword");

        verify(repository).findById(userId);
        verify(passwordEncoder).matches(CURRENT_PASSWORD, ENCODED_PASSWORD);
        verify(passwordEncoder).matches(NEW_PASSWORD, ENCODED_PASSWORD);
        verify(passwordEncoder).encode(NEW_PASSWORD);
        verify(repository).save(user);
    }

    @Test
    void shouldThrowAppExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();

        when(repository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                updatePasswordService.execute(userId, CURRENT_PASSWORD, NEW_PASSWORD)
        )
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verify(repository).findById(userId);
        verifyNoMoreInteractions(repository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowInvalidCurrentPasswordExceptionWhenCurrentPasswordIsIncorrect() {
        UUID userId = UUID.randomUUID();
        User user = createUser();

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CURRENT_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

        assertThatThrownBy(() ->
                updatePasswordService.execute(userId, CURRENT_PASSWORD, NEW_PASSWORD)
        )
                .isInstanceOf(InvalidCurrentPasswordException.class);

        verify(repository).findById(userId);
        verify(passwordEncoder).matches(CURRENT_PASSWORD, ENCODED_PASSWORD);
        verifyNoMoreInteractions(repository, passwordEncoder);
    }

    @Test
    void shouldThrowSamePasswordExceptionWhenNewPasswordIsUnchanged() {
        UUID userId = UUID.randomUUID();
        User user = createUser();

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CURRENT_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(passwordEncoder.matches(NEW_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);

        assertThatThrownBy(() ->
                updatePasswordService.execute(userId, CURRENT_PASSWORD, NEW_PASSWORD)
        )
                .isInstanceOf(SamePasswordException.class);

        verify(repository).findById(userId);
        verify(passwordEncoder).matches(CURRENT_PASSWORD, ENCODED_PASSWORD);
        verify(passwordEncoder).matches(NEW_PASSWORD, ENCODED_PASSWORD);
        verifyNoMoreInteractions(repository, passwordEncoder);
    }

    @Test
    void shouldThrowInvalidPasswordExceptionWhenNewPasswordIsInvalid() {
        UUID userId = UUID.randomUUID();
        User user = createUser();
        String invalidPassword = "invalid";

        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(CURRENT_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(passwordEncoder.matches(invalidPassword, ENCODED_PASSWORD)).thenReturn(false);

        assertThatThrownBy(() ->
                updatePasswordService.execute(userId, CURRENT_PASSWORD, invalidPassword)
        )
                .isInstanceOf(InvalidPasswordException.class);

        verify(repository).findById(userId);
        verify(passwordEncoder).matches(CURRENT_PASSWORD, ENCODED_PASSWORD);
        verify(passwordEncoder).matches(invalidPassword, ENCODED_PASSWORD);
        verifyNoMoreInteractions(repository, passwordEncoder);
    }

    private User createUser() {
        User user = new User();
        user.setPassword(ENCODED_PASSWORD);
        return user;
    }
}
