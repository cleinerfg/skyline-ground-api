package com.skylineground.modules.projectmember.exception;

import com.skylineground.shared.exception.AppException;
import com.skylineground.shared.exception.ErrorCode;

public class OwnerCannotChangeOwnRoleException extends AppException {
    public OwnerCannotChangeOwnRoleException() {
        super(ErrorCode.OWNER_CANNOT_CHANGE_OWN_ROLE,
                "The owner cannot change their own role. Transfer ownership to another member instead.");
    }
}
