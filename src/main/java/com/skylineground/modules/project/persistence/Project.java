package com.skylineground.modules.project.persistence;

import com.skylineground.modules.identity.user.persistence.User;
import com.skylineground.modules.project.exception.InvalidProjectBudgetException;
import com.skylineground.modules.project.exception.ProjectNotActiveException;
import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.persistence.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "project")
@Getter
@NoArgsConstructor
public class Project extends BaseEntity {

    @NotNull
    @Size(max = 255)
    @Setter
    @Column(name = "name", nullable = false)
    private String name;

    @Setter
    @Column(name = "description")
    private String description;

    @NotNull
    @Column(name = "budget", nullable = false, precision = 12, scale = 2)
    private BigDecimal budget;

    @NotNull
    @Setter
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Setter
    @Column(name = "expected_end_date")
    private LocalDate expectedEndDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Builder
    public Project(
            UUID id,
            String name,
            String description,
            BigDecimal budget,
            LocalDate startDate,
            LocalDate expectedEndDate,
            User creator
    ) {
        super(id);
        validateBudget(budget);
        validateDates(startDate, expectedEndDate);
        this.name = name;
        this.description = description;
        this.budget = budget;
        this.startDate = startDate;
        this.expectedEndDate = expectedEndDate;
        this.creator = creator;
    }

    public boolean isActive() {
        return this.endDate == null;
    }

    public void finish() {
        if (this.endDate != null) {
            throw new ProjectNotActiveException(this.getId());
        }
        this.endDate = LocalDate.now(ZoneOffset.UTC);
    }

    public void updateBudget(BigDecimal budget) {
        validateBudget(budget);
        this.budget = budget;
    }

    private void validateBudget(BigDecimal budget) {
        if (budget == null || budget.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProjectBudgetException(budget);
        }
    }

    private static void validateDates(LocalDate startDate, LocalDate expectedEndDate) {
        if (startDate != null && expectedEndDate != null && startDate.isAfter(expectedEndDate)) {
            throw AppException.invalidPeriod(
                    startDate.toString(),
                    expectedEndDate.toString()
            );
        }
    }
}
