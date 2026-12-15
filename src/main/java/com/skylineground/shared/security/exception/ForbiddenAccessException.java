package com.skylineground.shared.security.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

public class ForbiddenAccessException extends AppException {
    public ForbiddenAccessException() {
        super(ErrorCode.ACCESS_DENIED, "Access Denied");
    }
}
