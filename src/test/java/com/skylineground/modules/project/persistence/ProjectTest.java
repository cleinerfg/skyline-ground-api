package com.skylineground.modules.project.persistence;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.exception.InvalidProjectBudgetException;
import com.skylineground.modules.project.exception.ProjectNotActiveException;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class ProjectTest {

    private static final LocalDate START = LocalDate.of(2026, 2, 1);
    private static final LocalDate END = LocalDate.of(2026, 8, 1);
    private static final BigDecimal BUDGET = new BigDecimal("100000.00");

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-1.00"})
    void shouldRejectNonPositiveBudgetOnCreation(String value) {
        BigDecimal budget = new BigDecimal(value);
        User creator = mock(User.class);
        Project.ProjectBuilder builder = Project.builder()
                .name("Towers ABC")
                .budget(budget)
                .startDate(START)
                .expectedEndDate(END)
                .creator(creator);

        assertThatThrownBy(builder::build)
                .isInstanceOf(InvalidProjectBudgetException.class);
    }

    @Test
    void shouldRejectNullBudgetOnCreation() {
        User creator = mock(User.class);
        Project.ProjectBuilder builder = Project.builder()
                .name("Towers ABC")
                .budget(null)
                .startDate(START)
                .expectedEndDate(END)
                .creator(creator);

        assertThatThrownBy(builder::build)
                .isInstanceOf(InvalidProjectBudgetException.class);
    }

    @Test
    void shouldUpdateBudgetAndPreserveOnFailure() {
        Project project = projectWith(END);
        BigDecimal expectedBudget = new BigDecimal("200000.00");

        project.updateBudget(expectedBudget);
        assertThat(project.getBudget()).isEqualByComparingTo(expectedBudget);

        assertThatThrownBy(() -> project.updateBudget(BigDecimal.ZERO))
                .isInstanceOf(InvalidProjectBudgetException.class);
        assertThat(project.getBudget()).isEqualByComparingTo(expectedBudget);
    }

    @Test
    void shouldRejectStartDateAfterExpectedEndDate() {
        LocalDate invalidStart = END.plusDays(1);
        User creator = mock(User.class);
        Project.ProjectBuilder builder = Project.builder()
                .name("Towers ABC")
                .budget(BUDGET)
                .startDate(invalidStart)
                .expectedEndDate(END)
                .creator(creator);

        assertThatThrownBy(builder::build)
                .isInstanceOf(AppException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PERIOD);
    }

    @Test
    void shouldAllowEqualDatesAndNullExpectedEndDate() {
        assertThat(projectWith(START).getExpectedEndDate()).isEqualTo(START);
        assertThat(projectWith(null).getExpectedEndDate()).isNull();
    }

    @Test
    void shouldBeActiveInitiallyAndInactiveAfterFinish() {
        Project project = projectWith(END);

        assertThat(project.isActive()).isTrue();
        assertThat(project.getEndDate()).isNull();

        project.finish();

        assertThat(project.isActive()).isFalse();
        assertThat(project.getEndDate()).isEqualTo(LocalDate.now(ZoneOffset.UTC));
    }

    @Test
    void shouldThrowProjectNotActiveExceptionWhenFinishingAlreadyInactiveProject() {
        Project project = projectWith(END);

        project.finish();
        LocalDate originalEndDate = project.getEndDate();

        assertThatThrownBy(project::finish)
                .isInstanceOf(ProjectNotActiveException.class);

        assertThat(project.isActive()).isFalse();
        assertThat(project.getEndDate()).isEqualTo(originalEndDate);
    }

    private Project projectWith(LocalDate expectedEndDate) {
        return Project.builder()
                .id(UUID.randomUUID())
                .name("Towers ABC")
                .budget(BUDGET)
                .startDate(START)
                .expectedEndDate(expectedEndDate)
                .creator(mock(User.class))
                .build();
    }
}
