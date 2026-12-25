package com.skylineground.modules.identity.user.web.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Update current user email",
        description = "Updates the email address of the currently authenticated user."
)
@ApiResponse(responseCode = "200", description = "Email successfully updated")
@ApiResponse(responseCode = "400", description = "Invalid email format")
@ApiResponse(responseCode = "401", description = "Authentication required")
@ApiResponse(responseCode = "409", description = "Email already in use or trying to update with the same email",
        content = @Content)
public @interface UpdateUserEmailDoc {
}
