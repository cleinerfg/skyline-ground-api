package com.skylineground.modules.projectmember.web;

import com.skylineground.modules.projectmember.dto.ChangeProjectMemberRoleRequest;
import com.skylineground.modules.projectmember.dto.ProjectMemberResponse;
import com.skylineground.modules.projectmember.service.ChangeProjectMemberRoleService;
import com.skylineground.modules.projectmember.service.ListProjectMembersService;
import com.skylineground.modules.projectmember.service.TransferProjectOwnershipService;
import com.skylineground.modules.projectmember.web.doc.ChangeProjectMemberRoleDoc;
import com.skylineground.modules.projectmember.web.doc.TransferProjectOwnershipDoc;
import com.skylineground.shared.pagination.PageResponse;
import com.skylineground.shared.security.SecurityContextService;
import com.skylineground.shared.security.jwt.TokenPayload;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Project Member", description = "Endpoints responsible for management Project Members")
@RestController
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ListProjectMembersService listService;
    private final ChangeProjectMemberRoleService changeRoleService;
    private final TransferProjectOwnershipService transferOwnershipService;
    private final SecurityContextService securityContextService;

    @GetMapping("/projects/{projectId}/members")
    public PageResponse<ProjectMemberResponse> listProjectMembers(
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

    @ChangeProjectMemberRoleDoc
    @PatchMapping("/projects/members/{memberId}/role")
    public ResponseEntity<ProjectMemberResponse> changeRole(
            @PathVariable UUID memberId,
            @RequestBody @Valid ChangeProjectMemberRoleRequest request
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        ProjectMemberResponse response = changeRoleService.execute(
                memberId,
                request.role(),
                payload.id()
        );

        return ResponseEntity.ok(response);
    }

    @TransferProjectOwnershipDoc
    @PatchMapping("/projects/members/{memberId}/transfer-ownership")
    public ResponseEntity<ProjectMemberResponse> transferOwnership(
            @PathVariable UUID memberId
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        ProjectMemberResponse response = transferOwnershipService.execute(
                memberId,
                payload.id()
        );

        return ResponseEntity.ok(response);
    }
}
