package com.skylineground.modules.identity.user.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

public class InvalidCurrentPasswordException extends AppException {

    public InvalidCurrentPasswordException() {
        super(ErrorCode.INVALID_CURRENT_PASSWORD, "Current password is incorrect.");
    }
}
