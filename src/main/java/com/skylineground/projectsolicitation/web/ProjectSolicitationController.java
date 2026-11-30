package com.skylineground.projectsolicitation.web;

import com.skylineground.projectsolicitation.dto.CreateProjectSolicitationResponse;
import com.skylineground.projectsolicitation.service.CancelProjectSolicitationService;
import com.skylineground.projectsolicitation.service.CreateProjectSolicitationService;
import com.skylineground.projectsolicitation.web.doc.CancelProjectSolicitationDoc;
import com.skylineground.projectsolicitation.web.doc.CreateProjectSolicitationDoc;
import com.skylineground.shared.security.SecurityContextService;
import com.skylineground.shared.security.jwt.TokenPayload;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@Tag(name = "Project Solicitations", description = "Endpoints responsible for project solicitations")
@RestController
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ProjectSolicitationController {

    private final CreateProjectSolicitationService createService;
    private final CancelProjectSolicitationService cancelService;
    private final SecurityContextService securityContextService;

    @CreateProjectSolicitationDoc
    @PostMapping("/projects/{projectExternalId}/solicitations")
    public ResponseEntity<CreateProjectSolicitationResponse> create(
            @PathVariable UUID projectExternalId
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        CreateProjectSolicitationResponse response =
                createService.execute(payload.externalId(), projectExternalId);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/solicitations/{id}")
                .buildAndExpand(response.externalId())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @CancelProjectSolicitationDoc
    @PatchMapping("/solicitations/{solicitationExternalId}")
    public ResponseEntity<Void> cancel(
            @PathVariable UUID solicitationExternalId
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        cancelService.execute(payload.externalId(), solicitationExternalId);

        return ResponseEntity.noContent().build();
    }
}
