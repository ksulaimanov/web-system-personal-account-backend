package kg.nurtelecom.web_system_personal_account.settings.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.settings.payload.request.ConfirmEmailChangeRequest;
import kg.nurtelecom.web_system_personal_account.settings.payload.request.InitEmailChangeRequest;
import kg.nurtelecom.web_system_personal_account.settings.service.ChangeEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth/change-email")
@RequiredArgsConstructor
public class ChangeEmailController {

    private final ChangeEmailService changeEmailService;

    @PostMapping("/init")
    public ResponseEntity<Map<String, Object>> initEmailChange(
            @RequestBody @Valid InitEmailChangeRequest request
    ) {
        changeEmailService.initEmailChange(resolveAuthenticatedUserId(), request);
        return ResponseEntity.ok(Map.of());
    }

    @PostMapping("/confirm")
    public ResponseEntity<Map<String, Object>> confirmEmailChange(
            @RequestBody @Valid ConfirmEmailChangeRequest request
    ) {
        changeEmailService.confirmEmailChange(resolveAuthenticatedUserId(), request);
        return ResponseEntity.ok(Map.of());
    }

    private UUID resolveAuthenticatedUserId() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof UUID userId) {
            return userId;
        }

        throw new IllegalArgumentException("Invalid principal type");
    }
}
