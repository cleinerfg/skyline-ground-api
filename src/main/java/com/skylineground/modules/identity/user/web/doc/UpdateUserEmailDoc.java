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
        summary = "Update user email",
        description = "Updates the email address of the currently authenticated user."
)
@ApiResponse(responseCode = "200", description = "Email successfully updated")
@ApiResponse(responseCode = "400", description = "Invalid email format", content = @Content)
@ApiResponse(responseCode = "401", description = "Authentication required", content = @Content)
@ApiResponse(responseCode = "404", description = "User not found", content = @Content)
@ApiResponse(responseCode = "409", description = "Email already in use or trying update with same email",
        content = @Content)
public @interface UpdateUserEmailDoc {
}
