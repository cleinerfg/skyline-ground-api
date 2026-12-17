package com.skylineground.modules.projectmember.persistence.membership;

import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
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
        givenRepositoryMembership(membership);

        Optional<ProjectMembership> result = finder.find(userId, projectId);

        assertThat(result).containsSame(membership);
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void find_shouldReturnEmptyWhenMembershipIsNotFound() {
        givenRepositoryMembership(null);

        Optional<ProjectMembership> result = finder.find(userId, projectId);

        assertThat(result).isEmpty();
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findOrNull_shouldReturnMembershipWhenFound() {
        givenRepositoryMembership(membership);

        ProjectMembership result = finder.findOrNull(userId, projectId);

        assertThat(result).isSameAs(membership);
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void findOrNull_shouldReturnNullWhenMembershipIsNotFound() {
        givenRepositoryMembership(null);

        ProjectMembership result = finder.findOrNull(userId, projectId);

        assertThat(result).isNull();
        verify(repository).findMembershipByUserIdAndProjectId(userId, projectId);
        verifyNoMoreInteractions(repository);
    }

    private void givenRepositoryMembership(ProjectMembership targetMembership) {
        when(repository.findMembershipByUserIdAndProjectId(userId, projectId))
                .thenReturn(Optional.ofNullable(targetMembership));
    }
}
