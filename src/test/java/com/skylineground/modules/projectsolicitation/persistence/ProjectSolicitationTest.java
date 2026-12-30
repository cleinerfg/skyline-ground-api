package com.skylineground.modules.projectsolicitation.persistence;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectsolicitation.constant.ProjectSolicitationStatus;
import com.skylineground.modules.projectsolicitation.exception.ProjectSolicitationNotPendingException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class ProjectSolicitationTest {

    @Test
    void shouldAcceptPendingSolicitationAndSetReviewerAndTimestamp() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);
        User reviewer = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.accept(reviewer);

        assertThat(solicitation.getStatus()).isEqualTo(ProjectSolicitationStatus.ACCEPTED);
        assertThat(solicitation.getReviewer()).isSameAs(reviewer);
        assertThat(solicitation.getReviewedAt()).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenAcceptingNonPendingSolicitation() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);
        User reviewer = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.reject(reviewer);

        assertThatThrownBy(() -> solicitation.accept(reviewer))
                .isInstanceOf(ProjectSolicitationNotPendingException.class);
    }

    @Test
    void shouldRejectPendingSolicitationAndSetReviewerAndTimestamp() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);
        User reviewer = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.reject(reviewer);

        assertThat(solicitation.getStatus()).isEqualTo(ProjectSolicitationStatus.REJECTED);
        assertThat(solicitation.getReviewer()).isSameAs(reviewer);
        assertThat(solicitation.getReviewedAt()).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenRejectingNonPendingSolicitation() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);
        User reviewer = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.accept(reviewer);

        assertThatThrownBy(() -> solicitation.reject(reviewer))
                .isInstanceOf(ProjectSolicitationNotPendingException.class);
    }

    @Test
    void shouldCancelPendingSolicitationAndSetReviewerToUser() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.cancel();

        assertThat(solicitation.getStatus()).isEqualTo(ProjectSolicitationStatus.CANCELED);
        assertThat(solicitation.getReviewer()).isSameAs(user);
        assertThat(solicitation.getReviewedAt()).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenCancelingAcceptedSolicitation() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);
        User reviewer = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.accept(reviewer);

        assertThatThrownBy(solicitation::cancel)
                .isInstanceOf(ProjectSolicitationNotPendingException.class);
    }

    @Test
    void shouldThrowExceptionWhenCancelingRejectedSolicitation() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);
        User reviewer = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.reject(reviewer);

        assertThatThrownBy(solicitation::cancel)
                .isInstanceOf(ProjectSolicitationNotPendingException.class);
    }

    @Test
    void shouldThrowExceptionWhenCancelingAlreadyCanceledSolicitation() {
        UUID id = UUID.randomUUID();
        Project project = mock(Project.class);
        User user = mock(User.class);

        ProjectSolicitation solicitation = ProjectSolicitation.builder()
                .id(id)
                .project(project)
                .user(user)
                .build();

        solicitation.cancel();

        assertThatThrownBy(solicitation::cancel)
                .isInstanceOf(ProjectSolicitationNotPendingException.class);
    }
}
