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
        summary = "Get user by ID",
        description = "Retrieves the summary details of a specific user by their unique identifier."
)
@ApiResponse(responseCode = "200", description = "User successfully retrieved")
@ApiResponse(responseCode = "400", description = "Invalid user ID format", content = @Content)
@ApiResponse(responseCode = "404", description = "User not found", content = @Content)
public @interface GetUserDoc {
}
