package com.skylineground.modules.identity.user.web;

import com.skylineground.modules.identity.user.dto.CreateUserRequest;
import com.skylineground.modules.identity.user.dto.UpdateEmailRequest;
import com.skylineground.modules.identity.user.dto.UserSummary;
import com.skylineground.modules.identity.user.service.CreateUserService;
import com.skylineground.modules.identity.user.service.GetUserService;
import com.skylineground.modules.identity.user.service.UpdateUserEmailService;
import com.skylineground.modules.identity.user.web.doc.CreateUserDoc;
import com.skylineground.modules.identity.user.web.doc.GetUserDoc;
import com.skylineground.shared.security.SecurityContextService;
import com.skylineground.shared.security.jwt.TokenPayload;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "User management operations")
@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUserService createUserService;
    private final GetUserService getUserService;
    private final UpdateUserEmailService updateEmailService;
    private final SecurityContextService securityContextService;

    @CreateUserDoc
    @PostMapping
    public ResponseEntity<UserSummary> create(@Valid @RequestBody CreateUserRequest request) {
        UserSummary response = createUserService.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetUserDoc
    @GetMapping("/me")
    public ResponseEntity<UserSummary> getCurrentUser() {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();
        UserSummary response = getUserService.execute(payload.id());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/me/email")
    public ResponseEntity<UserSummary> updateEmail(@Valid @RequestBody UpdateEmailRequest request) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();
        UserSummary response = updateEmailService.execute(payload.id(), request.email());
        return ResponseEntity.ok(response);
    }
}
