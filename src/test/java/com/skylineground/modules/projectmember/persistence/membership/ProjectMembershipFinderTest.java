package com.skylineground.modules.projectmember.persistence.membership;

import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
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
class ProjectMembershipFinderTest {

    private final UUID userId = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();

    @Mock
    private ProjectMemberRepository repository;

    @Mock
    private ProjectMembership membership;

    @InjectMocks
    private ProjectMembershipFinder finder;

    @Test
    void find_shouldReturnMembershipWhenFound() {
        when(repository.findMembershipByUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(membership));

        Optional<ProjectMembership> result = finder.find(userId, projectId);

        assertThat(result).containsSame(membership);
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void find_shouldReturnEmptyWhenMembershipIsNotFound() {
        when(repository.findMembershipByUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.empty());

        Optional<ProjectMembership> result = finder.find(userId, projectId);

        assertThat(result).isEmpty();
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findOrThrow_shouldReturnMembershipWhenFound() {
        when(repository.findMembershipByUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.of(membership));

        ProjectMembership result = finder.findOrThrow(userId, projectId);

        assertThat(result).isSameAs(membership);
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findOrThrow_shouldThrowWhenMembershipIsNotFound() {
        when(repository.findMembershipByUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> finder.findOrThrow(userId, projectId))
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);

        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }
}
