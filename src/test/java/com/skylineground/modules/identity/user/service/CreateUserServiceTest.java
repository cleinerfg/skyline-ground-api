package com.skylineground.modules.identity.user.service;

import com.skylineground.modules.identity.user.UserMapper;
import com.skylineground.modules.identity.user.dto.CreateUserRequest;
import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.exception.EmailAlreadyExistsException;
import com.skylineground.modules.identity.user.exception.InvalidPasswordException;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import com.skylineground.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserServiceTest {

    private static final String VALID_PASSWORD = "SecurePassword125!#";

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UuidGenerator uuidGenerator;

    @InjectMocks
    private CreateUserService createUserService;

    @Test
    void shouldCreateUserSuccessfully() {
        UUID id = UUID.randomUUID();
        String rawPassword = VALID_PASSWORD;
        String encodedPassword = "encodedPassword";

        CreateUserRequest request = createUserRequest();

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(rawPassword);

        User savedUser = new User();
        UserResponse expectedResponse = mock(UserResponse.class);

        when(repository.existsByEmail(request.email())).thenReturn(false);
        when(uuidGenerator.generate()).thenReturn(id);
        when(mapper.toEntity(id, request)).thenReturn(user);
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        when(repository.save(user)).thenReturn(savedUser);
        when(mapper.toResponse(savedUser)).thenReturn(expectedResponse);

        UserResponse response = createUserService.execute(request);

        assertThat(response)
                .isNotNull()
                .isEqualTo(expectedResponse);

        assertThat(user.getPassword()).isEqualTo(encodedPassword);
        assertThat(user.getEmail()).isEqualTo(request.email());
        assertThat(user.getName()).isEqualTo(request.name());

        verify(repository).existsByEmail(request.email());
        verify(uuidGenerator).generate();
        verify(mapper).toEntity(id, request);
        verify(passwordEncoder).encode(rawPassword);
        verify(repository).save(user);
        verify(mapper).toResponse(savedUser);
    }

    @Test
    void shouldNormalizeNameBeforeSaving() {
        UUID id = UUID.randomUUID();

        CreateUserRequest request = CreateUserRequest.builder()
                .name("  jeremy   GILbert  ")
                .email("jeremy@example.com")
                .password(VALID_PASSWORD)
                .build();

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(VALID_PASSWORD);

        User savedUser = new User();
        UserResponse expectedResponse = mock(UserResponse.class);

        when(repository.existsByEmail(request.email())).thenReturn(false);
        when(uuidGenerator.generate()).thenReturn(id);
        when(mapper.toEntity(id, request)).thenReturn(user);
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn("encodedPassword");
        when(repository.save(user)).thenReturn(savedUser);
        when(mapper.toResponse(savedUser)).thenReturn(expectedResponse);

        UserResponse response = createUserService.execute(request);

        assertThat(response).isEqualTo(expectedResponse);
        assertThat(user.getName()).isEqualTo("Jeremy Gilbert");

        verify(repository).save(user);
        verify(mapper).toResponse(savedUser);
    }

    @Test
    void shouldNormalizeEmailToLowercaseBeforeCheckingExistence() {
        UUID id = UUID.randomUUID();
        String email = "Jeremy@Example.COM";
        String normalizedEmail = email.toLowerCase(Locale.ROOT);

        CreateUserRequest request = CreateUserRequest.builder()
                .name("Jeremy Gilbert")
                .email(email)
                .password(VALID_PASSWORD)
                .build();

        User user = new User();
        user.setName(request.name());
        user.setEmail(email);
        user.setPassword(VALID_PASSWORD);

        User savedUser = new User();
        UserResponse expectedResponse = mock(UserResponse.class);

        when(repository.existsByEmail(normalizedEmail)).thenReturn(false);
        when(uuidGenerator.generate()).thenReturn(id);
        when(mapper.toEntity(id, request)).thenReturn(user);
        when(passwordEncoder.encode(VALID_PASSWORD)).thenReturn("encodedPassword");
        when(repository.save(user)).thenReturn(savedUser);
        when(mapper.toResponse(savedUser)).thenReturn(expectedResponse);

        UserResponse response = createUserService.execute(request);

        assertThat(response).isEqualTo(expectedResponse);
        assertThat(user.getEmail()).isEqualTo(normalizedEmail);

        verify(repository).existsByEmail(normalizedEmail);
        verify(mapper).toEntity(id, request);
        verify(repository).save(user);
    }

    @Test
    void shouldThrowInvalidPasswordExceptionWhenPasswordIsInvalid() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Jeremy Gilbert")
                .email("jeremy@example.com")
                .password("invalid")
                .build();

        assertThatThrownBy(() -> createUserService.execute(request))
                .isInstanceOf(InvalidPasswordException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PASSWORD);

        verifyNoInteractions(
                repository,
                mapper,
                passwordEncoder,
                uuidGenerator
        );
    }

    @Test
    void shouldThrowEmailAlreadyExistsExceptionWhenEmailExists() {
        CreateUserRequest request = CreateUserRequest.builder()
                .name("Jeremy Gilbert")
                .email("Jeremy@Example.COM")
                .password(VALID_PASSWORD)
                .build();

        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

        when(repository.existsByEmail(normalizedEmail)).thenReturn(true);

        assertThatThrownBy(() -> createUserService.execute(request))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS);

        verify(repository).existsByEmail(normalizedEmail);

        verifyNoMoreInteractions(repository);
        verifyNoInteractions(
                uuidGenerator,
                mapper,
                passwordEncoder
        );
    }

    private CreateUserRequest createUserRequest() {
        return CreateUserRequest.builder()
                .name("Jeremy Gilbert")
                .email("jeremy@example.com")
                .password(VALID_PASSWORD)
                .build();
    }
}
