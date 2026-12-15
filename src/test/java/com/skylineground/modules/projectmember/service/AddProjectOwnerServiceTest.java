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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddProjectOwnerServiceTest {

    @Mock
    private ProjectMemberRepository repository;

    @Mock
    private UuidGenerator uuidGenerator;

    @InjectMocks
    private AddProjectOwnerService service;

    @Test
    void shouldSaveCreatorAsOwnerOfTheProject() {
        UUID memberId = UUID.randomUUID();
        User creator = mock(User.class);
        Project project = mock(Project.class);

        when(uuidGenerator.generate()).thenReturn(memberId);

        service.execute(project, creator);

        ArgumentCaptor<ProjectMember> captor = ArgumentCaptor.forClass(ProjectMember.class);
        verify(repository).save(captor.capture());

        ProjectMember saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(memberId);
        assertThat(saved.getProject()).isSameAs(project);
        assertThat(saved.getUser()).isSameAs(creator);
        assertThat(saved.getAdder()).isSameAs(creator);
        assertThat(saved.getRole()).isEqualTo(ProjectRole.OWNER);
    }
}
