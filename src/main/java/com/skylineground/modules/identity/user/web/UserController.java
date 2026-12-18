package com.skylineground.modules.identity.user.web;

import com.skylineground.modules.identity.user.dto.UserSummary;
import com.skylineground.modules.identity.user.service.GetUserService;
import com.skylineground.modules.user.web.doc.GetUserDoc;
import com.skylineground.shared.security.SecurityContextService;
import com.skylineground.shared.security.jwt.TokenPayload;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Users", description = "User management operations")
@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController {

    private final GetUserService getUserService;
    private final SecurityContextService securityContextService;

    @GetUserDoc
    @GetMapping("/me")
    public ResponseEntity<UserSummary> getCurrentUser() {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();
        UserSummary response = getUserService.execute(payload.id());
        return ResponseEntity.ok(response);
    }
}
