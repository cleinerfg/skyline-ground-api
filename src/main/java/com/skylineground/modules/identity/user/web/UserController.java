package com.skylineground.modules.identity.user.web;

import com.skylineground.modules.identity.user.dto.CreateUserRequest;
import com.skylineground.modules.identity.user.dto.UpdateEmailRequest;
import com.skylineground.modules.identity.user.dto.UpdatePasswordRequest;
import com.skylineground.modules.identity.user.dto.UserResponse;
import com.skylineground.modules.identity.user.service.CreateUserService;
import com.skylineground.modules.identity.user.service.GetUserService;
import com.skylineground.modules.identity.user.service.UpdateUserEmailService;
import com.skylineground.modules.identity.user.service.UpdateUserPasswordService;
import com.skylineground.modules.identity.user.web.doc.CreateUserDoc;
import com.skylineground.modules.identity.user.web.doc.GetCurrentUserDoc;
import com.skylineground.modules.identity.user.web.doc.UpdateUserEmailDoc;
import com.skylineground.modules.identity.user.web.doc.UpdateUserPasswordDoc;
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
    private final UpdateUserPasswordService updatePasswordService;
    private final SecurityContextService securityContextService;

    @CreateUserDoc
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = createUserService.execute(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetCurrentUserDoc
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();
        UserResponse response = getUserService.execute(payload.id());
        return ResponseEntity.ok(response);
    }

    @UpdateUserEmailDoc
    @PatchMapping("/me/email")
    public ResponseEntity<UserResponse> updateEmail(@Valid @RequestBody UpdateEmailRequest request) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();
        UserResponse response = updateEmailService.execute(payload.id(), request.email());
        return ResponseEntity.ok(response);
    }

    @UpdateUserPasswordDoc
    @PatchMapping("/me/password")
    public ResponseEntity<Void> updatePassword(
            @Valid @RequestBody UpdatePasswordRequest request
    ) {
        TokenPayload payload = securityContextService.getAuthenticatedPayload();

        updatePasswordService.execute(
                payload.id(),
                request.currentPassword(),
                request.newPassword()
        );

        return ResponseEntity.noContent().build();
    }
}
