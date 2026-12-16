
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
        summary = "Accept project solicitation",
        description = "Accepts a project solicitation and adds the requester as a project contributor. " +
                "Only project members with sufficient permissions can perform this operation."
)
@ApiResponse(responseCode = "200", description = "Project solicitation successfully accepted")
@ApiResponse(responseCode = "403", description = "User is not authorized to accept this solicitation", content = @Content)
@ApiResponse(responseCode = "404", description = "Project solicitation not found", content = @Content)
@ApiResponse(responseCode = "409", description = "Project solicitation is not pending", content = @Content)
public @interface AcceptProjectSolicitationDoc {
}
