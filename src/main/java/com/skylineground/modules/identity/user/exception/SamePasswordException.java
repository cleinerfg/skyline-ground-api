package com.skylineground.modules.identity.user.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

public class SamePasswordException extends AppException {

    public SamePasswordException() {
        super(ErrorCode.SAME_PASSWORD, "New password must be different from current password.");
    }
}
