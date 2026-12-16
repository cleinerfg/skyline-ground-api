package com.skylineground.modules.projectmemberrolehistory.service;

import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import com.skylineground.modules.projectmemberrolehistory.persistence.ProjectMemberRoleHistory;
import com.skylineground.modules.projectmemberrolehistory.persistence.ProjectMemberRoleHistoryRepository;
import com.skylineground.shared.config.uuid.UuidGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddProjectMemberRoleHistoryServiceTest {

    @Mock
    private ProjectMemberRoleHistoryRepository repository;

    @Mock
    private UuidGenerator uuidGenerator;

    @Mock
    private ProjectMember member;

    @Mock
    private ProjectMember assigner;

    @Captor
    private ArgumentCaptor<ProjectMemberRoleHistory> historyCaptor;

    @InjectMocks
    private AddProjectMemberRoleHistoryService service;

    @Test
    void shouldAddProjectMemberRoleHistorySuccessfully() {
        UUID generatedId = UUID.randomUUID();
        ProjectRole newRole = ProjectRole.ADMIN;
        when(uuidGenerator.generate()).thenReturn(generatedId);

        service.execute(member, newRole, assigner);

        verify(uuidGenerator).generate();
        verify(repository).save(historyCaptor.capture());

        ProjectMemberRoleHistory saved = historyCaptor.getValue();
        assertThat(saved.getId()).isEqualTo(generatedId);
        assertThat(saved.getProjectMember()).isSameAs(member);
        assertThat(saved.getRole()).isEqualTo(newRole);
        assertThat(saved.getAssigner()).isSameAs(assigner);

        verifyNoMoreInteractions(repository, uuidGenerator);
    }
}
