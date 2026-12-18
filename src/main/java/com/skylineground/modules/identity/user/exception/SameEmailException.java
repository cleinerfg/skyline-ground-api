package com.skylineground.modules.identity.user.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

public class SameEmailException extends AppException {
    public SameEmailException(String email) {
        super(ErrorCode.SAME_EMAIL,
                String.format("The email '%s' is already in use by your account.", email)
        );
    }
}
