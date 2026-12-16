
package com.skylineground.modules.projectsolicitation.web.doc;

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
        summary = "List project solicitations",
        description = "Returns a paginated list of project solicitations. Only project administrators can access this resource."
)
@ApiResponse(responseCode = "200", description = "Project solicitations successfully retrieved")
@ApiResponse(responseCode = "400", description = "Invalid project id or pagination parameters", content = @Content)
@ApiResponse(responseCode = "403", description = "User does not have permission to list project solicitations", content = @Content)
public @interface ListProjectSolicitationsDoc {
}
