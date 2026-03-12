package kg.nurtelecom.web_system_personal_account.auth.controller.api;

import jakarta.validation.Valid;
import kg.nurtelecom.web_system_personal_account.auth.payload.request.OtpRequest;
import kg.nurtelecom.web_system_personal_account.auth.payload.response.AuthResult;
import kg.nurtelecom.web_system_personal_account.auth.service.AuthFlowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthUserController {

    private final AuthFlowService authFlowService;

    public AuthUserController(AuthFlowService authFlowService) {
        this.authFlowService = authFlowService;
    }

    @PostMapping("/start")
    public ResponseEntity<AuthResult> startAuth(
            @RequestBody @Valid OtpRequest request
    ) {
        AuthResult result = authFlowService.startAuth(request.phone());
        return ResponseEntity.ok(result);
    }
}