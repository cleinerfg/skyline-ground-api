package com.skylineground.modules.identity.user.web.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Update current user password",
        description = "Updates the authenticated user's password after validating the current password."
)
@ApiResponse(responseCode = "204", description = "Password updated successfully")
@ApiResponse(responseCode = "400", description = "Invalid request data")
@ApiResponse(responseCode = "401", description = "Invalid current password or unauthenticated request")
@ApiResponse(responseCode = "404", description = "User not found")
@ApiResponse(responseCode = "409", description = "New password is the same as the current password")
public @interface UpdateUserPasswordDoc {
}
