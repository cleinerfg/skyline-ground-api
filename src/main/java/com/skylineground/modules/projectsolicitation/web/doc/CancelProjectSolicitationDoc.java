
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
        summary = "Cancel project solicitation",
        description = "Cancels an existing project solicitation." +
                " Only the owner of the solicitation can perform this operation."
)
@ApiResponse(responseCode = "204", description = "Project solicitation successfully canceled")
@ApiResponse(responseCode = "403", description = "User is not authorized to cancel this solicitation", content = @Content)
@ApiResponse(responseCode = "404", description = "Project solicitation not found", content = @Content)
@ApiResponse(responseCode = "409", description = "Project solicitation is not pending", content = @Content)
public @interface CancelProjectSolicitationDoc {
}
