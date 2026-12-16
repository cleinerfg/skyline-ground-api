package com.skylineground.modules.projectsolicitation.web;

import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationCreatedResponse;
import com.skylineground.modules.projectsolicitation.service.CancelProjectSolicitationService;
import com.skylineground.modules.projectsolicitation.service.CreateProjectSolicitationService;
import com.skylineground.modules.projectsolicitation.web.doc.CancelProjectSolicitationDoc;
import com.skylineground.modules.projectsolicitation.web.doc.CreateProjectSolicitationDoc;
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
    @PostMapping("/projects/{projectId}/solicitations")
    public ResponseEntity<ProjectSolicitationCreatedResponse> create(
            @PathVariable UUID projectId
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        ProjectSolicitationCreatedResponse response =
                createService.execute(payload.id(), projectId);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/solicitations/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @CancelProjectSolicitationDoc
    @PatchMapping("/solicitations/{id}")
    public ResponseEntity<Void> cancel(
            @PathVariable UUID id
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        cancelService.execute(payload.id(), id);

        return ResponseEntity.noContent().build();
    }
}
