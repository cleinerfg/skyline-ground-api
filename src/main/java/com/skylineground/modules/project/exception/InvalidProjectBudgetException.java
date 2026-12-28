package com.skylineground.modules.project.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

import java.math.BigDecimal;

public class InvalidProjectBudgetException extends AppException {

    public InvalidProjectBudgetException(BigDecimal budget) {
        super(
                ErrorCode.INVALID_PROJECT_BUDGET,
                "Project budget must be greater than zero, got: " + budget
        );
    }
}
