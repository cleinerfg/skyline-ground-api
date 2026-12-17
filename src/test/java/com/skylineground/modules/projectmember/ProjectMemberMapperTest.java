package com.skylineground.modules.projectmember;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.persistence.Project;
import com.skylineground.modules.projectmember.constant.ProjectRole;
import com.skylineground.modules.projectmember.dto.ProjectMemberResponse;
import com.skylineground.modules.projectmember.persistence.ProjectMember;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProjectMemberMapperTest {

    private final ProjectMemberMapper mapper = new ProjectMemberMapper();

    @Test
    void shouldMapEntityToResponse() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID adderId = UUID.randomUUID();
        ProjectRole role = ProjectRole.CONTRIBUTOR;

        User user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        Project project = mock(Project.class);
        when(project.getId()).thenReturn(projectId);

        User adder = mock(User.class);
        when(adder.getId()).thenReturn(adderId);

        ProjectMember entity = mock(ProjectMember.class);
        when(entity.getId()).thenReturn(id);
        when(entity.getUser()).thenReturn(user);
        when(entity.getProject()).thenReturn(project);
        when(entity.getRole()).thenReturn(role);
        when(entity.getAdder()).thenReturn(adder);

        ProjectMemberResponse response = mapper.toResponse(entity);

        assertEquals(id, response.id());
        assertEquals(userId, response.userId());
        assertEquals(projectId, response.projectId());
        assertEquals(role, response.role());
        assertEquals(adderId, response.adderId());
    }
}
