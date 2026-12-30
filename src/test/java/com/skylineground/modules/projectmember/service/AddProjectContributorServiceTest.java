package com.skylineground.modules.projectmember.service;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmember.persistence.ProjectMemberRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddProjectContributorServiceTest {

    @Mock
    private ProjectMemberRepository repository;

    @Mock
    private UuidGenerator uuidGenerator;

    @InjectMocks
    private AddProjectContributorService service;

    @Test
    void shouldAddUserAsProjectContributorAndReturnId() {
        UUID memberId = UUID.randomUUID();

        Project project = mock(Project.class);
        User user = mock(User.class);
        User adder = mock(User.class);
        ProjectMember savedMember = mock(ProjectMember.class);

        when(uuidGenerator.generate()).thenReturn(memberId);
        when(savedMember.getId()).thenReturn(memberId);
        when(repository.save(any(ProjectMember.class))).thenReturn(savedMember);

        UUID result = service.execute(project, user, adder);

        ArgumentCaptor<ProjectMember> captor =
                ArgumentCaptor.forClass(ProjectMember.class);

        verify(repository).save(captor.capture());

        ProjectMember contributor = captor.getValue();

        assertThat(result).isEqualTo(memberId);
        assertThat(contributor.getId()).isEqualTo(memberId);
        assertThat(contributor.getProject()).isSameAs(project);
        assertThat(contributor.getUser()).isSameAs(user);
        assertThat(contributor.getAdder()).isSameAs(adder);
        assertThat(contributor.getRole()).isEqualTo(ProjectRole.CONTRIBUTOR);

        verify(uuidGenerator).generate();
    }
}
