package com.skylineground.modules.projectsolicitation.web.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Create new project solicitation",
        description = "Creates a new project solicitation and returns its details along with the resource location URI."
)
@ApiResponse(responseCode = "201", description = "Project solicitation successfully created")
@ApiResponse(responseCode = "400", description = "Invalid project id format")
@ApiResponse(responseCode = "404", description = "Project not found")
@ApiResponse(
        responseCode = "409",
        description = "User is already a member of the project, already has a pending solicitation for this project, " +
                "or the project is already finished and read-only"
)
public @interface CreateProjectSolicitationDoc {
}
