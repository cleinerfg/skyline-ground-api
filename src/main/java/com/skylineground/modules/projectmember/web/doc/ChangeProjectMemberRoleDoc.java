package com.skylineground.modules.projectmember.web.doc;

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
        summary = "Change project member role",
        description = "Updates the role of a project member to ADMIN or CONTRIBUTOR and" +
                " records the change in the role history."
)
@ApiResponse(responseCode = "200", description = "Project member role successfully updated")
@ApiResponse(responseCode = "400", description = "Invalid request payload or validation failed", content = @Content)
@ApiResponse(responseCode = "403", description = "User is not authorized to change member roles", content = @Content)
@ApiResponse(responseCode = "404", description = "Project member not found", content = @Content)
@ApiResponse(responseCode = "409", description = "Cannot change own role or member already has the requested role",
        content = @Content)
public @interface ChangeProjectMemberRoleDoc {
}
