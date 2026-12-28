package com.skylineground.modules.project;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.dto.CreateProjectRequest;
import com.skylineground.modules.project.dto.ProjectResponse;
import com.skylineground.modules.project.persistence.Project;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProjectMapperTest {

    private final ProjectMapper mapper = new ProjectMapper();

    @Test
    void shouldMapRequestToEntity() {
        UUID id = UUID.randomUUID();
        User creator = mock(User.class);

        BigDecimal budget = new BigDecimal("250000.00");
        LocalDate startDate = LocalDate.of(2026, 1, 10);
        LocalDate expectedEndDate = LocalDate.of(2026, 6, 10);

        CreateProjectRequest request = CreateProjectRequest.builder()
                .name("Project Alpha")
                .description("Project description")
                .budget(budget)
                .startDate(startDate)
                .expectedEndDate(expectedEndDate)
                .build();

        Project result = mapper.toEntity(id, request, creator);

        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo(request.name());
        assertThat(result.getDescription()).isEqualTo(request.description());
        assertThat(result.getBudget()).isEqualByComparingTo(budget);
        assertThat(result.getStartDate()).isEqualTo(request.startDate());
        assertThat(result.getExpectedEndDate()).isEqualTo(request.expectedEndDate());
        assertThat(result.getCreator()).isSameAs(creator);
    }

    @Test
    void shouldMapEntityToResponse() {
        Project entity = mock(Project.class);
        User creator = mock(User.class);

        UUID id = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();

        BigDecimal budget = new BigDecimal("250000.00");
        LocalDate startDate = LocalDate.of(2026, 1, 10);
        LocalDate expectedEndDate = LocalDate.of(2026, 6, 10);
        LocalDate endDate = LocalDate.of(2026, 5, 20);

        when(entity.getId()).thenReturn(id);
        when(entity.getName()).thenReturn("Project Alpha");
        when(entity.getDescription()).thenReturn("Project description");
        when(entity.getBudget()).thenReturn(budget);
        when(entity.getStartDate()).thenReturn(startDate);
        when(entity.getExpectedEndDate()).thenReturn(expectedEndDate);
        when(entity.getEndDate()).thenReturn(endDate);
        when(entity.isFinished()).thenReturn(true);
        when(entity.getCreator()).thenReturn(creator);
        when(creator.getId()).thenReturn(creatorId);

        ProjectResponse result = mapper.toResponse(entity);

        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Project Alpha");
        assertThat(result.description()).isEqualTo("Project description");
        assertThat(result.budget()).isEqualByComparingTo(budget);
        assertThat(result.startDate()).isEqualTo(startDate);
        assertThat(result.expectedEndDate()).isEqualTo(expectedEndDate);
        assertThat(result.endDate()).isEqualTo(endDate);
        assertThat(result.isFinished()).isTrue();
        assertThat(result.creatorId()).isEqualTo(creatorId);
    }
}
