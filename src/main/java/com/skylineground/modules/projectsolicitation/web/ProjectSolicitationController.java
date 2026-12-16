package com.skylineground.modules.projectsolicitation.web;

import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationCreatedResponse;
import com.skylineground.modules.projectsolicitation.dto.ProjectSolicitationDetailsResponse;
import com.skylineground.modules.projectsolicitation.service.*;
import com.skylineground.modules.projectsolicitation.web.doc.AcceptProjectSolicitationDoc;
import com.skylineground.modules.projectsolicitation.web.doc.CancelProjectSolicitationDoc;
import com.skylineground.modules.projectsolicitation.web.doc.CreateProjectSolicitationDoc;
import com.skylineground.modules.projectsolicitation.web.doc.RejectProjectSolicitationDoc;
import com.skylineground.shared.pagination.PageResponse;
import com.skylineground.shared.security.SecurityContextService;
import com.skylineground.shared.security.jwt.TokenPayload;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
    private final ListProjectSolicitationsService listService;
    private final CancelProjectSolicitationService cancelService;
    private final AcceptProjectSolicitationService acceptService;
    private final RejectProjectSolicitationService rejectService;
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

    @GetMapping("/projects/{projectId}/solicitations")
    public PageResponse<ProjectSolicitationDetailsResponse> listProjectSolicitations(
            @PathVariable UUID projectId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {

        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        return listService.execute(
                projectId,
                payload.id(),
                pageable
        );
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

    @AcceptProjectSolicitationDoc
    @PatchMapping("/projects/solicitations/{id}/accept")
    public ResponseEntity<ProjectSolicitationDetailsResponse> accept(
            @PathVariable UUID id
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        ProjectSolicitationDetailsResponse response =
                acceptService.execute(id, payload.id());

        return ResponseEntity.ok(response);
    }

    @RejectProjectSolicitationDoc
    @PatchMapping("/projects/solicitations/{id}/reject")
    public ResponseEntity<ProjectSolicitationDetailsResponse> reject(
            @PathVariable UUID id
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        ProjectSolicitationDetailsResponse response =
                rejectService.execute(id, payload.id());

        return ResponseEntity.ok(response);
    }
}
