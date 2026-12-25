package com.skylineground.modules.project.service;

import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.identity.user.persistence.UserReferenceProvider;
import com.skylineground.modules.identity.user.persistence.UserRepository;
import com.skylineground.modules.project.ProjectMapper;
import com.skylineground.modules.project.dto.CreateProjectRequest;
import com.skylineground.modules.project.dto.ProjectResponse;
import com.skylineground.modules.project.exception.ProjectAlreadyExistsException;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.project.persistence.ProjectRepository;
import com.skylineground.modules.projectmember.service.AddProjectOwnerService;
import com.skylineground.shared.config.uuid.UuidGenerator;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserReferenceProvider userReferenceProvider;

    @Mock
    private AddProjectOwnerService addProjectOwnerService;

    @Mock
    private UuidGenerator uuidGenerator;

    @Mock
    private ProjectMapper mapper;

    @InjectMocks
    private CreateProjectService createProjectService;

    @Test
    void shouldCreateProjectSuccessfully() {
        UUID creatorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        LocalDate startDate = LocalDate.now();
        LocalDate expectedEndDate = startDate.plusDays(10);

        CreateProjectRequest request = createProjectRequest(startDate, expectedEndDate);

        User creatorMock = mock(User.class);
        Project project = new Project();
        Project savedProject = new Project();
        UserResponse creatorSummaryMock = mock(UserResponse.class);
        ProjectResponse expectedResponse = mock(ProjectResponse.class);

        when(projectRepository.findDuplicate(
                creatorId,
                request.name(),
                request.startDate()
        )).thenReturn(Optional.empty());

        when(uuidGenerator.generate()).thenReturn(id);
        when(userReferenceProvider.provide(creatorId)).thenReturn(creatorMock);
        when(mapper.toEntity(id, request, creatorMock)).thenReturn(project);
        when(projectRepository.save(project)).thenReturn(savedProject);
        when(userRepository.findSummaryById(creatorId)).thenReturn(Optional.of(creatorSummaryMock));
        when(mapper.toResponse(savedProject, creatorSummaryMock)).thenReturn(expectedResponse);

        ProjectResponse response = createProjectService.execute(creatorId, request);

        assertThat(response)
                .isNotNull()
                .isEqualTo(expectedResponse);

        verify(projectRepository).findDuplicate(
                creatorId,
                request.name(),
                request.startDate()
        );
        verify(uuidGenerator).generate();
        verify(userReferenceProvider).provide(creatorId);
        verify(mapper).toEntity(id, request, creatorMock);
        verify(projectRepository).save(project);
        verify(userRepository).findSummaryById(creatorId);
        verify(mapper).toResponse(savedProject, creatorSummaryMock);

        InOrder inOrder = inOrder(projectRepository, addProjectOwnerService);
        inOrder.verify(projectRepository).save(project);
        inOrder.verify(addProjectOwnerService).execute(savedProject, creatorMock);
    }


    @Test
    void shouldThrowAppExceptionWhenDatesAreInvalid() {
        UUID creatorId = UUID.randomUUID();
        LocalDate startDate = LocalDate.now().plusDays(10);
        LocalDate expectedEndDate = LocalDate.now();

        CreateProjectRequest request = createProjectRequest(startDate, expectedEndDate);

        assertThatThrownBy(() -> createProjectService.execute(creatorId, request))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PERIOD);

        verifyNoInteractions(
                projectRepository,
                userReferenceProvider,
                userRepository,
                addProjectOwnerService,
                uuidGenerator,
                mapper
        );
    }

    @Test
    void shouldThrowProjectAlreadyExistsExceptionWhenProjectExists() {
        UUID creatorId = UUID.randomUUID();
        UUID existingProjectId = UUID.randomUUID();
        LocalDate startDate = LocalDate.now();
        LocalDate expectedEndDate = LocalDate.now().plusDays(10);

        CreateProjectRequest request = createProjectRequest(startDate, expectedEndDate);

        when(projectRepository.findDuplicate(
                creatorId,
                request.name(),
                request.startDate())
        ).thenReturn(Optional.of(existingProjectId));

        assertThatThrownBy(() -> createProjectService.execute(creatorId, request))
                .isInstanceOf(ProjectAlreadyExistsException.class)
                .extracting("existingProjectId")
                .isEqualTo(existingProjectId);

        verify(projectRepository).findDuplicate(
                creatorId,
                request.name(),
                request.startDate()
        );
        verifyNoMoreInteractions(projectRepository);
        verifyNoInteractions(
                userReferenceProvider,
                userRepository,
                addProjectOwnerService,
                uuidGenerator,
                mapper
        );
    }

    private CreateProjectRequest createProjectRequest(LocalDate startDate, LocalDate expectedEndDate) {
        return CreateProjectRequest.builder()
                .name("Skyline Tower")
                .startDate(startDate)
                .expectedEndDate(expectedEndDate)
                .build();
    }
}
