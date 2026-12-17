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
        summary = "List project members",
        description = "Returns a paginated list of the members of a project, sorted by creation date" +
                " in descending order by default."
)
@ApiResponse(responseCode = "200", description = "Project members successfully retrieved")
@ApiResponse(responseCode = "400", description = "Invalid project id or pagination parameters", content = @Content)
@ApiResponse(responseCode = "403", description = "User is not authorized to access this project", content = @Content)
public @interface ListProjectMembersDoc {
}
