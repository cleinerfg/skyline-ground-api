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
        summary = "Get the authenticated user",
        description = "Retrieves the profile information of the currently authenticated user."
)
@ApiResponse(responseCode = "200", description = "User successfully retrieved")
@ApiResponse(responseCode = "401", description = "Authentication required")
public @interface GetCurrentUserDoc {
}
