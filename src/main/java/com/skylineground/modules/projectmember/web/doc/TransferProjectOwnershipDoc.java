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
        summary = "Transfer project ownership",
        description = "Demotes the current project owner to ADMIN, promotes the target member to OWNER," +
                " and records both changes in the role history."
)
@ApiResponse(responseCode = "200", description = "Project ownership successfully transferred")
@ApiResponse(responseCode = "403", description = "User is not authorized to transfer project ownership", content = @Content)
@ApiResponse(responseCode = "404", description = "Project member or membership not found", content = @Content)
@ApiResponse(responseCode = "409", description = "Cannot transfer project ownership to yourself", content = @Content)
public @interface TransferProjectOwnershipDoc {
}
