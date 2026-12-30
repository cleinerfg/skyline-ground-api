package com.skylineground.modules.projectsolicitation.helper;

import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationAlreadyPendingException;
import com.skylineground.modules.projectsolicitation.exception.UserAlreadyProjectMemberException;
import com.skylineground.modules.projectsolicitation.persistence.ProjectSolicitationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectSolicitationValidatorTest {

    @Mock
    private ProjectSolicitationRepository projectSolicitationRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @InjectMocks
    private ProjectSolicitationValidator validator;

    @Test
    void checkExistsAlreadyPending_shouldNotThrowWhenNoPendingSolicitationExists() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        when(projectSolicitationRepository.existsByUserAndProjectAndStatus(
                userId, projectId, ProjectSolicitationStatus.PENDING
        )).thenReturn(false);

        assertThatCode(() -> validator.checkExistsAlreadyPending(userId, projectId))
                .doesNotThrowAnyException();
    }

    @Test
    void checkExistsAlreadyPending_shouldThrowWhenPendingSolicitationExists() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        when(projectSolicitationRepository.existsByUserAndProjectAndStatus(
                userId, projectId, ProjectSolicitationStatus.PENDING
        )).thenReturn(true);

        assertThatThrownBy(() -> validator.checkExistsAlreadyPending(userId, projectId))
                .isInstanceOf(ProjectSolicitationAlreadyPendingException.class);
    }

    @Test
    void checkUserIsNotProjectMember_shouldNotThrowWhenUserIsNotProjectMember() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        when(projectMemberRepository.existsByProjectIdAndUserId(projectId, userId))
                .thenReturn(false);

        assertThatCode(() -> validator.checkUserIsNotProjectMember(userId, projectId))
                .doesNotThrowAnyException();
    }

    @Test
    void checkUserIsNotProjectMember_shouldThrowWhenUserIsAlreadyProjectMember() {
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();

        when(projectMemberRepository.existsByProjectIdAndUserId(projectId, userId))
                .thenReturn(true);

        assertThatThrownBy(() -> validator.checkUserIsNotProjectMember(userId, projectId))
                .isInstanceOf(UserAlreadyProjectMemberException.class);
    }
}
